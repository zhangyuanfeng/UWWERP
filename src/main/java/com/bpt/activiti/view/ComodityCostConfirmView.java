package com.bpt.activiti.view;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.BLMappingService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ComodityCostConfirmView extends CustomComponent {

	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	
	@Autowired
	private CommodityService commodityService;
	
	private Button btnChain;
	
	private CostConfirmComponent costConfirmComponent;
	
	private ContractCost contractCost;
	
	private ContractShipmentEventService contractShipmentEventService;

	public ComodityCostConfirmView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		commodityService =  context.getBean(CommodityService.class);
				
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		Label PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setSizeFull();
		btnChain = new Button("Contract Information");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.CHAIN);
		headerLayout.addComponents(PriceDetailLayer, btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(headerLayout);
		// 查看合同
		btnChain.addClickListener(e -> {
			BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
			window.initBrowseData(contractCost.getContract());
			window.setWidth("1200px");
			UI.getCurrent().addWindow(window);
		});
		
		/**
		 * 显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6, 1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF + ":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new Label(StringConstants.Vessel + ":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY + ":");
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
		this.contractCost = contractCost;

		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		if (contractCost != null) {
			// 资源编号-Cost
			if(contractCost.getContractresource().getCounterpartyResource()!=null)
				resourceRefNo = contractCost.getContractresource().getCounterpartyResource().getResourceRef();
			else
				resourceRefNo = contractCost.getContractresource().getResourceRef();
			// 货 种 -Cost
			commidityName = commodityService.findById(contractCost.getContractresource().getCommodityId()).getShortName();
			// 船 名-Cost
			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractresourceAndEventName(contractCost.getContractresource(), "Vessel Nomination");
			if (contractShipmentEvent != null && contractShipmentEvent.getVessel() != null) {
				vesselName = contractShipmentEvent.getVessel().getName();
			}
		}
		
		resourceRefVal.setValue(resourceRefNo);
		vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);

		costConfirmComponent.initData(contractCost);
	}
}
