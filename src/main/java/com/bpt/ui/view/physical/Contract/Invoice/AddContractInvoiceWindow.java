package com.bpt.ui.view.physical.Contract.Invoice;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Place;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PlaceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ShipService;
import com.bpt.service.UserService;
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
public class AddContractInvoiceWindow extends Window {
	
	private TextField InvoiceRefValue;	
	private ComboBox CounterpartyValue;
	private ComboBox InvoiceTypeValue;
	private TextField AmountValue;
	private Item currencyItem;
	private ComboBox CurrencyValue;
	private Label StatusValue;
	private DateField InvoiceDateValue;
	private TextField detailValue;
	
	private Button submit;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private ContractInvoiceService contractInvoiceService;
	
	
	private ApplicationContext context;

	private Label ResourceRef;

	private Contract contract;
	
	private ContractInvoice contractInvoice;
		
	
	public AddContractInvoiceWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		itemService = context.getBean(ItemService.class);
		
		companyService = context.getBean(CompanyService.class);
			
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 3);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label("Invoice Ref");
		gridLayout.addComponent(InvoiceRef, 0, 0);
		
		InvoiceRefValue = new TextField();
		gridLayout.addComponent(InvoiceRefValue, 1, 0);
		
		
		Label CounterParty = new Label("Counter Party");
		gridLayout.addComponent(CounterParty, 2, 0);
		
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(CounterpartyValue, 3,0);
		
		Label InvoiceType = new Label("Invoice Type");
		InvoiceTypeValue = new ComboBox();
		ItemGroup InvoiceTypeValueGroup = new ItemGroup();
		InvoiceTypeValueGroup.setId(32);
		List<Item> InvoiceTypeValueList = itemService.findByItemGroup(InvoiceTypeValueGroup);
		BeanItemContainer<Item> InvoiceTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		InvoiceTypeValueContainer.addAll(InvoiceTypeValueList);
		InvoiceTypeValue.setContainerDataSource(InvoiceTypeValueContainer);
		InvoiceTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		InvoiceTypeValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(InvoiceType, 4,1);
		gridLayout.addComponent(InvoiceTypeValue, 5,1);
		
		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.setEnabled(false);
		gridLayout.addComponent(AmountValue, 1, 1);	
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(2);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		CurrencyValue.setContainerDataSource(currencyValueContainer);
		CurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CurrencyValue.setItemCaptionPropertyId("name");
		
		gridLayout.addComponent(CurrencyValue, 3, 1);	
		
		Label Status = new Label("Status"); 
		gridLayout.addComponent(Status, 4, 1);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5, 1);	
	
		Label InvoiceDate = new Label("Invoice Date");
		InvoiceDateValue = new DateField();
		InvoiceDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(InvoiceDate, 0,2);
		gridLayout.addComponent(InvoiceDateValue, 1,2);
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 2, 2);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		gridLayout.addComponent(detailValue, 3, 2,5,2);
		
			
		mainLayout.addComponents(gridLayout);
		
		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		
		Button save = new Button("Save");
		save.setWidth("100px");
		save.addClickListener(e -> {
			
			save.setEnabled(false);
			
			if(contractInvoice == null){
				contractInvoice = new ContractInvoice();
				contractInvoice.setContract(contract);
			}
			
			contractInvoice.setInvoiceRef(InvoiceRefValue.getValue());
			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setAmount(new Double(AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());
			contractInvoice.setInvoiceType((Item) InvoiceTypeValue.getValue());
			contractInvoice.setDetail(detailValue.getValue());
			
			Item invoiceStatus = new Item();
			invoiceStatus.setId(35);
			contractInvoice.setInvoiceStatusId(invoiceStatus);
			
			contractInvoice = contractInvoiceService.save(contractInvoice);
			
				
		    commitAfter();						
		});

		submit = new Button("Submit");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			
			submit.setEnabled(false);
			
			if(contractInvoice == null){
				contractInvoice = new ContractInvoice();
				contractInvoice.setContract(contract);
			}
			
			contractInvoice.setInvoiceRef(InvoiceRefValue.getValue());
			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setAmount(new Double(AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());
			contractInvoice.setInvoiceType((Item) InvoiceTypeValue.getValue());
			contractInvoice.setDetail(detailValue.getValue());
			
			Item invoiceStatus = new Item();
			invoiceStatus.setId(36);
			contractInvoice.setInvoiceStatusId(invoiceStatus);
			
			contractInvoice = contractInvoiceService.save(contractInvoice);
		    commitAfter();						
		});
		
		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		mainLayout.addComponent(ActionLayout);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initNewEvent(Contract contract) {
		this.contract = contract;
		contractInvoice = new ContractInvoice();
		contractInvoice.setContract(contract);
	}
	
	public void initEditData(ContractInvoice contractInvoice){
		this.contractInvoice = contractInvoice;
		this.contract = contractInvoice.getContract();

		Double amount = 0.0;
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd"); 
		AmountValue.setValue(amount.toString());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		InvoiceDateValue.setValue(contractInvoice.getCreateDate());
		if(contractInvoice.getDetail()!=null){
			detailValue.setValue(contractInvoice.getDetail());
		}

		
	}
	
    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractPaymentView().initDate(contract);
	}


		
	
}
