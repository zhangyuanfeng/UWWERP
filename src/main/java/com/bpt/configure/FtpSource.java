package com.bpt.configure;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.configuration.FtpConfiguration;
import com.bpt.util.FtpFileReceiver;
/**
 * FTP数据源
 * @author 周昌旭
 *
 */
@Component
@Scope("prototype")
public class FtpSource {

	@Autowired
	private FtpConfiguration ftpConfiguration;
	// 接收器
	private FtpFileReceiver receiver;
	public FtpSource(FtpFileReceiver receiver) {
		this.receiver=receiver;
	}
	// 上传文件至FTP
	public void getStream() {
		// 创建FTP客户端
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取ftp登录应答代码
			int replyCode = ftpClient.getReplyCode();
			//设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode))
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP");
			ByteArrayInputStream bis = new ByteArrayInputStream(receiver.getFos().toByteArray());
			//String name = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(receiver.getOldName());
			ftpClient.storeFile(receiver.getNewName(), bis);
			// 关闭连接
			ftpClient.disconnect();

		} catch (IOException e) {
			e.getStackTrace();
			System.out.println(e.getStackTrace());
		}
	}

	// 删除文件从FTP的方法
	public  void deleteFileFtp(String fileName){
		FTPClient ftpClient = new FTPClient();
		try {
			// 连接FTP服务器
			ftpClient.connect(ftpConfiguration.getAddress(), ftpConfiguration.getPort());
			// 登录FTP服务器
			ftpClient.login(ftpConfiguration.getUsername(), ftpConfiguration.getPassword());
			// 获取FTP登录应答代码
			int replyCode = ftpClient.getReplyCode();
			//设置传输文件的类型为二进制类型  
			ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
			ftpClient.setControlEncoding("UTF-8");
			// 验证是否登陆成功
			if (FTPReply.isPositiveCompletion(replyCode))
				// 切换目录
				ftpClient.changeWorkingDirectory("/ERP");
			try {
				ftpClient.deleteFile(fileName);
			} catch (Exception e) {
				e.getMessage();
				System.out.println("删除文件失败！请检查系统FTP设置,并确认FTP服务启动");
			}
			ftpClient.disconnect();
		} catch (Exception e) {
			e.getStackTrace();
			System.out.println("删除文件失败！");
		}
	}



}
