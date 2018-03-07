package com.bpt.ui.view.physical.Contract.Event;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
@Component
public class ResourceInfoCard extends CustomComponent {

	private Label latestArrivalPeriodDateValue;
	private Label latestShipmentDateValue;
	private Label laycanEndDateValue;
	private Label laycanStartDateValue;
	private Label QuantityValue;
	private Label Tolerance;
	private Label contractRefValue;
	private Label CommodityValue;
	private Label resourceRefValue;
	private Label BrandValue;

	@Autowired
	private CommodityService commodityService;
	
	public ResourceInfoCard(@Autowired ApplicationContext context) {
		
		commodityService = context.getBean(CommodityService.class);

		// gridview
		GridLayout commodityInfo = new GridLayout(4, 6);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");

		// ************* Line 1 *****************
		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		contractRef.addStyleName("erp-control-label");
		contractRefValue = new Label();
		contractRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(contractRef, 0, 0);
		commodityInfo.addComponent(contractRefValue, 1, 0);

		Label resourceRef = new Label(StringConstants.RESOURCE_REF);
		resourceRef.addStyleName("erp-control-label");
		resourceRefValue = new Label();
		resourceRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(resourceRef, 2, 0);
		commodityInfo.addComponent(resourceRefValue, 3, 0);

		// ************* Line 2 *****************
		Label Commodity = new Label(StringConstants.COMMODITY);
		Commodity.addStyleName("erp-control-label");
		CommodityValue = new Label();

		CommodityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Commodity, 0, 1);
		commodityInfo.addComponent(CommodityValue, 1, 1);

		Label Brand = new Label(StringConstants.Brand);
		Brand.addStyleName("erp-control-label");
		BrandValue = new Label();
		BrandValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Brand, 2, 1);
		commodityInfo.addComponent(BrandValue, 3, 1);

		// ************* Line 3 *****************
		Label Quantity = new Label(StringConstants.QUANTITY);
		Quantity.addStyleName("erp-control-label");
		QuantityValue = new Label();
		QuantityValue.addStyleName("erp-form-control");
		Tolerance = new Label();
		Tolerance.addStyleName("erp-form-control");
		commodityInfo.addComponent(Quantity, 0, 2);
		commodityInfo.addComponent(QuantityValue, 1, 2);
		commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);

		// ************* Line 4 *****************
		// Laycan Start Date
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
		laycanStartDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(laycanStartDateLabel, 0, 3);

		laycanStartDateValue = new Label();
		laycanStartDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(laycanStartDateValue, 1, 3);

		// Load Port
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
		laycanEndDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(laycanEndDateLabel, 2, 3);
		laycanEndDateValue = new Label();
		laycanEndDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(laycanEndDateValue, 3, 3);

		// ************* Line 5 *****************
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
		latestShipmentDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(latestShipmentDateLabel, 0, 4);
		latestShipmentDateValue = new Label();
		latestShipmentDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(latestShipmentDateValue, 1, 4);

		// Latest Arrival Date
		Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
		latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
		commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 4);
		latestArrivalPeriodDateValue = new Label();

		latestArrivalPeriodDateValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 4);

	}

	// 初始化数据
	public void init(Contractresource resource) {

		SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
		Commodity commodity = commodityService.findById(resource.getCommodityId());
		CommodityValue.setValue(commodity.getGroup().getName());
		resourceRefValue.setValue(resource.getResourceRef());
		BrandValue.setValue(commodity.getName());
		contractRefValue.setValue(resource.getContract().getContractId());
		QuantityValue.setValue(NumberUtils.bigDecimalToString(resource.getQuantity()));
		Tolerance.setValue("+" + NumberUtils.bigDecimalToString(resource.getTolerancePlus()) + "%/-"
				+ NumberUtils.bigDecimalToString(resource.getToleranceMinus()) + "%");

		if (resource.getLaycanStartDate() != null)
			laycanStartDateValue.setValue(fomater.format(resource.getLaycanStartDate()));
		else
			laycanStartDateValue.setValue("");

		if (resource.getLaycanEndDate() != null)
			laycanEndDateValue.setValue(fomater.format(resource.getLaycanEndDate()));
		else
			laycanEndDateValue.setValue("");

		if (resource.getLatestShipmentDate() != null)
			latestShipmentDateValue.setValue(fomater.format(resource.getLatestShipmentDate()));
		else
			latestShipmentDateValue.setValue("");

		if (resource.getLatestArrivalPeriodDate() != null)
			latestArrivalPeriodDateValue.setValue(fomater.format(resource.getLatestArrivalPeriodDate()));
		else
			latestArrivalPeriodDateValue.setValue("");
	}

}
