package com.bpt.ui.view.message;

import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.configuration.EmailConfiguration;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailService;
import com.bpt.ui.view.BaseView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.RichTextArea;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EmailView.EMAIL_VIEW)
public class EmailView extends CustomComponent implements BaseView {

	public final static String EMAIL_VIEW = "emailView";

	private TextField emailSubject;
	private RichTextArea emailContent;
	private TextArea emailAddresses;
	private Button sendBtn;
	private Button cleanBtn;

	@Autowired
	private EmailConfiguration emailConfiguration;
	@Autowired
	private EmailService emailService;

	@PostConstruct
	private void init() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		mainLayout.addComponent(buildTitle());

		HorizontalLayout layout = new HorizontalLayout();
		layout.setWidth("100%");
		layout.setSpacing(true);
		mainLayout.addComponent(layout);

		VerticalLayout emailLayout = buildEmailLayout();
		layout.addComponent(emailLayout);

		VerticalLayout addresses = buildAddresses();
		layout.addComponent(addresses);
		layout.setExpandRatio(addresses, 1.0f);

		mainLayout.addComponent(buildBtn());
	}

	private HorizontalLayout buildBtn() {
		HorizontalLayout mainLayout = new HorizontalLayout();
		mainLayout.setSpacing(true);
		// 发送按钮
		sendBtn = new Button("立即发送");
		mainLayout.addComponent(sendBtn);
		sendBtn.setIcon(FontAwesome.SEND_O);
		sendBtn.addStyleName("erp-btn erp-primary erp-mr-10");

		sendBtn.addClickListener((e) -> {
			sendEmail();
		});

		cleanBtn = new Button("全部清空");
		mainLayout.addComponent(cleanBtn);
		cleanBtn.setIcon(FontAwesome.ERASER);
		cleanBtn.addStyleName("erp-btn erp-dark erp-mr-10");
		cleanBtn.addClickListener((e) -> {
			clear();
		});
		return mainLayout;
	}

	private void clear() {
		emailSubject.clear();
		emailContent.clear();
		emailAddresses.clear();
	}

	private HorizontalLayout buildTitle() {
		HorizontalLayout titleLayout = new HorizontalLayout();
		titleLayout.setWidth("100%");

		Label titleName = new Label("Test Send The Email.");
		titleLayout.addComponent(titleName);
		titleLayout.setComponentAlignment(titleName, Alignment.MIDDLE_LEFT);
		// 发件人
		Label serverName = new Label(StringConstants.SERVER + ": " + emailConfiguration.getUserName());
		titleLayout.addComponent(serverName);
		titleLayout.setComponentAlignment(serverName, Alignment.MIDDLE_RIGHT);

		return titleLayout;
	}

	private VerticalLayout buildAddresses() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setHeight("100%");

		emailAddresses = new TextArea(StringConstants.EMAIL_ADDRESSES);
		emailAddresses.setSizeFull();
		emailAddresses.setInputPrompt(StringConstants.EMAIL_ADDRESSES_INPUT_PROMPT);
		mainLayout.addComponent(emailAddresses);
		return mainLayout;
	}

	private VerticalLayout buildEmailLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);

		// 主题
		emailSubject = new TextField(StringConstants.SUBJECT);
		emailSubject.setInputPrompt(StringConstants.SUBJECT);
		emailSubject.setWidth("100%");
		mainLayout.addComponent(emailSubject);

		// 邮件内容
		emailContent = new RichTextArea(StringConstants.CONTENT);
		emailContent.addStyleName("crm-mt");
		emailContent.setWidth("100%");
		emailContent.setHeight("400px");
		mainLayout.addComponent(emailContent);

		return mainLayout;
	}

	private void sendEmail() {

		String subject = emailSubject.getValue();
		String content = emailContent.getValue();
		String addresses = emailAddresses.getValue();
		if (subject.isEmpty()) {
			NotificationUtil.error("Please input the subject!");
			return;
		}
		if (content.isEmpty()) {
			NotificationUtil.error("Please input the content!");
			return;
		}
		if (addresses.isEmpty()) {
			NotificationUtil.error("Please input the addresses!");
			return;
		}

		String[] addressesArray = addresses.split(";");
		if (addressesArray.length == 0) {
			NotificationUtil.error("Please input the right addresses!");
			return;
		}
		List<String> addressesList = Arrays.asList(addressesArray);

		try {
			Email email = new Email();
			email.setSubject(subject);
			email.setContent(content);

			emailService.sendEmail(email, addressesList);
			NotificationUtil.success("Lucky, Send success!");
		} catch (Exception e) {
			NotificationUtil.error("Unlucky, Send Failed!");
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
		clear();
	}

	@Override
	public String getPathName() {
		return StringConstants.MESSAGE_EMAIL;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.ENVELOPE_O;
	}

	@Override
	public String getViewName() {
		return EMAIL_VIEW;
	}

	@Override
	public String getParentViewName() {
		return MessageView.MESSAGE_VIEW;
	}

}
