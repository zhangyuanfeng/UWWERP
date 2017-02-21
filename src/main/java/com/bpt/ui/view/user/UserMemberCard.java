package com.bpt.ui.view.user;

import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class UserMemberCard extends CustomComponent {

	public UserMemberCard(UserMemberType manageType) {

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("100px");
		addStyleName("vertical-layout-border-huge");

		mainLayout.addLayoutClickListener(new LayoutClickListener() {

			@Override
			public void layoutClick(LayoutClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});

		// 模块
		Label modluleLabel = new Label(manageType.getModule());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		// 添加样式类
		modluleLabel.addStyleName("crm-card-header");
		mainLayout.addComponent(modluleLabel);

		// 内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("crm-card-body");
		mainLayout.addComponent(content);

		// 描述
		Label descriptionLabel = new Label(manageType.getDescription());
		descriptionLabel.addStyleName(ValoTheme.LABEL_LARGE);
		// 添加样式类
		descriptionLabel.addStyleName("crm-card-content");
		content.addComponent(descriptionLabel);

		setCompositionRoot(mainLayout);
	}

}
