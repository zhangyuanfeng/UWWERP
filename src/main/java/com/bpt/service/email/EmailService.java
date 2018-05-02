package com.bpt.service.email;

import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import javax.annotation.PostConstruct;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.configuration.EmailConfiguration;
import com.bpt.ui.view.physical.Contract.PriceCenter.ApprovePriceViewWindow;
import com.sun.mail.util.MailSSLSocketFactory;

@Service
public class EmailService {

	@Autowired
	private EmailConfiguration emailConfiguration;

	// 配置信息
	private static Properties properties = new Properties();

	private final Logger logger = LoggerFactory.getLogger(EmailService.class);
	
	@PostConstruct
	private void initMethod() {
		// 定义邮件服务器的配置参数
		properties.put("mail.smtp.host", emailConfiguration.getHost());
		properties.put("mail.smtp.port", emailConfiguration.getPort());
		properties.put("mail.smtp.auth", emailConfiguration.getAuth());
		properties.put("userName", emailConfiguration.getUserName());
		properties.put("password", emailConfiguration.getPassword());

		// SSL 安全套接字连接

		logger.info("Host:"+emailConfiguration.getHost());
		
		 if (emailConfiguration.getHost().contains("qq.com")||emailConfiguration.getHost().contains("brightpointtrd")) {
			 logger.info("SSL Contect");
			 properties.put("mail.smtp.starttls.enable", "true");
			 properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
		     MailSSLSocketFactory sf;
			try {
				sf = new MailSSLSocketFactory();
			     sf.setTrustAllHosts(true); 
			     properties.put("mail.smtp.ssl.enable", "true");
			     properties.put("mail.smtp.ssl.socketFactory", sf);
			} catch (GeneralSecurityException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

	 }else{
		 properties.put("mail.smtp.starttls.enable", "true");
	 }

		properties.setProperty("mail.smtp.socketFactory.port", emailConfiguration.getPort());
		properties.setProperty("mail.smtp.socketFactory.fallback", "false");
	}

	public void sendEmail(Email email, List<String> addresses) throws Exception {
		List<InternetAddress> internetAddresses = new ArrayList<>();
		for (String address : addresses) {
			internetAddresses.add(new InternetAddress(address));
		}

		sendMail(email, internetAddresses.toArray(new InternetAddress[internetAddresses.size()]), null);
	}
	
	public void sendEmail(Email email, List<String> addresses, List<String> ccaddresses) throws Exception {
		List<InternetAddress> internetAddresses = new ArrayList<>();
		for (String address : addresses) {
			internetAddresses.add(new InternetAddress(address));
		}
		List<InternetAddress> internetCCAddresses = new ArrayList<>();
		for (String ccaddress : ccaddresses) {
			if(!ccaddress.trim().isEmpty())
				internetCCAddresses.add(new InternetAddress(ccaddress));
		}
		sendMail(email, internetAddresses.toArray(new InternetAddress[internetAddresses.size()]),internetCCAddresses.toArray(new InternetAddress[internetCCAddresses.size()]));
	}

	public void sendEmail(Email email, String address) throws Exception {
		sendMail(email, new InternetAddress[] { new InternetAddress(address) },null);
	}

	private void sendMail(Email email, InternetAddress[] addresses,InternetAddress[] ccaddresses) throws AddressException, MessagingException {
		// 获取邮件服务器与代理的会话连接
		Session session = Session.getInstance(properties,
				new EmailAuthenticator(properties.getProperty("userName"), properties.getProperty("password")));

		// 调试邮件的发送过程
		// 如果session.setDebug(false)，需要部署在独立的Tomcat中
		// 如果session.setDebug(true)，需要部署在STS内置的Tomcat中
		//session.setDebug(true);

		// 获取基于连接会话的消息传送器
		Transport transport = session.getTransport("smtp");
		transport.connect(properties.getProperty("mail.smtp.host"),
				Integer.parseInt(properties.getProperty("mail.smtp.port")), properties.getProperty("userName"),
				properties.getProperty("password"));

		// 创建邮件载体
		MimeMessage message = new MimeMessage(session);
		// 设置发件人地址
		message.setFrom(new InternetAddress(properties.getProperty("userName")));
		// 设置收件人地址
		message.addRecipients(Message.RecipientType.TO, addresses);
		if(ccaddresses!= null&&ccaddresses.length >0){
			message.addRecipients(Message.RecipientType.CC, ccaddresses);
		}
		// 设置邮件的主题
		message.setSubject(email.getSubject());
		// 设置邮件的内容
		message.setContent(email.getMultipart());
		// 设置邮件的时间
		message.setSentDate(new Date());
		// 保存邮件
		message.saveChanges();
		// 发送邮件
		transport.sendMessage(message, message.getAllRecipients());

	}
}
