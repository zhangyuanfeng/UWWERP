package com.bpt.ui.view.excel;

import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
public class ExcelCard extends CustomComponent {

	public ExcelCard(ExcelType excelType) {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("150px");
		mainLayout.addStyleName("erp-card erp-card-block");
		
		mainLayout.addLayoutClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
		});

		// 模块
		Label modluleLabel = new Label(excelType.getModule());
		modluleLabel.addStyleName("erp-fs-22");
		modluleLabel.addStyleName("erp-card-header");
		mainLayout.addComponent(modluleLabel);
		
		//内容布局
		VerticalLayout content = new VerticalLayout();
		content.addStyleName("erp-card-body");
		mainLayout.addComponent(content);

		// 描述
		Label descriptionLabel = new Label(excelType.getDescription());
		descriptionLabel.addStyleName("erp-fs-14");
		descriptionLabel.addStyleName("erp-card-content");
		content.addComponent(descriptionLabel);

		setCompositionRoot(mainLayout);
	}
}
