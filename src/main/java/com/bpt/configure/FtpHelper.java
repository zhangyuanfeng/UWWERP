package com.bpt.configure;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.FtpConfiguration;

@Component
@Scope("prototype")
public class FtpHelper {

	@Autowired
	private FtpConfiguration ftpConfiguration;

	// 目录
	private String directory;

	private final Logger logger = LoggerFactory.getLogger(FtpHelper.class);

	public FtpHelper(String directory) {
		this.directory = directory;
	}

	public void storeFile(String filename, ByteArrayInputStream inputStream) {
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
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode)) {

				// 切换目录
				if (ftpClient.changeWorkingDirectory(directory)) {
					ftpClient.storeFile(filename, inputStream);
				} else {
					logger.warn("FTP:目录切换失败");
				}
			} else {
				logger.warn("FTP:登录失败");
			}
		} catch (IOException e) {
			logger.warn(e.getStackTrace().toString());
		} finally {
			// 关闭连接
			try {
				
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				logger.warn(e.getStackTrace().toString());
			}
		}
	}

	public void retrieveFile(String filename, ByteArrayOutputStream outputStream) {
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
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode)) {

				if (ftpClient.changeWorkingDirectory(directory)) {
					ftpClient.retrieveFile(filename, outputStream);
				} else {
					logger.warn("FTP:目录切换失败");
				}
			} else {
				logger.warn("FTP:登录失败");
			}
		} catch (Exception e) {
			logger.warn(e.getMessage());
		} finally {
			// 关闭连接
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				e.printStackTrace();
				logger.warn(e.getStackTrace().toString());
			}
		}

	}

	public byte[] retrieveFile(String filename) {
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		retrieveFile(filename, outputStream);
		return outputStream.toByteArray();
	}

	// 从FTP删除文件的方法
	public void deleteFile(String fileName) {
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
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode)) {

				// 切换目录
				if (ftpClient.changeWorkingDirectory(directory)) {
					ftpClient.deleteFile(fileName);
				} else {
					logger.warn("FTP:目录切换失败");
				}
			} else {
				logger.warn("FTP:登录失败");
			}

		} catch (Exception e) {
			logger.warn("删除文件失败！");
		} finally {
			// 关闭连接
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				e.printStackTrace();
				logger.warn(e.getStackTrace().toString());
			}
		}
	}

	// 从FTP删除文件的方法
	public FTPFile[] getFiles() {
		FTPFile[] fileArr = null;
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
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode)) {

				// 切换目录
				if (ftpClient.changeWorkingDirectory(directory)) {
					fileArr = ftpClient.listFiles();
				} else {
					logger.warn("FTP:目录切换失败");
				}
			} else {
				logger.warn("FTP:登录失败");
			}

		} catch (Exception e) {
			logger.warn("删除文件失败！");
			return fileArr;
		} finally {
			// 关闭连接
			try {
				ftpClient.quit();
				ftpClient.disconnect();
			} catch (IOException e) {
				logger.warn(e.getStackTrace().toString());
				return fileArr;
			}

		}

		return fileArr;
	}
}
