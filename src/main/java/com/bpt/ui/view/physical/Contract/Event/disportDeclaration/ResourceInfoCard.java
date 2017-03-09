package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Ship;
import com.bpt.service.BillLadingService;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;

@SuppressWarnings("serial")
public class ResourceInfoCard extends CustomComponent {

	private Label VesselValue;
	private Label QuantityValue;
	private Label contractRefValue;
	private Label CommodityValue;
	private Label resourceRefValue;
	private Label BrandValue;
	
	public ResourceInfoCard() {
		// gridview
		GridLayout commodityInfo = new GridLayout(4, 6);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");

		// ************* Line 1 *****************
		Label contractRef = new Label("Contract Ref:");
		contractRef.addStyleName("erp-control-label");
		contractRefValue = new Label();
		contractRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(contractRef, 0, 0);
		commodityInfo.addComponent(contractRefValue, 1, 0);

		Label resourceRef = new Label("Resource Ref:");
		resourceRef.addStyleName("erp-control-label");
		resourceRefValue = new Label();
		resourceRefValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(resourceRef, 2, 0);
		commodityInfo.addComponent(resourceRefValue, 3, 0);

		// ************* Line 2 *****************
		Label Commodity = new Label("Commodity:");
		Commodity.addStyleName("erp-control-label");
		CommodityValue = new Label();

		CommodityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Commodity, 0, 1);
		commodityInfo.addComponent(CommodityValue, 1, 1);

		Label Brand = new Label("Brand:");
		Brand.addStyleName("erp-control-label");
		BrandValue = new Label();
		BrandValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Brand, 2, 1);
		commodityInfo.addComponent(BrandValue, 3, 1);

		// ************* Line 3 *****************
		Label Vessel = new Label("Vessel:");
		Vessel.addStyleName("erp-control-label");
		VesselValue = new Label();
		VesselValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Vessel, 0, 2);
		commodityInfo.addComponent(VesselValue, 1, 2);
		
		Label Quantity = new Label("Load Total Qty:");
		Quantity.addStyleName("erp-control-label");
		QuantityValue = new Label();
		QuantityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Quantity, 2, 2);
		commodityInfo.addComponent(QuantityValue, 3, 2);
	}

	// 初始化数据
	public void init(Contractresource resource, Double loadTotalQty, Ship ship) {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
		DecimalFormat df = new DecimalFormat("##,###.00"); 

		CommodityValue.setValue(resource.getCommodity().getGroup().getName());
		resourceRefValue.setValue(resource.getResourceRef());
		BrandValue.setValue(resource.getCommodity().getName());
		contractRefValue.setValue(resource.getContract().getContractId());
		if (ship != null) 
			VesselValue.setValue(ship.getName());
		
		if (loadTotalQty != null)
			QuantityValue.setValue(df.format(loadTotalQty));
	}

}
