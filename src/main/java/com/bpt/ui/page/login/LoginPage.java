package com.bpt.ui.page.login;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.ui.MainUI;
import com.bpt.ui.event.LoginEvent;
import com.bpt.util.RSAUtils;
import com.vaadin.data.Property;
import com.vaadin.data.util.ObjectProperty;
import com.vaadin.event.ShortcutAction.KeyCode;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.PasswordField;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

/**
 * 登录界面
 * 
 * @author 宋永
 *
 */
@org.springframework.stereotype.Component
@Scope("prototype")
@SuppressWarnings("serial")
public class LoginPage extends CustomComponent {

	private TextField email;

	private PasswordField password;

	private CheckBox keep;
	private Image picture;
	@Autowired
	private ApplicationContext context;

	public LoginPage() {
		initUI();
	}

	private void initUI() {
		VerticalLayout loginLayout = new VerticalLayout();
		loginLayout.addStyleName("erp-login-bg");
		Component loginPanel = buildLoginPanel();
		loginLayout.addComponent(loginPanel);
		loginLayout.setComponentAlignment(loginPanel, Alignment.TOP_CENTER);
		loginLayout.setSizeFull();
		setSizeFull();
		setCompositionRoot(loginLayout);
	}

	private Component buildLoginPanel() {

		final VerticalLayout loginPanel = new VerticalLayout();
		loginPanel.addStyleName("erp-login-warp");

		VerticalLayout logo = new VerticalLayout();
		logo.addStyleName("erp-login-logo");
		loginPanel.addComponent(logo);
		loginPanel.setComponentAlignment(logo, Alignment.TOP_CENTER);

		VerticalLayout loginForm = new VerticalLayout();
		loginForm.setWidth("");
		loginForm.addStyleName("erp-login-form");
		loginForm.setSizeFull();
		loginPanel.addComponent(loginForm);
		loginPanel.setExpandRatio(loginForm, 1f);

		// 添加图片
		// loginForm.addComponent(buildPicture());
		// 添加用户名
		loginForm.addComponent(buildName());
		// 添加密码
		loginForm.addComponent(buildPassword());
		// 添加登录按钮
		loginForm.addComponent(buildSign());

		VerticalLayout forgetLayout = new VerticalLayout();
		forgetLayout.addStyleName("erp-login-forget");
		loginPanel.addComponent(forgetLayout);
		loginPanel.setComponentAlignment(forgetLayout, Alignment.TOP_CENTER);

		Button forget = new Button("Forgot your Password?");
		forgetLayout.addComponent(forget);

		return loginPanel;
	}

	private Component buildPicture() {
		VerticalLayout mainLayout = new VerticalLayout();
		picture = new Image();
		picture.setWidth("100px");
		picture.setHeight("100px");
		mainLayout.addComponent(picture);
		mainLayout.setComponentAlignment(picture, Alignment.MIDDLE_CENTER);
		return mainLayout;
	}

	private Component buildSign() {

		HorizontalLayout signlay = new HorizontalLayout();
		signlay.addStyleName("erp-login-sign");
		signlay.setWidth("100%");

		// 记住我
		keep = new CheckBox("Remember Me");
		keep.addStyleName("erp-checkbox");
		keep.setValue(false);
		signlay.addComponents(keep);
		signlay.setComponentAlignment(keep, Alignment.MIDDLE_LEFT);

		// 登录按钮
		final Button signin = new Button("Sign in");
		signin.setWidth("");
		// signin.addStyleName(ValoTheme.BUTTON_PRIMARY);
		signin.addStyleName("erp-btn erp-primary");
		signin.setClickShortcut(KeyCode.ENTER);
		signin.focus();
		signlay.addComponent(signin);
		signlay.setComponentAlignment(signin, Alignment.MIDDLE_RIGHT);
		signin.addClickListener(new ClickListener() {
			@Override
			public void buttonClick(final ClickEvent event) {
				String keepValue = "N";
				if (keep.getValue())
					keepValue = "Y";
				
				//加密数据
				
				String crytedAccount = RSAUtils.encrypt(email.getValue()+"&"+new Date().getTime());
				String crytedPassword = RSAUtils.encrypt(password.getValue()+"&"+new Date().getTime());

				MainUI.getEventBus().post(new LoginEvent(crytedAccount,crytedPassword,keepValue));
			}
		});

		return signlay;
	}

	public Component buildName() {
		VerticalLayout fieldsName = new VerticalLayout();
		fieldsName.addStyleName("erp-login-username");
		fieldsName.setWidth("100%");
		// fieldsName.addStyleName("fields");
		
		email = new TextField();
		email.setInputPrompt("Email");
		
		// email.setWidth("100%");
		// email.setIcon(FontAwesome.ENVELOPE);
		// email.addStyleName(ValoTheme.TEXTFIELD_INLINE_ICON);
		email.setIcon(FontAwesome.USER);
		email.addStyleName("erp-form-control");
		fieldsName.addComponent(email);
		return fieldsName;

	}

	public Component buildPassword() {
		VerticalLayout fieldsPassword = new VerticalLayout();
		fieldsPassword.addStyleName("erp-login-password");
		fieldsPassword.setWidth("100%");
		// fieldsPassword.addStyleName("fields");
		password = new PasswordField();
		password.setInputPrompt("Password");
		// password.setWidth("100%");
		// password.setIcon(FontAwesome.LOCK);
		// password.addStyleName(ValoTheme.TEXTFIELD_INLINE_ICON);
		password.setIcon(FontAwesome.UNLOCK_ALT);
		password.addStyleName("erp-form-control");
		fieldsPassword.addComponent(password);
		return fieldsPassword;
	}

	public void init(LoginEvent event) {
		
		if (event.getDecodeAccount() != null){
			email.setValue(event.getDecodeAccount());
		}
			
		if (event.getDecodePassword() != null){
				password.setValue(event.getDecodePassword());
		}
		/*
		 * if (event.getPictureURL() != null) { ByteArrayOutputStream
		 * outputStream = new ByteArrayOutputStream();
		 * StreamResource.StreamSource source = new
		 * StreamResource.StreamSource() {
		 * 
		 * @Override public InputStream getStream() { String directory =
		 * "/ERP/user"; FtpHelper ftpHelper = context.getBean(FtpHelper.class,
		 * directory); ftpHelper.retrieveFile(event.getPictureURL(),
		 * outputStream); return new
		 * ByteArrayInputStream(outputStream.toByteArray()); } };
		 * picture.setSource(new StreamResource(source, event.getPictureURL()));
		 * } else { picture.setSource(new
		 * ThemeResource("img/profile-pic-300px.jpg")); }
		 */
		if (event.getKeep() != null && event.getKeep().equals("Y"))
			keep.setValue(true);

	}
}
