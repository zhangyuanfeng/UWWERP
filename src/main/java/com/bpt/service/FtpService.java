package com.bpt.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue;

import javax.annotation.PostConstruct;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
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

	private final ConcurrentLinkedQueue<FTPClient> ftpClientQueue = new ConcurrentLinkedQueue<>();

	@PostConstruct
	private void init() {
		// 根据配置初始化
		for (int i = 0; i < ftpConfiguration.getMaxConnections(); i++) {
			ftpClientQueue.add(new FTPClient());
		}
	}
	
	private void poll(){
		ftpClientQueue.poll();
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
			public void handle(FTPClient ftpClient) throws IOException {
				ftpClient.storeFile(filename, inputStream);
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
			public void handle(FTPClient ftpClient) throws IOException {
				ftpClient.retrieveFile(filename, outputStream);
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
	public void deleteFile(String directory, String fileName) throws Exception {
		ftp(directory, new FtpHandler() {

			@Override
			public void handle(FTPClient ftpClient) throws IOException {
				ftpClient.deleteFile(fileName);
			}

			@Override
			public String getExceptionInfo() {
				return "文件删除失败";
			}
		});
	}

	// 处理ftp时的可服用代码，待验证该方式的可行性。
	private void ftp(String directory, FtpHandler ftpHandler) throws Exception {
		// 创建FTP客户端
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			ftpClient.setControlEncoding("UTF-8");
			// 获取ftp登录应答代码，验证是否登陆成功
			if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
				throw new RuntimeException("FTP：登录失败！");
			}

			// 切换到项目根目录
			if (!ftpClient.changeWorkingDirectory(ftpConfiguration.getRoot())) {
				throw new RuntimeException("FTP：根目录切换失败！");
			}

			// 切换到项目根目录
			if (!ftpClient.changeWorkingDirectory(directory)) {
				throw new RuntimeException("FTP：指定目录切换失败！");
			}

			ftpHandler.handle(ftpClient);
		} catch (Exception e) {
			throw new RuntimeException(ftpHandler.getExceptionInfo());
		} finally {
			if (ftpClient.isConnected()) {
				try {
					logger.debug("disconnect()");
					// 关闭连接
					ftpClient.disconnect();
				} catch (Exception e) {
					logger.warn("FTP：关闭连接失败！");
				}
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

		public void handle(FTPClient ftpClient) throws IOException;

		public default String getExceptionInfo() {
			return "操作失败";
		}

	}

}
