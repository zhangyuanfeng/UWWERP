package com.bpt.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Iowf;
import com.bpt.repository.IowfRepository;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailAuthenticator;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;

@Service
public class IowfService {

	@Autowired
	private IowfRepository iowfRepository;
	
	private static Properties properties = new Properties();

	public void sendIOWFEmail() {
		properties.put("mail.smtp.host", "smtp.office365.com");
		properties.put("mail.smtp.port", "25");
		properties.put("mail.smtp.auth", "true");
		properties.put("userName", "registration@ironoreforum.sg");
		properties.put("password", "Jup40397");
		
		properties.put("mail.smtp.starttls.enable", "true");
		properties.setProperty("mail.smtp.socketFactory.port", "25");
		properties.setProperty("mail.smtp.socketFactory.fallback", "false");
		
		List<Iowf> chineseUsers = iowfRepository.findByLang("CHN");
				
		for(Iowf iowf:chineseUsers) {
			Email email = new Email();
			try {
				email.setSubject("Invitation to 2021 Singapore Iron Ore Forum - Virtual Conference 诚挚邀请您参与第8届铁矿石论坛 - 虚拟会议");
				
				List<String> content = new ArrayList<>();
				
				StringBuffer title = new StringBuffer();
				title.append(iowf.getName());
				title.append(":");
				
				content.add(title.toString());
				
				StringBuffer sp0 = new StringBuffer();			
				sp0.append("");
				content.add(sp0.toString());
				
				StringBuffer p1 = new StringBuffer();				
				p1.append("感谢您长期以来对新加坡铁矿石论坛的厚爱和支持。今年新加坡铁矿石论坛订于2021年7月13日线上举行，我们诚挚邀请您再次参与，请登录 www.ironoreforum.sg 办理注册，如果您已经注册，敬请关注论坛实时发布的最新消息。期待与所有新加坡铁矿石论坛的忠实朋友们7月13日云上见！");
				content.add(p1.toString());
				
				StringBuffer sp1 = new StringBuffer();			
				sp1.append("");
				content.add(sp1.toString());
				
				StringBuffer p2 = new StringBuffer();
				p2.append("预知第8届铁矿石论坛完整议程和嘉宾阵容，请点击");
				p2.append("<a href=\"https://x.edm.sgx.com/ats/msg.aspx?sg1=5593721b6fb0235b1f0d1185d94dd785%c2%a0\">");
				p2.append("这里");
				p2.append("</a>");
				
				content.add(p2.toString());
				
				StringBuffer sp2 = new StringBuffer();			
				sp2.append("");
				content.add(sp2.toString());
				
				StringBuffer p3 = new StringBuffer();
				p3.append("报名过程中遇到任何问题，请电邮至 registration@ironoreforum.sg 联系我们。");
				content.add(p3.toString());
				
				StringBuffer sp3 = new StringBuffer();			
				sp3.append("");
				content.add(sp3.toString());
				
				StringBuffer p4 = new StringBuffer();				
				p4.append("Thank you for your long-standing support to the Singapore Iron Ore Forum. Singapore Iron Ore Forum 2021 is scheduled to be held online on July 13, 2021. We sincerely invite you to participate again.");
				content.add(p4.toString());
				
				StringBuffer sp4 = new StringBuffer();			
				sp4.append("");
				content.add(sp4.toString());
				
				StringBuffer p5 = new StringBuffer();				
				p5.append("Please proceed to www.ironoreforum.sg to register. If you have already registered, please stay tuned for the latest news released on the official website.");
				content.add(p5.toString());
				
				StringBuffer sp5 = new StringBuffer();			
				sp5.append("");
				content.add(sp5.toString());
				
				StringBuffer p6 = new StringBuffer();				
				p6.append("Looking forward to receiving all faithful friends at Singapore Iron Ore Forum virtually on July 13, 2021!");
				content.add(p6.toString());
				
				StringBuffer sp6 = new StringBuffer();			
				sp6.append("");
				content.add(sp6.toString());
				
				StringBuffer p7 = new StringBuffer();
				p7.append("Please click ");
				p7.append("<a href=\"https://x.edm.sgx.com/ats/msg.aspx?sg1=92fc41a8b433149254d38b5084e01fd5%c2%a0\">");
				p7.append("here");
				p7.append("</a>");
				p7.append(" to find details of the full agenda and Speaks lineup of 2021 SIOF.");
				content.add(p7.toString());
				
				StringBuffer sp7 = new StringBuffer();			
				sp7.append("");
				content.add(sp7.toString());
				
				StringBuffer p8 = new StringBuffer();				
				p8.append("If you encounter any issues during registration, please contact us at registration@ironoreforum.sg .");
				content.add(p8.toString());
				
				StringBuffer sp8 = new StringBuffer();			
				sp8.append("");
				content.add(sp8.toString());
				
				StringBuffer sp9 = new StringBuffer();			
				sp9.append("");
				content.add(sp9.toString());
				
				StringBuffer p9 = new StringBuffer();	
				p9.append("Kind Regards | Mit freundlichen Gruessen | 顺祝商祺");
				content.add(p9.toString());
				
				StringBuffer sp10 = new StringBuffer();			
				sp10.append("");
				content.add(sp10.toString());
				
				StringBuffer p10 = new StringBuffer();	
				p10.append("Singapore Iron Ore Forum 2021");
				content.add(p10.toString());
				
				StringBuffer p11 = new StringBuffer();	
				p11.append("**An Official Event of Singapore International Ferrous Week 2021**");
				content.add(p11.toString());
				
				StringBuffer sp11 = new StringBuffer();			
				sp11.append("");
				content.add(sp11.toString());
				
				StringBuffer p12 = new StringBuffer();	
				p12.append("T: (65) 6593 1397   |   F: (65) 6223 3290   |   E: registration@ironoreforum.sg  ");
				content.add(p12.toString());
				
				StringBuffer contentBuffer = new StringBuffer();
			
				for (String line : content) {
					contentBuffer.append(line);
					contentBuffer.append("<br>");
				}
				
				email.setContent(contentBuffer.toString());
				sendEmail(email,iowf.getEmail());
				
			} catch (Exception e) {
				e.printStackTrace();
				NotificationUtil.error("Send Failed!");
			}
			
		}
		
	}

	private void sendEmail(Email email, String address) throws Exception {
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
