package com.bpt.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.configuration.FtpConfiguration;

@Service
public class FtpService {

	@Autowired
	private FtpConfiguration ftpConfiguration;

	private final Logger logger = LoggerFactory.getLogger(FtpService.class);

	// ftpCline 队列，也就是一个ftpClient缓冲池，避免每次请求都创建新的连接
	private ConcurrentLinkedQueue<FTPClient> ftpClientQueue = new ConcurrentLinkedQueue<>();

	private AtomicInteger currentConnections = new AtomicInteger();

	private synchronized FTPClient getFTPClient() throws Exception {
		FTPClient ftpClient = ftpClientQueue.poll();
		if (ftpClient == null) {
			if (currentConnections.intValue() < ftpConfiguration.getMaxConnections()) {
				ftpClient = new FTPClient();
				currentConnections.addAndGet(1);
			} else {
				Thread.sleep(ftpConfiguration.getTimeout());
				ftpClient = ftpClientQueue.poll();
				if (ftpClient == null)
					throw new InterruptedException();
			}
		}

		if (!ftpClient.isConnected()) {
			connect(ftpClient);
		}

		// 重要：在进行操作之前，进行一次无意义的交互，用于确认ftpClient是否可用。
		// 因为如果长时间不进行数据交互的话，服务器会断开连接，客户端的后续操作会出现异常。
		try {
			ftpClient.noop();
		} catch (Exception e) {
			connect(ftpClient);
		}
		return ftpClient;
	}

	private void connect(FTPClient ftpClient) throws Exception {
		ftpClient.setConnectTimeout(2000);
		// 连接FTP服务器
		ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
		// 登录FTP服务器
		ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
		// 设置传输文件的类型为二进制类型  
		ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
		// 编码格式
		ftpClient.setControlEncoding("UTF-8");
		// 数据传输模式，使用服务器被动模式，客户端主动连接主动关闭，这样ftp服务器就不会出现大量的TIME_WAIT问题
		ftpClient.enterLocalPassiveMode();
		// 获取ftp登录应答代码，验证是否登陆成功
		if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
			ftpClientQueue.add(ftpClient);
			throw new RuntimeException("FTP：登录失败！");
		}

		// 切换到项目根目录
		if (!ftpClient.changeWorkingDirectory(ftpConfiguration.getRoot())) {
			ftpClientQueue.add(ftpClient);
			throw new RuntimeException("FTP：根目录切换失败！");
		}
	}

	/**
	 * 在指定的目录下，保存一个文件
	 * 
	 * @param directory
	 * @param filename
	 * @param inputStream
	 * @throws Exception
	 */
	public void storeFile(String directory, String filename, ByteArrayInputStream inputStream) throws Exception {
		ftp(directory, new FtpHandler() {

			@Override
			public void handle(FTPClient ftpClient) throws Exception {
				if (!ftpClient.storeFile(filename, inputStream))
					throw new RuntimeException(getExceptionInfo());
			}

			@Override
			public String getExceptionInfo() {
				return "文件上传失败";
			}
		});
	}

	/**
	 * 读取指定目录下的一个文件
	 * 
	 * @param directory
	 * @param filename
	 * @param outputStream
	 * @throws Exception
	 */
	public void retrieveFile(String directory, String filename, ByteArrayOutputStream outputStream) throws Exception {
		ftp(directory, new FtpHandler() {

			@Override
			public void handle(FTPClient ftpClient) throws Exception {
				try {
					checkFile(ftpClient, filename);
					if (!ftpClient.retrieveFile(filename, outputStream)) {
						throw new RuntimeException(getExceptionInfo());
					}
				} catch (Exception e) {
					throw e;
				}
			}

			@Override
			public String getExceptionInfo() {
				return "文件下载失败";
			}
		});
	}

	/**
	 * 删除指定目录下的一个文件
	 * 
	 * @param directory
	 * @param fileName
	 * @throws Exception
	 */
	public void deleteFile(String directory, String filename) throws Exception {
		ftp(directory, new FtpHandler() {

			@Override
			public void handle(FTPClient ftpClient) throws Exception {
				try {
					checkFile(ftpClient, filename);
					if (!ftpClient.deleteFile(filename))
						throw new RuntimeException(getExceptionInfo());
				} catch (Exception e) {
					throw e;
				}
			}

			@Override
			public String getExceptionInfo() {
				return "文件删除失败";
			}
		});
	}

	private void checkFile(FTPClient ftpClient, String fileName) throws Exception {
		if (ftpClient.listFiles(fileName).length == 0)
			throw new RuntimeException("文件不存在");
	}

	/**
	 * 获取指定目录下的文件列表
	 * 
	 * @param directory
	 * @return
	 * @throws Exception
	 */
	public List<FTPFile> listFiles(String directory) throws Exception {
		List<FTPFile> ftpFiles = new ArrayList<>();

		ftp(directory, new FtpHandler() {

			@Override
			public void handle(FTPClient ftpClient) throws IOException {
				ftpFiles.addAll(Arrays.asList(ftpClient.listFiles()));
			}

			@Override
			public String getExceptionInfo() {
				return "获取文件列表失败！";
			}
		});

		return ftpFiles;
	}

	// 处理ftp时的可服用代码，待验证该方式的可行性。
	private void ftp(String directory, FtpHandler ftpHandler) throws Exception {
		FTPClient ftpClient = null;
		try {
			// 获取FTP客户端
			ftpClient = getFTPClient();
			// 切换到项目根目录
			if (!ftpClient.changeWorkingDirectory(directory)) {
				throw new RuntimeException("FTP：指定目录切换失败！");
			}
			ftpHandler.handle(ftpClient);

		} catch (Exception e) {
			e.printStackTrace();
			throw e;
			// throw new RuntimeException(ftpHandler.getExceptionInfo());
		} finally {
			if (ftpClient == null)
				return;

			ftpClientQueue.add(ftpClient);
			try {
				// 切换回根目录
				if (ftpClient.isConnected())
					ftpClient.changeToParentDirectory();
			} catch (IOException e) {
				logger.warn(e.getMessage());
			}

		}
	}

	/**
	 * 考虑到代码的复用性，这里抽取不同之处。
	 * 
	 * @author 宋永
	 *
	 */
	private interface FtpHandler {

		public void handle(FTPClient ftpClient) throws Exception;

		public default String getExceptionInfo() {
			return "FTP:操作失败!";
		}

	}

}
