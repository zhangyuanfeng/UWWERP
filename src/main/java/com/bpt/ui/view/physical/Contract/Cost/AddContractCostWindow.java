package com.bpt.ui.view.physical.Contract.Cost;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PlaceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ShipService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Property;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class AddContractCostWindow extends Window {

	private ComboBox costTypeValue;
	private ComboBox counterpartyValue;
	private DateField costDateValue;
	private TextField amountValue;
	private ComboBox currencyValue ;
	private ComboBox paymentTermValue ;
	private TextField detailValue;
	private Button submit;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private PlaceService placeService;
	
	private ContractCostService contractCostService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Contract contract;
	
	private ContractCost contractCost;
	
	public AddContractCostWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		itemService = context.getBean(ItemService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("80%");

		Label Commodity = new Label("Cost Type");
		gridLayout.addComponent(Commodity, 0, 0);

		costTypeValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(20);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		costTypeValue.setContainerDataSource(CommodityValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(costTypeValue, 1, 0);
		

		Label Counterparty = new Label("Counterparty");
		gridLayout.addComponent(Counterparty, 0, 1);
		counterpartyValue = new ComboBox();
		List<Company> counterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> counterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyValueContainer.addAll(counterpartyValueList);
		counterpartyValue.setContainerDataSource(counterpartyValueContainer);
		counterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyValue.setItemCaptionPropertyId("companyCode");
		counterpartyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(counterpartyValue, 1, 1);
		

		Label ChargeTime = new Label("Charge Time");
		gridLayout.addComponent(ChargeTime, 0, 2);
		gridLayout.setComponentAlignment(ChargeTime, Alignment.MIDDLE_CENTER);
		costDateValue = new DateField();
		gridLayout.addComponent(costDateValue, 1, 2);	
		
		
		Label Amount = new Label("Amount"); 
		gridLayout.addComponent(Amount, 0, 3);
		amountValue = new TextField();
		gridLayout.addComponent(amountValue, 1, 3);

		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 0, 4);
		currencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(2);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(currencyValue, 1, 4);
		
		Label PaymentTerm = new Label("Payment Term"); 
		gridLayout.addComponent(PaymentTerm, 0, 5);
		paymentTermValue = new ComboBox();
		ItemGroup paymentTermValueGroup = new ItemGroup();
		paymentTermValueGroup.setId(7);
		List<Item> paymentTermValueList = itemService.findByItemGroup(paymentTermValueGroup);
		BeanItemContainer<Item> paymentTermValueContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermValueContainer.addAll(paymentTermValueList);
		paymentTermValue.setContainerDataSource(paymentTermValueContainer);
		paymentTermValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermValue.setItemCaptionPropertyId("name");
		paymentTermValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(paymentTermValue, 1, 5);
		
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 6);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		gridLayout.addComponent(detailValue, 1, 6);
		
		// 提交
		submit = new Button("Submit");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			
			submit.setEnabled(false);
			
			if(contractCost == null){
				contractCost = new ContractCost();
				contractCost.setContract(contract);
			}
			
			contractCost.setCostType((Item) costTypeValue.getValue());
			contractCost.setCompany((Company)counterpartyValue.getValue());
			contractCost.setDate(costDateValue.getValue());
			contractCost.setAmount(new Double(amountValue.getValue()));
			contractCost.setCurrency((Item) currencyValue.getValue());
			contractCost.setPaymentTerm((Item) paymentTermValue.getValue());
			contractCost.setDetail(detailValue.getValue());		
			
			contractCostService.save(contractCost);
				
		    commitAfter();						
		});
		
		mainLayout.addComponents(gridLayout,submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}


	public void initNewEvent(Contract contract) {
			this.contract = contract;
	}
	
	public void initEditData(ContractCost contractCost){
		this.contractCost = contractCost;
		this.contract = contractCost.getContract();
		costTypeValue.setValue(contractCost.getCostType());
		counterpartyValue.setValue(contractCost.getCompany());
		costDateValue.setValue(contractCost.getDate());
		detailValue.setValue(contractCost.getDetail());
		amountValue.setValue(contractCost.getAmount().toString());
		currencyValue.setValue(contractCost.getCurrency());
		paymentTermValue.setValue(contractCost.getPaymentTerm());
	}
	

    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractCostView().initDate(contract);
	}
		
}
