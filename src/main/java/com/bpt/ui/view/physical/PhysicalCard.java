package com.bpt.ui.view.physical;

import static org.assertj.core.api.Assertions.catchThrowable;

import com.bpt.ui.menu.MainMenu;
import com.bpt.util.NotificationUtil;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

/**
 * Excel卡片
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class PhysicalCard extends CustomComponent {

	public PhysicalCard(PhysicalType excelType) {
		// setWidth("95%");
		// setHeight("150px");

		/*
		 * Panel panel = new Panel(); panel.setSizeFull();
		 * panel.addStyleName("default-card"); panel.addClickListener(e -> {
		 * UI.getCurrent().getNavigator().navigateTo(excelType.getViewName()); });
		 */

		// 卡片展示样式
		this.addStyleName("erp-customCardView-item erp-physicalView-item erp-physicalView-item-2");

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-physicalView-item-layout");
		mainLayout.setSizeFull();
		// panel.setContent(mainLayout);
		mainLayout.addLayoutClickListener(e -> {
			MainMenu mainMenu = (MainMenu) UI.getCurrent().getData();
			try {
				mainMenu.getCompanyTeamId();
				UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
			} catch (Exception e1) {
				NotificationUtil.show("Please select the team!");
			}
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

		// setCompositionRoot(panel);
		setCompositionRoot(mainLayout);
	}

}
