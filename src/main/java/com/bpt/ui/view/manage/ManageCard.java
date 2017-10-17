package com.bpt.ui.view.manage;

import com.constant.StringConstants;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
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

		//卡片展示样式
		this.addStyleName("erp-customCardView-item erp-companyView-item");
					

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-companyView-item-layout");
		mainLayout.setSizeFull();
		mainLayout.addLayoutClickListener(new LayoutClickListener() {
			@Override
			public void layoutClick(LayoutClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});
		
		//图标
		Label modluleIcon = new Label();
		modluleIcon.addStyleName("erp-companyView-item-icon");
		if(manageType.getModule().equals("User")){
			modluleIcon.addStyleName("companyView-user");
		}
		else if(manageType.getModule().equals("Team")){
			modluleIcon.addStyleName("companyView-group");
		}
		else if(manageType.getModule().equals("Department")){
			modluleIcon.addStyleName("companyView-group");
		}
		else if(manageType.getModule().equals("Company")){
			modluleIcon.addStyleName("companyView-building");
		}
		else{
			modluleIcon.addStyleName("companyView-other");
		}
		mainLayout.addComponent(modluleIcon);
		mainLayout.setComponentAlignment(modluleIcon, Alignment.MIDDLE_CENTER);

		// 模块
		Label modluleLabel = new Label(manageType.getModule());
		modluleLabel.addStyleName("erp-companyView-item-title");
		mainLayout.addComponent(modluleLabel);
		mainLayout.setComponentAlignment(modluleLabel, Alignment.MIDDLE_CENTER);

		// 描述
		Label descriptionLabel = new Label(manageType.getDescription());
		descriptionLabel.addStyleName("erp-companyView-item-desc");
		mainLayout.addComponent(descriptionLabel);

		//按钮
		Button moduleBtn = new Button(StringConstants.click_to_view);
		moduleBtn.addStyleName("erp-btn erp-dark erp-radius-circle-22");
		moduleBtn.addClickListener(new ClickListener(){
			@Override
			public void buttonClick(ClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});
		mainLayout.addComponent(moduleBtn);
		mainLayout.setComponentAlignment(moduleBtn, Alignment.BOTTOM_CENTER);

		setCompositionRoot(mainLayout);
	}

}
