package com.bpt.ui.page.login;

import java.io.File;

import org.springframework.context.annotation.Scope;

import com.bpt.ui.MainUI;
import com.bpt.ui.event.LoginEvent;
import com.vaadin.event.ShortcutAction.KeyCode;
import com.vaadin.server.FileResource;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.PasswordField;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.themes.ValoTheme;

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
		
		//添加用户名
		loginForm.addComponent(buildName());
		//添加密码
		loginForm.addComponent(buildPassword());
		//添加登录按钮
		loginForm.addComponent(buildSign());
		
		
		VerticalLayout forgetLayout = new VerticalLayout();
		forgetLayout.addStyleName("erp-login-forget");
		loginPanel.addComponent(forgetLayout);
		loginPanel.setComponentAlignment(forgetLayout, Alignment.TOP_CENTER);
		
		Button forget = new Button("Forgot your Password?");
		forgetLayout.addComponent(forget);
		
		//forget.addStyleName(ValoTheme.BUTTON_LINK);
		
		//GridLayout grid = new GridLayout(1, 5);
		//grid.setWidth("250px");
		//grid.setSpacing(true);

		//picture = new Image(null, new ThemeResource("img/profile-pic-300px.jpg"));
		//picture.addStyleName("circle-image-large");

		//loginPanel.setSizeUndefined();
		//loginPanel.setSpacing(true);
		//HorizontalLayout chxlay = new HorizontalLayout();
		//chxlay.setWidth("100%");
		//keep = new CheckBox("记住我");
		//keep.setValue(true);
		//Button forget = new Button("忘记密码");
		//forget.addStyleName(ValoTheme.BUTTON_LINK);

		//chxlay.addComponents(keep, forget);
		//chxlay.setComponentAlignment(keep, Alignment.MIDDLE_LEFT);
	//	chxlay.setComponentAlignment(forget, Alignment.MIDDLE_RIGHT);
		//grid.addComponent(picture, 0, 0);
	//	grid.setComponentAlignment(picture, Alignment.MIDDLE_CENTER);
	//	grid.addComponent(buildName(), 0, 1);
		//grid.addComponent(buildPassword(), 0, 2);

		//grid.addComponent(chxlay, 0, 4);

		//grid.addComponent(buildSign(), 0, 3);
		//loginPanel.addComponent(grid);
		return loginPanel;
	}

	private Component buildSign() {
		
		HorizontalLayout signlay = new HorizontalLayout();
		signlay.addStyleName("erp-login-sign");
		signlay.setWidth("100%");
		
		//记住我
		keep = new CheckBox("Remember Me");
		keep.addStyleName("erp-checkbox");
		keep.setValue(false);
		signlay.addComponents(keep);
		signlay.setComponentAlignment(keep, Alignment.MIDDLE_LEFT);
		
		//登录按钮
		final Button signin = new Button("Sign in");
		signin.setWidth("");
		//signin.addStyleName(ValoTheme.BUTTON_PRIMARY);
		signin.addStyleName("erp-btn erp-primary");
		signin.setClickShortcut(KeyCode.ENTER);
		signin.focus();
		signlay.addComponent(signin);
		signlay.setComponentAlignment(signin, Alignment.MIDDLE_RIGHT);
		signin.addClickListener(new ClickListener() {
			@Override
			public void buttonClick(final ClickEvent event) {
				String keepValue = "N";
				if(keep.getValue())
					keepValue = "Y";
				MainUI.getEventBus().post(new LoginEvent(email.getValue(), password.getValue(), keepValue));
			}
		});
		
		return signlay;
	}

	public Component buildName() {
		VerticalLayout fieldsName = new VerticalLayout();
		fieldsName.addStyleName("erp-login-username");
		fieldsName.setWidth("100%");
		//fieldsName.addStyleName("fields");
		email = new TextField();
		email.setInputPrompt("Email");
		//email.setWidth("100%");
		//email.setIcon(FontAwesome.ENVELOPE);
		//email.addStyleName(ValoTheme.TEXTFIELD_INLINE_ICON);
		email.setIcon(FontAwesome.USER);
		email.addStyleName("erp-form-control");
		fieldsName.addComponent(email);
		return fieldsName;

	}

	public Component buildPassword() {
		VerticalLayout fieldsPassword = new VerticalLayout();
		fieldsPassword.addStyleName("erp-login-password");
		fieldsPassword.setWidth("100%");
		//fieldsPassword.addStyleName("fields");
		password = new PasswordField();
		password.setInputPrompt("Password");
		//password.setWidth("100%");
		//password.setIcon(FontAwesome.LOCK);
		//password.addStyleName(ValoTheme.TEXTFIELD_INLINE_ICON);
		password.setIcon(FontAwesome.UNLOCK_ALT);
		password.addStyleName("erp-form-control");
		fieldsPassword.addComponent(password);
		return fieldsPassword;
	}
	

	public void init(LoginEvent event) {
		if (event.getEmail() != null)
			email.setValue(event.getEmail());
		if (event.getPassword() != null)
			password.setValue(event.getPassword());
		//if (event.getPictureURL() != null)
			//picture.setSource(new FileResource(new File("./picture", event.getPictureURL())));
		if (event.getKeep() != null && event.getKeep().equals("1"))
			keep.setValue(true);

	}
}
