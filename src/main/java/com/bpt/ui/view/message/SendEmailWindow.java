package com.bpt.ui.view.message;

import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractEventFile;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.RichTextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SendEmailWindow extends Window {

	private TextField emailSubject;
	private TextField emailAddresses;
	private RichTextArea emailContent;

	private Button sendBtn;
	private ConfirmButton cancleBtn;

	@Autowired
	private EmailService emailService;

	private EmailDataSource emailDataSource;

	public SendEmailWindow() {

	}

	public SendEmailWindow(EmailDataSource emailDataSource) {
		this.emailDataSource = emailDataSource;
	}

	@PostConstruct
	private void init() {
		center();
		setModal(true);
		setCaption("<b>" + StringConstants.SEND_EMAIL + "</b>");
		setCaptionAsHtml(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		VerticalLayout emailLayout = buildEmailLayout();
		mainLayout.addComponent(emailLayout);

		HorizontalLayout btnLayout = buildBtn();
		mainLayout.addComponent(btnLayout);

		initData();
	}

	private void initData() {
		if (emailDataSource == null)
			return;

		emailSubject.setValue(emailDataSource.getSubjetct());

		emailAddresses.setValue(ItemEnum.getInstance().EMAIL_RECEIVER_DEFAULT_RECEIVER.getItem().getDescription());

		List<String> content = emailDataSource.getContent();
		StringBuffer contentBuffer = new StringBuffer();
		for (String line : content) {
			contentBuffer.append(line);
			contentBuffer.append("<br>");
		}
		emailContent.setValue(contentBuffer.toString());

	}

	private HorizontalLayout buildBtn() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setWidth("100%");
		mainLayout.setSpacing(true);

		String width = "300px";
		// 发送按钮
		sendBtn = new Button(StringConstants.SEND);
		sendBtn.setWidth(width);
		sendBtn.setImmediate(true);
		mainLayout.addComponent(sendBtn);
		mainLayout.setComponentAlignment(sendBtn, Alignment.MIDDLE_CENTER);
		sendBtn.setIcon(FontAwesome.SEND_O);
		sendBtn.addStyleName("erp-btn erp-primary erp-mr-10");
		sendBtn.addClickListener((e) -> {
			sendEmail();
		});

		cancleBtn = new ConfirmButton(StringConstants.CANCLE);
		cancleBtn.setInfo("Do you want to cancle this operation?");
		cancleBtn.setWidth(width);
		mainLayout.addComponent(cancleBtn);
		mainLayout.setComponentAlignment(cancleBtn, Alignment.MIDDLE_CENTER);
		cancleBtn.setIcon(FontAwesome.ERASER);
		cancleBtn.addStyleName("erp-btn erp-dark erp-mr-10");
		cancleBtn.addClickListener((e) -> {
			close();
		});
		return mainLayout;
	}

	private VerticalLayout buildEmailLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		// 主题
		emailSubject = new TextField(StringConstants.SUBJECT);
		emailSubject.setInputPrompt(StringConstants.SUBJECT);
		emailSubject.setWidth("100%");
		mainLayout.addComponent(emailSubject);

		emailAddresses = new TextField(StringConstants.EMAIL_ADDRESSES);
		emailAddresses.setSizeFull();
		emailAddresses.setInputPrompt(StringConstants.EMAIL_ADDRESSES_INPUT_PROMPT);
		emailAddresses.setWidth("100%");
		mainLayout.addComponent(emailAddresses);

		// 邮件内容
		emailContent = new RichTextArea(StringConstants.CONTENT);
		emailContent.addStyleName("crm-mt");
		emailContent.setWidth("100%");
		emailContent.setHeight("350px");
		mainLayout.addComponent(emailContent);

		return mainLayout;
	}

	private void sendEmail() {
		sendBtn.setEnabled(false);

		String subject = emailSubject.getValue();
		String addresses = emailAddresses.getValue();
		String content = emailContent.getValue();

		if (subject.isEmpty()) {
			NotificationUtil.error("Please input the subject!");
			sendBtn.setEnabled(true);
			return;
		}
		if (addresses.isEmpty()) {
			NotificationUtil.error("Please input the addresses!");
			sendBtn.setEnabled(true);
			return;
		}

		if (content.isEmpty()) {
			NotificationUtil.error("Please input the content!");
			sendBtn.setEnabled(true);
			return;
		}

		String[] addressesArray = addresses.split(";");
		if (addressesArray.length == 0) {
			NotificationUtil.error("Please input the right addresses!");
			sendBtn.setEnabled(true);
			return;
		}
		List<String> addressesList = Arrays.asList(addressesArray);

		try {
			Email email = new Email();
			email.setSubject(subject);
			email.setContent(content);
			// 还有附件待处理

			emailService.sendEmail(email, addressesList);
			NotificationUtil.success("Lucky, Send success!");
			close();
		} catch (Exception e) {
			NotificationUtil.error("Unlucky, Send Failed!");
			sendBtn.setEnabled(true);
		}
	}

	public interface EmailDataSource {
		// 获取主题
		public String getSubjetct();

		// 获取内容，每个字符串代表一段文本内容
		public List<String> getContent();

		// 附件
		public List<ContractEventFile> getAttachments();
	}
}
