package com.bpt.ui.view.physical.Contract.Event.VesselMovement;

import com.bpt.entity.Ship;
import com.constant.StringConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
public class ShipCard extends CustomComponent {
	private Label imoValue;
	private Label dwtValue;
	private Label kellHeightValue;
	private Label shipValue;

	public void init(Ship ship) {
		if (ship == null) {
			shipValue.setValue("");
			imoValue.setValue("");
			dwtValue.setValue("");
			kellHeightValue.setValue("");
			return;
		}
		
		if (ship.getName()==null || ship.getName().equals(""))
			shipValue.setValue("");
		else
			shipValue.setValue(ship.getName());

		if (ship.getImo() == null || ship.getImo().equals(""))
			imoValue.setValue("");
		else
			imoValue.setValue(ship.getImo());

		if (ship.getDwt() == null || ship.getDwt().toString().equals(""))
			dwtValue.setValue("");
		else
			dwtValue.setValue(ship.getDwt().toString());

		if (ship.getKeelHeight() == null || ship.getKeelHeight().toString().equals(""))
			kellHeightValue.setValue("");
		else
			kellHeightValue.setValue(ship.getKeelHeight().toString());				
	}

	public ShipCard() {
		// gridview
		GridLayout commodityInfo = new GridLayout(4, 2);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");

		// ************* Line 1 *****************		
		Label shipLabel = new Label(StringConstants.SHIP_NAME);
		shipLabel.addStyleName("erp-control-label");
		shipValue = new Label();
		shipValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(shipLabel, 0, 0);
		commodityInfo.addComponent(shipValue, 1, 0);
		
		Label imoLabel = new Label(StringConstants.SHIP_IMO);
		imoLabel.addStyleName("erp-control-label");
		imoValue = new Label();
		imoValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(imoLabel, 2, 0);
		commodityInfo.addComponent(imoValue, 3, 0);

		// ************* Line 2 *****************
		Label dwtLabel = new Label(StringConstants.DWT);
		dwtLabel.addStyleName("erp-control-label");
		dwtValue = new Label();
		dwtValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(dwtLabel, 0, 1);
		commodityInfo.addComponent(dwtValue, 1, 1);

		Label kellHeightLabel = new Label(StringConstants.KEEL_HEIGHT);
		kellHeightLabel.addStyleName("erp-control-label");
		kellHeightValue = new Label();
		kellHeightValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(kellHeightLabel, 2, 1);
		commodityInfo.addComponent(kellHeightValue, 3, 1);		
	}

}
