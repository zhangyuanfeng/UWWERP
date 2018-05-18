package com.bpt.ui.view.user.user.query;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import javax.print.DocFlavor.STRING;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.service.FtpService;
import com.bpt.ui.view.user.user.edit.info.UserInfoView;
import com.constant.StringConstants;
import com.vaadin.server.StreamResource;
import com.vaadin.server.ThemeResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Image;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class UserCard extends CustomComponent {

	private Integer userId;
	private Label userName;
	private Image modluleIcon;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;

	public UserCard(User user) {
		this.userId = user.getId();

		// 卡片展示样式
		this.addStyleName("erp-customCardView-item erp-userView-item");

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-userView-item-layout");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 头像
		modluleIcon = new Image(null, new ThemeResource("img/profile-pie-300px.jpg"));
		modluleIcon.setWidth("80px");
		modluleIcon.setHeight("80px");
		modluleIcon.addStyleName("erp-userView-item-icon");
		mainLayout.addComponent(modluleIcon);
		mainLayout.setComponentAlignment(modluleIcon, Alignment.MIDDLE_CENTER);
		// 初始用户信息
		setUserImage(user);

		// 姓名
		userName = new Label(user.getFirstname() + " " + user.getLastname());
		userName.addStyleName("erp-userView-item-title");
		mainLayout.addComponents(userName);

		StringBuffer description = new StringBuffer();
		description.append(user.getFirstname() == null ? "" : user.getFirstname());

		if (user.getLastname() != null) {
			description.append(description.toString().equals("") ? "" : " ").append(user.getLastname());
		}

		// 按钮
		Button moduleBtn = new Button(StringConstants.Click_to_view);
		moduleBtn.addStyleName("erp-btn erp-dark erp-radius-circle-22");
		moduleBtn.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(UserInfoView.USER_INFO_VIEW);
			UserInfoView view = (UserInfoView) UI.getCurrent().getNavigator().getCurrentView();
			view.getPresenter().findOne(userId);
			;
		});
		mainLayout.addComponents(moduleBtn);
		mainLayout.setComponentAlignment(moduleBtn, Alignment.BOTTOM_CENTER);

	}

	public void setUserImage(User user) {
		// 图片
		if (user.getPicture() != null) {
			StreamResource.StreamSource source = new StreamResource.StreamSource() {
				@Override
				public InputStream getStream() {
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					try {
						ftpService.retrieveFile("user", user.getPicture(), outputStream);

						return new ByteArrayInputStream(outputStream.toByteArray());
					} catch (Exception e) {						
						return null;
					}
				}
			};
			modluleIcon.setSource(new StreamResource(source, user.getPicture()));
		} else {
			modluleIcon.setSource(new ThemeResource("img/profile-pic-300px.jpg"));
		}
	}

}
