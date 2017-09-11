package com.bpt.service.email;



import java.io.File;
import javax.mail.BodyPart;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;

public class Email {
	
	//邮件的标题
	private String subject = null;
	
	//邮件的内容，由文本、附件等多个要素组成
	private Multipart multipart = new MimeMultipart();
	
	

	public String getSubject() {
		return subject;
	}
	
	public void setSubject(String subject) {
		this.subject = subject;
	}
	
	public Multipart getMultipart() {
		return multipart;
	}
	
	public void setContent(String content) throws MessagingException {
		BodyPart bodyPart = new MimeBodyPart(); 
		//设置邮件内容及格式
		bodyPart.setContent(content, "text/html; charset=utf-8");
		multipart.addBodyPart(bodyPart);
	}
	
	public void setAttachment(File file) throws MessagingException {
//		BodyPart bodyPart = new MimeBodyPart();
//		DataSource dataSource = new FileDataSource(file);
//		DataHandler dataHandler = new DataHandler(dataSource);
//		//设置附件名称的格式，避免附件中文乱码
//		sun.misc.BASE64Encoder code = new sun.misc.BASE64Encoder();
//		//设置附件的标题
//		bodyPart.setFileName("=?GBK?B?"+code.encode(file.getName().getBytes())+"?=");
//		//设置附件的内容
//		bodyPart.setDataHandler(dataHandler);
//		multipart.addBodyPart(bodyPart);
	}

}
