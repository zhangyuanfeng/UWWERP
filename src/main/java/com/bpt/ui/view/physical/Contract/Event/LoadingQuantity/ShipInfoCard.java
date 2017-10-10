package com.bpt.ui.view.physical.Contract.Event.LoadingQuantity;

import com.bpt.entity.Ship;
import com.constant.StringConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
public class ShipInfoCard extends CustomComponent {
	private Label shipNameValue;

	public void init(Ship ship) {
		if (ship == null) {
			shipNameValue.setValue("");
			return;
		}

		if (ship.getName() == null || ship.getName().equals(""))
			shipNameValue.setValue("");
		else
			shipNameValue.setValue(ship.getName());
	}

	public ShipInfoCard() {

		// gridview
		GridLayout commodityInfo = new GridLayout(4, 1);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");

		// ************* Line 1 *****************
		Label shipNameLabel = new Label(StringConstants.Vessel);
		shipNameLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(shipNameLabel, 0, 0);

		shipNameValue = new Label();
		shipNameValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(shipNameValue, 1, 0, 3, 0);

	}
}
