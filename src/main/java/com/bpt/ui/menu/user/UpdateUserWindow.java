package com.bpt.ui.menu.user;

import java.io.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;

import com.bpt.entity.User;
import com.bpt.ui.MainUI;
import com.bpt.ui.event.UpdateUserEvent;
import com.bpt.util.FileReceiver;
import com.vaadin.server.FileResource;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.Page;
import com.vaadin.server.ThemeResource;
import com.vaadin.shared.Position;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.FormLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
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

	// 姓
	private TextField firstNameField;
	// 名
	private TextField lastNameField;

	// 邮箱
	private TextField emailField;
	// 电话
	private TextField mobileField;

	// 提交
	private Button submit;

	public UpdateUserWindow(@Autowired ApplicationContext context) {
		initUI();
		initEvent();
		presenter = context.getBean(UpdateUserPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {

		submit.addClickListener(e -> {
			// 保存修改后的个人信息
			User user = presenter.getUser();
			// 姓
			user.setFirstname(firstNameField.getValue());
			// 名
			user.setLastname(lastNameField.getValue());
			// 手机
			user.setMobile(mobileField.getValue());
			// 邮箱
			user.setEmail(emailField.getValue());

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
		setResizable(false);
		setClosable(false);
		setHeight(90.0f, Unit.PERCENTAGE);
		setHeight("500px");
		VerticalLayout content = new VerticalLayout();
		content.setSizeFull();
		content.setMargin(new MarginInfo(true, true, true, true));
		content.setSpacing(true);
		content.setWidth("700px");
		center();
		setContent(content);

		TabSheet detailsWrapper = new TabSheet();
		detailsWrapper.setSizeFull();
		detailsWrapper.addStyleName(ValoTheme.TABSHEET_PADDED_TABBAR);
		detailsWrapper.addStyleName(ValoTheme.TABSHEET_ICONS_ON_TOP);
		detailsWrapper.addStyleName(ValoTheme.TABSHEET_CENTERED_TABS);
		content.addComponent(detailsWrapper);
		content.setExpandRatio(detailsWrapper, 1f);
		detailsWrapper.addComponent(buildProfileTab());
		content.addComponent(buildFooter());
	}

	private Component buildProfileTab() {
		// Window的名称
		HorizontalLayout root = new HorizontalLayout();
		root.setCaption("编辑个人信息");
		root.setIcon(FontAwesome.USER);
		root.setWidth(100.0f, Unit.PERCENTAGE);
		root.setSpacing(true);
		root.setMargin(true);
		root.addStyleName("profile-form");

		// 个人基本信息
		FormLayout details = new FormLayout();
		details.addStyleName(ValoTheme.FORMLAYOUT_LIGHT);
		root.addComponent(details);
		root.setExpandRatio(details, 1);

		firstNameField = new TextField("姓");
		details.addComponent(firstNameField);
		lastNameField = new TextField("名");
		details.addComponent(lastNameField);

		Label section = new Label("");
		section.addStyleName(ValoTheme.LABEL_H4);
		section.addStyleName(ValoTheme.LABEL_COLORED);
		details.addComponent(section);

		section = new Label("联系方式");
		section.addStyleName(ValoTheme.LABEL_H4);
		section.addStyleName(ValoTheme.LABEL_COLORED);
		details.addComponent(section);

		emailField = new TextField("Email");
		emailField.setWidth("100%");
		emailField.setRequired(true);
		details.addComponent(emailField);

		mobileField = new TextField("电话");
		mobileField.setWidth("100%");
		details.addComponent(mobileField);

		section = new Label("附加信息 ");
		section.addStyleName(ValoTheme.LABEL_H4);
		section.addStyleName(ValoTheme.LABEL_COLORED);
		details.addComponent(section);


		return root;
	}

	// 确定按钮
	private Component buildFooter() {
		HorizontalLayout footer = new HorizontalLayout();
		footer.addStyleName(ValoTheme.WINDOW_BOTTOM_TOOLBAR);
		footer.setWidth(100.0f, Unit.PERCENTAGE);
		submit = new Button("确定");
		submit.addStyleName(ValoTheme.BUTTON_PRIMARY);
		submit.focus();
		footer.addComponent(submit);
		footer.setComponentAlignment(submit, Alignment.TOP_RIGHT);
		return footer;
	}

	// 初始化显示个人信息
	public void setUser(User user) {
		// 姓
		if (user.getFirstname() != null)
			firstNameField.setValue(user.getFirstname());
		// 名
		if (user.getLastname() != null)
			lastNameField.setValue(user.getLastname());
		// 邮箱
		if (user.getEmail() != null)
			emailField.setValue(user.getEmail());
		// 电话
		if (user.getMobile() != null)
			mobileField.setValue(user.getMobile());

	}

}
