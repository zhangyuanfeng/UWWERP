package com.bpt.service.email;

import java.util.List;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.MimetypesFileTypeMap;
import javax.mail.BodyPart;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;
import javax.mail.util.ByteArrayDataSource;

import com.bpt.ui.view.message.Attachment;

public class Email {

	// 邮件的标题
	private String subject = null;

	// 邮件的内容，由文本、附件等多个要素组成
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
		// 设置邮件内容及格式
		bodyPart.setContent(content, "text/html; charset=utf-8");
		multipart.addBodyPart(bodyPart);
	}

	public void addAttachments(List<Attachment> attachments) throws Exception {
		for (Attachment attachment : attachments) {
			addAttachment(attachment);
		}
	}

	/**
	 * 添加附件
	 * 
	 * @param attachment
	 * @throws Exception
	 */
	private void addAttachment(Attachment attachment) throws Exception {
		BodyPart bodyPart = new MimeBodyPart();
		// 这里使用字节数组
		DataSource dataSource = new ByteArrayDataSource(attachment.getData(),
				new MimetypesFileTypeMap().getContentType(attachment.getFileName()));
		DataHandler dataHandler = new DataHandler(dataSource);
		// 设置附件的标题，编码避免乱码
		bodyPart.setFileName(MimeUtility.encodeWord(attachment.getFileName(), "gb2312", null));
		// 设置附件的内容
		bodyPart.setDataHandler(dataHandler);
		multipart.addBodyPart(bodyPart);
	}

}
