package com.bpt.ui.view.physical.Contract.process;

import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class NodeCard extends CustomComponent {

	public NodeCard(boolean isShow, String... strings) {
		VerticalLayout mainLayout = new VerticalLayout();
		//mainLayout.setSpacing(true);
		setWidth("250px");
		for (String string : strings) {
			Label label = new Label();
			label.setValue(string);
			mainLayout.addComponent(label);
			mainLayout.setComponentAlignment(label, Alignment.MIDDLE_CENTER);
		}
		if (isShow) {
			addStyleName("erp-process-card");
		}
		setCompositionRoot(mainLayout);
	}
}
