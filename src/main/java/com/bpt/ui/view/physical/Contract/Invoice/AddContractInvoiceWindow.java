package com.bpt.ui.view.physical.Contract.Invoice;

import java.text.SimpleDateFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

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
		InvoiceRefValue.addValidator(new StringLengthValidator("The Invoice Ref must be 0-100 characters.", 0, 100, true));
		gridLayout.addComponent(InvoiceRefValue, 1, 0);
		
		InvoiceRefValue.addValueChangeListener(e -> {
			try {
				InvoiceRefValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				InvoiceRefValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		gridLayout.addComponent(InvoiceType, 4,0);
		gridLayout.addComponent(InvoiceTypeValue, 5,0);
		
		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Amount is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(AmountValue, 1, 1);	
		
		AmountValue.addValueChangeListener(e -> {
			try {
				AmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				AmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));
		gridLayout.addComponent(detailValue, 3, 2,5,2);
		
		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
//			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setAmount(new Double(AmountValue.getValue() == null ? "0" : AmountValue.getValue()));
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
//			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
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
//		CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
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
