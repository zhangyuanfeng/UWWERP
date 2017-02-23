package com.bpt.ui.view.user;

import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class UserMemberCard extends CustomComponent {

	public UserMemberCard(UserMemberType manageType) {
		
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
		if(manageType.getModule().equals("区域") || manageType.getModule().equals("港口")){
			modluleIcon.addStyleName("companyView-map");
		}
		else if(manageType.getModule().equals("船舶")){
			modluleIcon.addStyleName("companyView-shipment");
		}
		else if(manageType.getModule().equals("价格") || manageType.getModule().equals("价格模板")){
			modluleIcon.addStyleName("companyView-dollar");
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
		Button moduleBtn = new Button("点击查看");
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
