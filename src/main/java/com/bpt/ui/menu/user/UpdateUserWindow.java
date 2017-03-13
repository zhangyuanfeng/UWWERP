package com.bpt.ui.menu.user;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.UUID;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.configure.FtpHelper;
import com.bpt.entity.User;
import com.bpt.ui.MainUI;
import com.bpt.ui.component.CustomTextField;
import com.bpt.ui.event.UpdateUserEvent;
import com.bpt.util.FileUtil;
import com.bpt.util.ImageReceiver;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.server.Page;
import com.vaadin.server.StreamResource;
import com.vaadin.server.ThemeResource;
import com.vaadin.shared.Position;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.themes.ValoTheme;

/**
 * @author 周昌旭 编辑个人资料
 * 
 */
@SuppressWarnings("serial")
@org.springframework.stereotype.Component
@Scope("prototype")
public class UpdateUserWindow extends Window {

	public final static String EDITDATAWINDOW = "EditDataWindow";

	private UpdateUserPresenter presenter;
	private Image userImage;
	private ImageReceiver imageReceiver;
	// 上传
	private Upload upload;
	// 密码
	private CustomTextField passwordField;
	// 邮箱
	private CustomTextField emailField;
	// 电话
	private CustomTextField mobileField;
	// 上传结果
	private boolean loadFalg = true;
	// 提交
	private Button submit;
	@Autowired
	private ApplicationContext context;
	private String directory = "/ERP/user";

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		presenter = context.getBean(UpdateUserPresenter.class, this);
	}

	private void initEvent() {

		mobileField.getField().addValueChangeListener(e -> {
			try {
				mobileField.getField().validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				mobileField.getField().setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		upload.addFailedListener(e -> {
			this.loadFalg = false;
			Notification notification = new Notification("上传图片失败！");
			notification.setDelayMsec(1000);
			notification.setStyleName("bar success small");
			notification.setPosition(Position.BOTTOM_CENTER);
			notification.show(Page.getCurrent());
		});

		upload.addSucceededListener(e -> {
			StreamResource.StreamSource source = new StreamResource.StreamSource() {
				@Override
				public InputStream getStream() {
					return new ByteArrayInputStream(imageReceiver.getOutputStream().toByteArray());
				}
			};
			userImage.setSource(new StreamResource(source, imageReceiver.getFilename()));
		});

		submit.addClickListener(e -> {
			// 保存修改后的个人信息
			User user = presenter.getUser();
			// 图片
			if (loadFalg) {
				if (imageReceiver.getFilename() != null) {

					FtpHelper ftpHelper = context.getBean(FtpHelper.class, directory);
					// 保存新图
					String filename = UUID.randomUUID().toString() + "."
							+ FileUtil.getExtensionName(imageReceiver.getFilename());
					ftpHelper.storeFile(filename,
							new ByteArrayInputStream(imageReceiver.getOutputStream().toByteArray()));

					// 删除原有图片
					ftpHelper.deleteFile(user.getPicture());
					user.setPicture(filename);
				}
			}
			// 密码
			user.setPassword(passwordField.getField().getValue());
			// 手机
			user.setMobile(mobileField.getField().getValue());
			// 邮箱
			user.setEmail(emailField.getField().getValue());

			presenter.submit();
			close();

			Notification success = new Notification("更新成功！");
			success.setDelayMsec(1000);
			success.setStyleName("bar success small");
			success.setPosition(Position.BOTTOM_CENTER);
			success.show(Page.getCurrent());

			MainUI.getEventBus().post(new UpdateUserEvent());
		});

	}

	private void initUI() {
		addStyleName("profile-window");
		setModal(true);
		center();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 添加标题
		VerticalLayout titleLayout = buildTitleLayout();
		mainLayout.addComponent(titleLayout);

		// 添加修改组件
		VerticalLayout contentLayout = buildContentLayout();
		mainLayout.addComponent(contentLayout);

		VerticalLayout btnLayout = buildBtnLayout();
		mainLayout.addComponent(btnLayout);
	}

	// 按钮
	private VerticalLayout buildBtnLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		// submit.addStyleName(ValoTheme.BUTTON_PRIMARY);
		submit.focus();
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		return mainLayout;
	}

	// 修改内容
	private VerticalLayout buildContentLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		userImage = new Image();
		userImage.setWidth("100px");
		userImage.setHeight("100px");
		mainLayout.addComponent(userImage);
		mainLayout.setComponentAlignment(userImage, Alignment.MIDDLE_CENTER);

		imageReceiver = new ImageReceiver();
		upload = new Upload("Uploda Picture", imageReceiver);
		upload.setCaption("Start Upload");
		mainLayout.addComponent(upload);

		passwordField = new CustomTextField("Password");
		mainLayout.addComponent(passwordField);

		emailField = new CustomTextField("Email");
		mainLayout.addComponent(emailField);

		mobileField = new CustomTextField("Mobile");
		mobileField.getField().addValidator(
				new RegexpValidator("(^1\\d{10}$)|(^[1-9]\\d{7}$)", "The Mobile number is not in the correct format."));
		mainLayout.addComponent(mobileField);

		return mainLayout;
	}

	// 标题
	private VerticalLayout buildTitleLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		Label title = new Label("个人信息");
		title.setWidthUndefined();
		mainLayout.addComponent(title);
		mainLayout.setComponentAlignment(title, Alignment.MIDDLE_CENTER);

		return mainLayout;
	}

	// 初始化显示个人信息
	public void setUser(User user) {
		// 图片
		if (user.getPicture() != null) {
			StreamResource.StreamSource source = new StreamResource.StreamSource() {
				@Override
				public InputStream getStream() {
					FtpHelper ftpHelper = context.getBean(FtpHelper.class, directory);
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					ftpHelper.retrieveFile(user.getPicture(), outputStream);
					return new ByteArrayInputStream(outputStream.toByteArray());
				}
			};
			userImage.setSource(new StreamResource(source, user.getPicture()));
		} else {
			userImage.setSource(new ThemeResource("img/profile-pic-300px.jpg"));
		}
		// 密码
		if (user.getPassword() != null)
			passwordField.getField().setValue(user.getPassword());
		// 邮箱
		if (user.getEmail() != null)
			emailField.getField().setValue(user.getEmail());
		// 电话
		if (user.getMobile() != null)
			mobileField.getField().setValue(user.getMobile());
	}

}
