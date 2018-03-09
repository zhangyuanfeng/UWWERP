package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.text.DecimalFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ship;
import com.bpt.service.CommodityService;
import com.constant.StringConstants;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;

@SuppressWarnings("serial")
@Component
public class DDResourceInfoCard extends CustomComponent {

	private Label VesselValue;
	private Label QuantityValue;
	private Label contractRefValue;
	private Label CommodityValue;
	private Label resourceRefValue;
	private Label BrandValue;
	@Autowired
	private CommodityService commodityService;
	
	public DDResourceInfoCard(@Autowired ApplicationContext context) {
		
		commodityService = context.getBean(CommodityService.class);
		// gridview
		GridLayout commodityInfo = new GridLayout(2, 7);
		setCompositionRoot(commodityInfo);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");
		commodityInfo.setColumnExpandRatio(0, 1.0f);
		commodityInfo.setColumnExpandRatio(1, 2 * 1.0f);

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
		commodityInfo.addComponent(resourceRef, 0, 1);
		commodityInfo.addComponent(resourceRefValue, 1, 1);

		// ************* Line 2 *****************
		Label Commodity = new Label(StringConstants.COMMODITY);
		Commodity.addStyleName("erp-control-label");
		CommodityValue = new Label();
		CommodityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Commodity, 0, 2);
		commodityInfo.addComponent(CommodityValue, 1, 2);

		Label Brand = new Label(StringConstants.Brand);
		Brand.addStyleName("erp-control-label");
		BrandValue = new Label();
		BrandValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Brand, 0, 3);
		commodityInfo.addComponent(BrandValue, 1, 3);

		// ************* Line 3 *****************
		Label Vessel = new Label(StringConstants.Vessel);
		Vessel.addStyleName("erp-control-label");
		VesselValue = new Label();
		VesselValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Vessel, 0, 4);
		commodityInfo.addComponent(VesselValue, 1, 4);

		Label Quantity = new Label(StringConstants.Load_Total_Qty);
		Quantity.addStyleName("erp-control-label");
		QuantityValue = new Label();
		QuantityValue.addStyleName("erp-form-control");
		commodityInfo.addComponent(Quantity, 0, 5);
		commodityInfo.addComponent(QuantityValue, 1, 5);
	}

	// 初始化数据
	public void init(Contractresource resource, BigDecimal loadTotalQty, Ship ship) {

		// SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
		DecimalFormat df = new DecimalFormat("##,###.00");
		Commodity commodity = commodityService.findById(resource.getCommodityId());
		CommodityValue.setValue(commodity.getGroup().getName());
		resourceRefValue.setValue(resource.getResourceRef());
		BrandValue.setValue(commodity.getName());
		contractRefValue.setValue(resource.getContract().getContractId());
		if (ship != null)
			VesselValue.setValue(ship.getName());

		if (loadTotalQty != null)
			QuantityValue.setValue(df.format(loadTotalQty));
	}

}
