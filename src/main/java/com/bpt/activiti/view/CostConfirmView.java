package com.bpt.activiti.view;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.constant.StringConstants;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class CostConfirmView extends CustomComponent {

	private Label PriceDetailLayer;

	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	
	private CostConfirmComponent costConfirmComponent;
	
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private CommodityService commodityService;
	public CostConfirmView(@Autowired ApplicationContext context) {
		super(); // Set window caption

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);
		/**
		 *  显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6,1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF+":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new  Label(StringConstants.Vessel+":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY+":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);
		mainLayout.addComponent(headgridLayout);
		
		costConfirmComponent = context.getBean(CostConfirmComponent.class);
		mainLayout.addComponent(costConfirmComponent);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}

	public void initData(ContractCost contractCost) {
		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		if (contractCost != null) {
			// 资源编号-Cost
			resourceRefNo = contractCost.getContractresource().getResourceRef();
			// 货       种 -Cost
			commidityName = commodityService.findById(contractCost.getContractresource().getCommodityId()).getShortName();
			// 船       名-Cost
			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventName(contractCost.getContractresource(), "Vessel Nomination");
			if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
				vesselName = contractShipmentEvent.getVessel().getName();
			}
		}
		
		resourceRefVal.setValue(resourceRefNo);
	    vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);
		
		costConfirmComponent.initData(contractCost);
	}
}
