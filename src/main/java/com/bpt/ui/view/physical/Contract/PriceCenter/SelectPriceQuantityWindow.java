package com.bpt.ui.view.physical.Contract.PriceCenter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.service.BLDDMappingService;
import com.bpt.service.ContractCostPriceDetailService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

import fr.expression4j.basic.MathematicalElement;

@SuppressWarnings("serial")
public class SelectPriceQuantityWindow extends Window {


	private ApplicationContext context;

	private PriceIndexService priceComponentService;
	
	private Table table;

	private ResourceComponentService resourceComponentService;

	private ContractCostPriceDetailService contractCostPriceDetailService;

	private ContractResourcePrice contractResourcePrice;
	
	private Boolean editable;

	@Autowired
	private BLDDMappingService blDDMappingService;
	
	public SelectPriceQuantityWindow(@Autowired ApplicationContext context, Boolean editable) {
		super(); // Set window caption
		center();
		setWidth("800px");
		this.context = context;
		this.editable = editable;
		priceComponentService = context.getBean(PriceIndexService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		contractCostPriceDetailService = context.getBean(ContractCostPriceDetailService.class);
		blDDMappingService = context.getBean(BLDDMappingService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);

		table.setColumnHeader("Contract_Value", "Contract Value");
		table.setColumnHeader("Load_Value", "Load Value");
		table.setColumnHeader("Disport_Value", "Disport Value");
		table.setColumnHeader("CIQ_Value", "CIQ Value");
		table.setColumnHeader("SGS_Value", "SGS Value");
		table.setColumnHeader("Actual_Value", "Actual Value");

		table.addContainerProperty("Contract_Value", Button.class, null);
		table.addContainerProperty("Load_Value", Button.class, null);
		table.addContainerProperty("Disport_Value", Button.class, null);
		table.addContainerProperty("CIQ_Value", Button.class, null);
		table.addContainerProperty("SGS_Value", Button.class, null);
		table.addContainerProperty("Actual_Value", Button.class, null);
		
		Button closebtn = new Button(StringConstants.Close);

		closebtn.addClickListener(e -> {
			close();
		});

		mainLayout.addComponent(closebtn);
		mainLayout.setComponentAlignment(closebtn, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initData(Contractresource resource) {
		int j = 1;
		DecimalFormat decimalFormat = new DecimalFormat("#,##0.0000");
		
	}

}
