package com.bpt.ui.view.manage;

import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.themes.ValoTheme;

/**
 * 管理卡片
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class ManageCard extends CustomComponent {

	public ManageCard(ManageType manageType) {

		/*Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("default-card");
		panel.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
		});*/
	

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		//mainLayout.setHeight("150px");
		//addStyleName("vertical-layout-border-huge");
		mainLayout.addLayoutClickListener(new LayoutClickListener() {
			
			@Override
			public void layoutClick(LayoutClickEvent event) {
				//UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});

		// 模块
		Label modluleLabel = new Label(manageType.getModule());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		//添加样式类
		modluleLabel.addStyleName("crm-card-header");
		mainLayout.addComponent(modluleLabel);

		//内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("crm-card-body");
		mainLayout.addComponent(content);
		
		// 描述
		Label descriptionLabel = new Label(manageType.getDescription());
		descriptionLabel.addStyleName(ValoTheme.LABEL_LARGE);
		//添加样式类
		descriptionLabel.addStyleName("crm-card-content");
		content.addComponent(descriptionLabel);
		
		//按钮
		Button moduleBtn = new Button("点击查看");
		moduleBtn.addStyleName("crm-btn crm-primary");
		moduleBtn.addClickListener(new ClickListener(){
			@Override
			public void buttonClick(ClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});
		content.addComponent(moduleBtn);
		
		setCompositionRoot(mainLayout);
	}

}
