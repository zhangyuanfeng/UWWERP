package com.bpt.ui.view.physical.Contract.process;

import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
public class TitleCard extends CustomComponent {

	public TitleCard(String title) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-process-title");

		Label titleLabel = new Label(title);
		mainLayout.addComponent(titleLabel);
		mainLayout.setComponentAlignment(titleLabel, Alignment.MIDDLE_CENTER);

		setCompositionRoot(mainLayout);
	}
}
