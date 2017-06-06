package com.bpt.ui.view.company;

import com.bpt.entity.Item;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.constant.StringConstants;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
public class CompanyTypeCard extends CustomComponent {

	public CompanyTypeCard(Item item) {

		//卡片展示样式
		this.addStyleName("erp-customCardView-item erp-companyView-item");
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-companyView-item-layout");
		mainLayout.setSizeFull();
		mainLayout.addLayoutClickListener(new LayoutClickListener() {
			@Override
			public void layoutClick(LayoutClickEvent event) {
				//UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});

		//icon
		Label modluleIcon = new Label();
		modluleIcon.addStyleName("erp-companyView-item-icon");
		if(item.getName().equals("Commercial Trader")){
			modluleIcon.addStyleName("companyView-ct");
		}
		else if(item.getName().equals("Broker")){
			modluleIcon.addStyleName("companyView-broker");
		}
		else if(item.getName().equals("Bank")){
			modluleIcon.addStyleName("companyView-bank");
		}
		else if(item.getName().equals("Shipment")){
			modluleIcon.addStyleName("companyView-shipment");
		}
		else if(item.getName().equals("Agency")){
			modluleIcon.addStyleName("companyView-agency");
		}
		else if(item.getName().equals("Export LC")){
			modluleIcon.addStyleName("companyView-broker");
		}else{
			modluleIcon.addStyleName("companyView-other");
		}
		mainLayout.addComponent(modluleIcon);
		mainLayout.setComponentAlignment(modluleIcon, Alignment.MIDDLE_CENTER);
		
		// 模块
		Label modluleLabel = new Label(item.getName());
		modluleLabel.addStyleName("erp-companyView-item-title");
		mainLayout.addComponent(modluleLabel);
		mainLayout.setComponentAlignment(modluleLabel, Alignment.MIDDLE_CENTER);
		
		
		// 描述
		Label descriptionLabel = new Label(item.getDescription());
		descriptionLabel.addStyleName("erp-companyView-item-desc");
		mainLayout.addComponent(descriptionLabel);
		
		//按钮
		Button moduleBtn = new Button(StringConstants.click_to_view);
		moduleBtn.addStyleName("erp-btn erp-dark erp-radius-circle-22");
		moduleBtn.addClickListener(new ClickListener(){
			@Override
			public void buttonClick(ClickEvent event) {
				UI.getCurrent().getNavigator().navigateTo(QueryCompanyViewImpl.COMPANY_VIEW);
				QueryCompanyViewImpl view = (QueryCompanyViewImpl) UI.getCurrent().getNavigator()
						.getCurrentView();
				view.initCompanyType(item.getId());;
			}
		});
		mainLayout.addComponent(moduleBtn);
		mainLayout.setComponentAlignment(moduleBtn, Alignment.BOTTOM_CENTER);
		
		setCompositionRoot(mainLayout);
	}

}
