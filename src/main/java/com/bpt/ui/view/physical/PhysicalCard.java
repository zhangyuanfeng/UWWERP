package com.bpt.ui.view.physical;

import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

/**
 * Excel卡片
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
public class PhysicalCard extends CustomComponent {

	public PhysicalCard(PhysicalType excelType) {
		setWidth("95%");
		setHeight("150px");

		Panel panel = new Panel();
		panel.setSizeFull();
		panel.addStyleName("default-card");
		panel.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(excelType.getViewName());
		});

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		panel.setContent(mainLayout);

		// 模块
		Label modluleLabel = new Label(excelType.getModule());
		modluleLabel.addStyleName(ValoTheme.LABEL_HUGE);
		mainLayout.addComponent(modluleLabel);

		// 描述
		Label descriptionLabel = new Label(excelType.getDescription());
		modluleLabel.addStyleName(ValoTheme.LABEL_LARGE);
		mainLayout.addComponent(descriptionLabel);

		setCompositionRoot(panel);
	}

}
