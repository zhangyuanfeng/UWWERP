package com.bpt.ui.view.company;

import com.bpt.entity.Item;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.vaadin.event.LayoutEvents.LayoutClickEvent;
import com.vaadin.event.LayoutEvents.LayoutClickListener;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class CompanyTypeCard extends CustomComponent {

	public CompanyTypeCard(Item item) {

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addLayoutClickListener(new LayoutClickListener() {
			
			@Override
			public void layoutClick(LayoutClickEvent event) {
				//UI.getCurrent().getNavigator().navigateTo(manageType.getViewName());
			}
		});

		// 模块
		Label modluleLabel = new Label(item.getName());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		//添加样式类
		modluleLabel.addStyleName("crm-card-header");
		mainLayout.addComponent(modluleLabel);

		//内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("crm-card-body");
		mainLayout.addComponent(content);
		
		// 描述
		Label descriptionLabel = new Label(item.getDescription());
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
				UI.getCurrent().getNavigator().navigateTo(QueryCompanyViewImpl.COMPANY_VIEW);
				QueryCompanyViewImpl view = (QueryCompanyViewImpl) UI.getCurrent().getNavigator()
						.getCurrentView();
				view.initCompanyType(item.getId());;
			}
		});
		content.addComponent(moduleBtn);
		
		setCompositionRoot(mainLayout);
	}

}
