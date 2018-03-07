package com.bpt.ui.view.physical.Contract.Cost;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.activiti.view.ContractParameterView;
import com.bpt.activiti.view.CostConfirmComponent;
import com.bpt.entity.ContractCost;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ComodityCostWindows extends Window {
	@Autowired
	private CostConfirmComponent costConfirmComponent;

	private ContractParameterView parameterSheet;
	private TabSheet tabSheet;
	private Panel panel = new Panel();
	
	@Autowired
	private ApplicationContext context;
	
	@PostConstruct
	private void init() {
		initUI();
	}
	public void initData(ContractCost contractCost) {
		costConfirmComponent.initData(contractCost);
		parameterSheet.initDate(contractCost.getContract());
	}
	
	
	private void initUI() {
		setModal(true);
		center();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");
		tabSheet.addTab(panel, "Main Detail");
		//panel.setContent(mainLayout);

		parameterSheet = context.getBean(ContractParameterView.class);
		tabSheet.addTab(parameterSheet, "Parameter");

		Label PriceDetailLayer = new Label(StringConstants.Commodity_Cost_Detail);
		mainLayout.addComponent(PriceDetailLayer);
		mainLayout.setComponentAlignment(PriceDetailLayer, Alignment.BOTTOM_CENTER);
		
		mainLayout.addComponent(costConfirmComponent);
		
		setWidth("1000px");
		setHeight("80%");
		setContent(mainLayout);
	}
}
