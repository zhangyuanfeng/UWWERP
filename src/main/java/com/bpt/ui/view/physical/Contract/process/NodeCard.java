package com.bpt.ui.view.physical.Contract.process;

import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
public class NodeCard extends CustomComponent {

	public NodeCard(boolean isShow, String... strings) {
		VerticalLayout mainLayout = new VerticalLayout();

		for (String string : strings) {
			Label label = new Label();
			label.setValue(string);
			mainLayout.addComponent(label);
			mainLayout.setComponentAlignment(label, Alignment.MIDDLE_CENTER);
		}
		if (isShow) {
			addStyleName("erp-customCardView-item erp-process-card");
		}
		setCompositionRoot(mainLayout);
	}
}
