package com.bpt.configure;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.configuration.FtpConfiguration;
import com.bpt.util.FtpFileReceiver;
import com.vaadin.server.StreamResource.StreamSource;

/**
 * FTP数据源
 * 
 * @author 周昌旭
 *
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class FtpSource implements StreamSource {

	@Autowired
	private FtpConfiguration ftpConfiguration;

	private String newName;
	// 接收器
	private FtpFileReceiver receiver;
	
	private final Logger logger = LoggerFactory.getLogger(FtpSource.class);

	public FtpSource(FtpFileReceiver receiver) {
		this.receiver = receiver;
	}

	public FtpSource(String newName) {
		this.newName = newName;
	}

	// 上传文件至FTP
	public void uploadFileFtp() {
		// 创建FTP客户端
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取ftp登录应答代码
			int replyCode = ftpClient.getReplyCode();
			// 设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			ftpClient.enterLocalPassiveMode();
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode))
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP/EventFile/");
			ByteArrayInputStream bis = new ByteArrayInputStream(receiver.getFos().toByteArray());
			// String name = UUID.randomUUID().toString() + "." +
			// FileUtil.getExtensionName(receiver.getOldName());
			ftpClient.storeFile(receiver.getNewName(), bis);
			// 关闭连接

		} catch (IOException e) {
			logger.warn(e.getStackTrace().toString());
		} finally {
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	// 从FTP删除文件的方法
	public void deleteFileFtp(String fileName) {
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取FTP登录应答代码
			int replyCode = ftpClient.getReplyCode();
			// 设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			//ftpClient.enterLocalPassiveMode();
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode))
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP/EventFile/");
			try {
				ftpClient.deleteFile(fileName);
			} catch (Exception e) {
				e.getMessage();
				logger.warn("删除文件失败！请检查系统FTP设置,并确认FTP服务启动");
			}

		} catch (Exception e) {
			e.getStackTrace();
			logger.warn("删除文件失败！");
		} finally {
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				e.printStackTrace();
			}

		}
	}

	@Override
	public InputStream getStream() {

		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取FTP登录应答代码
			int replyCode = ftpClient.getReplyCode();
			// 设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			ftpClient.enterLocalPassiveMode();
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode)) {
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP/EventFile/");
				ftpClient.retrieveFile(newName, buffer);
			}

		} catch (Exception e) {
			logger.warn(e.getMessage());
		} finally {
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return new ByteArrayInputStream(buffer.toByteArray());

	}

}
