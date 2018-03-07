package com.bpt.ui.view.tmpreport;

import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class TmpReportCard extends CustomComponent {

	public TmpReportCard(TmpReportType excelType) {

		// 卡片展示样式
		this.addStyleName("erp-customCardView-item erp-physicalView-item");

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-physicalView-item-layout");
		mainLayout.setSizeFull();
		mainLayout.addLayoutClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
		});

		// 模块
		Label modluleLabel = new Label(excelType.getModule());
		modluleLabel.addStyleName("erp-physicalView-item-title");
		modluleLabel.setDescription("Click to show");
		mainLayout.addComponent(modluleLabel);
		mainLayout.setComponentAlignment(modluleLabel, Alignment.MIDDLE_CENTER);

		// 描述
		Label descriptionLabel = new Label(excelType.getDescription());
		descriptionLabel.addStyleName("erp-physicalView-item-desc");
		descriptionLabel.setDescription("Click to show");
		mainLayout.addComponent(descriptionLabel);
		mainLayout.setComponentAlignment(descriptionLabel, Alignment.MIDDLE_CENTER);

		setCompositionRoot(mainLayout);
	}

}
