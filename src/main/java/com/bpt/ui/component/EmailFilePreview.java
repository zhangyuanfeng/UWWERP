package com.bpt.ui.component;

import java.io.InputStream;
import java.util.Properties;

import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * 用来浏览Email格式的弹窗
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EmailFilePreview extends AbstractFilePreview {

	private Label subjectValue;
	private Label senderValue;
	private Label sendDateValue;
	private Label contentValue;

	public EmailFilePreview() {
		initUI();
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		VerticalLayout summaryLayout = buildSummaryLayout();
		mainLayout.addComponent(summaryLayout);

		VerticalLayout contentLayout = buildContentLayout();
		mainLayout.addComponent(contentLayout);
	}

	private VerticalLayout buildContentLayout() {
		VerticalLayout contentLayout = new VerticalLayout();
		contentValue = new Label();
		contentValue.setContentMode(ContentMode.HTML);
		contentLayout.addComponent(contentValue);
		return contentLayout;
	}

	private VerticalLayout buildSummaryLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		// Subject
		HorizontalLine subjectLayout = new HorizontalLine();
		mainLayout.addComponent(subjectLayout);
		Label subjectCaption = new Label("Subject :");
		subjectCaption.setWidth("80px");
		subjectLayout.addComponent(subjectCaption);
		subjectValue = new Label();
		subjectLayout.addComponent(subjectValue);

		// Sender
		HorizontalLine senderLayout = new HorizontalLine();
		mainLayout.addComponent(senderLayout);
		Label senderCaption = new Label("Sender :");
		senderCaption.setWidth("80px");
		senderLayout.addComponent(senderCaption);
		senderValue = new Label();
		senderLayout.addComponent(senderValue);

		// SendDate
		HorizontalLine sendDateLayout = new HorizontalLine();
		mainLayout.addComponent(sendDateLayout);
		Label sendDateCaption = new Label("SendDate :");
		sendDateCaption.setWidth("80px");
		sendDateLayout.addComponent(sendDateCaption);
		sendDateValue = new Label();
		sendDateLayout.addComponent(sendDateValue);

		mainLayout.addComponent(new Label("<hr />", ContentMode.HTML));
		return mainLayout;
	}

	private static String getHtmlFromMessage(MimeMessage message) throws Exception {
		StringBuffer buffer = new StringBuffer();

		if (message.isMimeType("multipart/*") || message.isMimeType("MULTIPART/*")) {

			Multipart multipart = (Multipart) message.getContent();
			for (int i = 0; i < multipart.getCount(); i++) {
				buffer.append(prasePart(multipart.getBodyPart(i)));
			}

		} else if (message instanceof Part) {
			// 这里也许还要特殊处理
			Part part = message;
			buffer.append(part.getContent());
		} else {
			buffer.append(message.getContent());
		}

		return buffer.toString();
	}

	/**
	 * 暂且只返回html类型的内容
	 * 
	 * @param part
	 * @return
	 * @throws Exception
	 */
	private static String prasePart(Part part) throws Exception {

		StringBuilder body = new StringBuilder();

		if (part.isMimeType("text/plain") && !part.getContentType().contains("name")) {
			// 文本类型：直接处理
			// body.append((String) part.getContent());
		} else if (part.isMimeType("text/html") && !part.getContentType().contains("name")) {
			// 将html类型的文件返回
			body.append((String) part.getContent());
		} else if (part.isMimeType("multipart/*")) {
			// 多部分：迭代处理
			Multipart multipart = (Multipart) part.getContent();
			for (int i = 0; i < multipart.getCount(); i++) {
				body.append(prasePart(multipart.getBodyPart(i)));
			}
		} else if (part.isMimeType("message/rfc822")) {
			// body.append(prasePart((Part) part.getContent()));
		} else {

		}

		return body.toString();
	}

	private static MimeMessage getMimeMessage(InputStream inputStream) throws Exception {
		Properties properties = System.getProperties();
		properties.put("mail.host", "smtp.dummydomain.com");
		properties.put("mail.transport.protocol", "smtp");
		Session session = Session.getDefaultInstance(properties);
		MimeMessage message = new MimeMessage(session, inputStream);
		inputStream.close();

		return message;
	}

	@Override
	public void loadData(InputStream inputStream) throws Exception {
		// 将输入流中的信息转换称MimeMessage
		MimeMessage message = getMimeMessage(inputStream);

		// 从message中取出部分常用的数据并展示出来
		subjectValue.setValue(message.getSubject());
		senderValue.setValue(message.getFrom()[0].toString());
		sendDateValue.setValue(message.getSentDate().toString());
		// contentValue已经设置过使用HTML格式来呈现类容，所以只需要返回HTML格式的数据即可
		contentValue.setValue(getHtmlFromMessage(message));

	}

}
