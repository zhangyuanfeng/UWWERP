package com.bpt.ui.view.physical.Contract.Event;

import java.text.SimpleDateFormat;

import com.bpt.entity.Contractresource;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;

@SuppressWarnings("serial")
public class ResourceInfoCard extends CustomComponent {

	public ResourceInfoCard(Contractresource resource) {

		// gridview
		GridLayout commodityInfo = new GridLayout(4, 6);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");

		// ************* Line 1 *****************
		Label contractRef = new Label("Contract Ref:");
		contractRef.addStyleName("erp-control-label");
		Label contractRefValue = new Label(resource.getContract().getContractId());
		contractRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(contractRef, 0, 0);
		commodityInfo.addComponent(contractRefValue, 1, 0);

		Label resourceRef = new Label("Resource Ref:");
		resourceRef.addStyleName("erp-control-label");
		Label resourceRefValue = new Label(resource.getResourceRef());
		resourceRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(resourceRef, 2, 0);
		commodityInfo.addComponent(resourceRefValue, 3, 0);

		// ************* Line 2 *****************
		Label Commodity = new Label("Commodity:");
		Commodity.addStyleName("erp-control-label");
		Label CommodityValue = new Label(resource.getCommodity().getGroup().getName());
		CommodityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Commodity, 0, 1);
		commodityInfo.addComponent(CommodityValue, 1, 1);

		Label Brand = new Label("Brand:");
		Brand.addStyleName("erp-control-label");
		Label BrandValue = new Label(resource.getCommodity().getName());
		BrandValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Brand, 2, 1);
		commodityInfo.addComponent(BrandValue, 3, 1);

		// ************* Line 3 *****************
		Label Quantity = new Label("Quantity:");
		Quantity.addStyleName("erp-control-label");
		Label QuantityValue = new Label(new Double(resource.getQuantity()).toString());
		QuantityValue.addStyleName("erp-form-control");
		Label Tolerance = new Label("+" + new Double(resource.getTolerancePlus()).toString() + "%/-"
				+ new Double(resource.getToleranceMinus()).toString() + "%");
		Tolerance.addStyleName("erp-form-control");
		commodityInfo.addComponent(Quantity, 0, 2);
		commodityInfo.addComponent(QuantityValue, 1, 2);
		commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);

		// ************* Line 4 *****************
		// Laycan Start Date
		Label laycanStartDateLabel = new Label("Laycan Start Date:");
		laycanStartDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(laycanStartDateLabel, 0, 3);

		SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
		Label laycanStartDateValue;
		if (resource.getLaycanStartDate() != null)
			laycanStartDateValue = new Label(fomater.format(resource.getLaycanStartDate()));
		else
			laycanStartDateValue = new Label();
		laycanStartDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(laycanStartDateValue, 1, 3);

		// Load Port
		Label laycanEndDateLabel = new Label("Laycan End Date:");
		laycanEndDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(laycanEndDateLabel, 2, 3);
		Label laycanEndDateValue;
		if (resource.getLaycanEndDate() != null)
			laycanEndDateValue = new Label(fomater.format(resource.getLaycanEndDate()));
		else
			laycanEndDateValue = new Label();
		laycanEndDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(laycanEndDateValue, 3, 3);

		// ************* Line 5 *****************
		Label latestShipmentDateLabel = new Label("Latest shipment Date:");
		latestShipmentDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(latestShipmentDateLabel, 0, 4);
		Label latestShipmentDateValue;
		if (resource.getLatestShipmentDate() != null)
			latestShipmentDateValue = new Label(fomater.format(resource.getLatestShipmentDate()));
		else
			latestShipmentDateValue = new Label();
		latestShipmentDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(latestShipmentDateValue, 1, 4);

		// Latest Arrival Period
		Label latestArrivalPeriodDateLabel = new Label("Latest Arrival Period:");
		latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 4);
		Label latestArrivalPeriodDateValue;
		if (resource.getLatestArrivalPeriodDate() != null)
			latestArrivalPeriodDateValue = new Label(fomater.format(resource.getLatestArrivalPeriodDate()));
		else
			latestArrivalPeriodDateValue = new Label();
		latestArrivalPeriodDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 4);

	}

}
