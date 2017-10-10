package com.bpt.ui.view.excel;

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
public class ExcelCard extends CustomComponent {

	public ExcelCard(ExcelType excelType) {
		
		//卡片展示样式
		this.addStyleName("erp-customCardView-item erp-excelView-item");
				
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-excelView-item-layout");
		mainLayout.setSizeFull();


		//icon
		Label modluleIcon = new Label();
		modluleIcon.addStyleName("erp-excelView-item-icon");
		if(excelType.getModule().equals("市场数据")){
			modluleIcon.addStyleName("excelView-chart");
		}else if(excelType.getModule().equals("每日期货交易")){
			modluleIcon.addStyleName("excelView-date");
		}else if(excelType.getModule().equals("市场数据查询")){
			modluleIcon.addStyleName("excelView-data");
		}else if(excelType.getModule().equals("市场数据审批")){
			modluleIcon.addStyleName("excelView-data");
		}
		
		mainLayout.addComponent(modluleIcon);
		mainLayout.setComponentAlignment(modluleIcon, Alignment.MIDDLE_CENTER);
				
		// 模块
		Label modluleLabel = new Label(excelType.getModule());
		modluleLabel.addStyleName("erp-excelView-item-title");
		mainLayout.addComponent(modluleLabel);
		mainLayout.setComponentAlignment(modluleLabel, Alignment.MIDDLE_CENTER);
		
		// 描述
		Label descriptionLabel = new Label(excelType.getDescription());
		descriptionLabel.addStyleName("erp-excelView-item-desc");
		mainLayout.addComponent(descriptionLabel);
		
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
