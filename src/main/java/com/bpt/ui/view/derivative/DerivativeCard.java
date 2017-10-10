package com.bpt.ui.view.derivative;

import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;

@SuppressWarnings("serial")
public class DerivativeCard extends CustomComponent {

	public DerivativeCard(DerivativeType excelType) {
		//卡片展示样式
		this.addStyleName("erp-customCardView-item erp-companyView-item");
				
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-companyView-item-layout");
		mainLayout.setSizeFull();

		mainLayout.addLayoutClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
		});

		//icon
		Label modluleIcon = new Label();
		modluleIcon.addStyleName("erp-companyView-item-icon");
		modluleIcon.addStyleName("companyView-other");
		mainLayout.addComponent(modluleIcon);
		mainLayout.setComponentAlignment(modluleIcon, Alignment.MIDDLE_CENTER);
				
		// 模块
		Label modluleLabel = new Label(excelType.getModule());
		modluleLabel.addStyleName("erp-companyView-item-title");
		mainLayout.addComponent(modluleLabel);
		mainLayout.setComponentAlignment(modluleLabel, Alignment.MIDDLE_CENTER);

		// 内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("erp-card-body");
		mainLayout.addComponent(content);

		// 描述
		Label descriptionLabel = new Label(excelType.getDescription());
		descriptionLabel.addStyleName("erp-companyView-item-desc");
		content.addComponent(descriptionLabel);
		
		//按钮
		Button moduleBtn = new Button(StringConstants.click_to_view);
		moduleBtn.addStyleName("erp-btn erp-dark erp-radius-circle-22");
		moduleBtn.addClickListener(new ClickListener(){
			@Override
			public void buttonClick(ClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
			}
		});
		
		mainLayout.addComponent(moduleBtn);
		mainLayout.setComponentAlignment(moduleBtn, Alignment.BOTTOM_CENTER);

		setCompositionRoot(mainLayout);
	}
}
