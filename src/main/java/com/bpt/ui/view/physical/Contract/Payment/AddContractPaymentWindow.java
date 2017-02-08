package com.bpt.ui.view.physical.Contract.Payment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.UserService;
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
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class AddContractPaymentWindow extends Window {
	
	private TextField PaymentRefValue;	
	private ComboBox CounterpartyValue;
	private ComboBox OperationUserValue;
	private TextField AmountValue;
	private Item currencyItem;
	private TextField CurrencyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox BankValue;
	private ComboBox AccountValue;
	private ComboBox LCValue;
	private Label StatusValue;
	private DateField estimatePaymentDateValue;
	private DateField PaymentDateValue;
	private Label requestDateValue;
	private TextField detailValue;
	
	private Button submit;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private UserService userService;
	
	private ContractCostService contractCostService;
	
	private LCResourceService lcResourceService;
	
	private ContractPaymentService contractPaymentService;
	
	private BankAccountService bankAccountService;
	
	private ContractPaymentDetailService contractPaymentDetailService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private Contract contract;
	
	private ContractPayment contractPayment;
	
	private BeanItemContainer<ContractPaymentDetail> contractCostContainer;
	
	private List<ContractPaymentDetail> PaymentDetailList;
	
	public AddContractPaymentWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		itemService = context.getBean(ItemService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		userService = context.getBean(UserService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		contractPaymentService = context.getBean(ContractPaymentService.class);
		
		bankAccountService = context.getBean(BankAccountService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		Button save = new Button("Save");
		submit = new Button("Submit");

		Label PaymentRef = new Label("Payment Ref");
		gridLayout.addComponent(PaymentRef, 0, 0);
		
		PaymentRefValue = new TextField();
		PaymentRefValue.setRequired(true);
		PaymentRefValue.setRequiredError("Payment Ref can not be null");
		PaymentRefValue.addValidator(new StringLengthValidator("The Payment Ref must be 1-50 characters.", 1, 50, false));
		PaymentRefValue.setImmediate(true);
		gridLayout.addComponent(PaymentRefValue, 1, 0);
		
		PaymentRefValue.addValueChangeListener(e1 -> {
	        try {
	        	PaymentRefValue.validate();
	        	save.setEnabled(true);
	        	submit.setEnabled(true);
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            PaymentRefValue.setValidationVisible(true);
	            save.setEnabled(false);
	            submit.setEnabled(true);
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
		
		Label Requestor = new Label("Requestor");
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new ComboBox();
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");	
		gridLayout.addComponent(OperationUserValue, 5,0);
		

		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Amount is a Double and has 1-3 decimal places."));
		AmountValue.setEnabled(false);
		gridLayout.addComponent(AmountValue, 1, 1);	
		
		AmountValue.addValueChangeListener(e1 -> {
	        try {
	        	AmountValue.validate();
	        	save.setEnabled(true);
	        	submit.setEnabled(true);
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            AmountValue.setValidationVisible(true);
	            save.setEnabled(false);
	            submit.setEnabled(true);
	        }
		});
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new TextField();
		CurrencyValue.addValidator(new RegexpValidator("^\\d{1,10}$","The Currency is a positive integer."));
		CurrencyValue.setEnabled(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);	
		
		CurrencyValue.addValueChangeListener(e1 -> {
	        try {
	        	CurrencyValue.validate();
	        	save.setEnabled(true);
	        	submit.setEnabled(true);
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            CurrencyValue.setValidationVisible(true);
	            save.setEnabled(false);
	            submit.setEnabled(true);
	        }
		});
		
		Label PaymentTerms = new Label("Payment Terms:");
		PaymentTermsValue = new ComboBox();
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(7);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(PaymentTerms, 4,1);
		gridLayout.addComponent(PaymentTermsValue, 5,1);
		
		Label Bank = new Label("Bank:");
		gridLayout.addComponent(Bank, 0,2);
		BankValue = new ComboBox();
		gridLayout.addComponent(BankValue, 1,2);
		
		CounterpartyValue.addValueChangeListener(e -> {
			List<Company> BankValueList = bankAccountService.findCompanyBank((Company) CounterpartyValue.getValue());
			BeanItemContainer<Company> BankValueContainer = new BeanItemContainer<Company>(Company .class);
			BankValueContainer.addAll(BankValueList);
			BankValue.setContainerDataSource(BankValueContainer);
			BankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BankValue.setItemCaptionPropertyId("companyCode");	
		});
		
	
		Label Account = new Label("Account:");
		gridLayout.addComponent(Account, 2,2);
		AccountValue = new ComboBox();
		gridLayout.addComponent(AccountValue, 3,2);
		
		BankValue.addValueChangeListener(e -> {
			List<BankAccount> AccountValueList = bankAccountService.findByCompanyAndBank((Company) CounterpartyValue.getValue(),(Company)BankValue.getValue());
			BeanItemContainer<BankAccount> AccountValueContainer = new BeanItemContainer<BankAccount>(BankAccount .class);
			AccountValueContainer.addAll(AccountValueList);
			AccountValue.setContainerDataSource(AccountValueContainer);
			AccountValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			AccountValue.setItemCaptionPropertyId("accountNo");	
		});
		
		Label Status = new Label("Status:");
		gridLayout.addComponent(Status, 4,2);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5,2);
		
		Label estimatePaymentDate = new Label("Est Payment Date:");
		estimatePaymentDateValue = new DateField();
		estimatePaymentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(estimatePaymentDate, 0,3);
		gridLayout.addComponent(estimatePaymentDateValue, 1,3);
		
		Label PaymentDate = new Label("Payment Date:");
		PaymentDateValue = new DateField();
		PaymentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(PaymentDate, 2,3);
		gridLayout.addComponent(PaymentDateValue, 3,3);
		
		Label RequestDate = new Label("Request Date:");
		requestDateValue = new Label();
		gridLayout.addComponent(RequestDate, 4,3);
		gridLayout.addComponent(requestDateValue, 5,3);
		
		Label LCNo = new Label("L/C No:");
		LCValue = new ComboBox();
		gridLayout.addComponent(LCNo, 0,4);
		gridLayout.addComponent(LCValue, 1,4);
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 2, 4);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-500 characters.", 0, 500, true));
		gridLayout.addComponent(detailValue, 3, 4,5,4);
		
		Label costDetail = new Label("Cost Detail:");
		gridLayout.addComponent(costDetail, 0,5);
		
		Button 	edit = new Button("Edit");
		gridLayout.addComponent(edit, 3,5);
		
		edit.addClickListener(e -> {
			AddContractPaymentDetailWindow addContractPaymentDetailWindow = new AddContractPaymentDetailWindow(context);
			addContractPaymentDetailWindow.initData(contract,PaymentDetailList);
			addContractPaymentDetailWindow.setWidth("1000");
			UI.getCurrent().addWindow(addContractPaymentDetailWindow);
		});
		
		
		mainLayout.addComponents(gridLayout);
		
		
		table = new Table();
		
		contractCostContainer = new BeanItemContainer<ContractPaymentDetail>(ContractPaymentDetail.class);
		table.setContainerDataSource(contractCostContainer);
		
		table.setColumnHeader("costType","Cost Type");
		table.setColumnHeader("date","Charge Time");
		table.setColumnHeader("amount","Total Amount");
		table.setColumnHeader("payamount","Pay Amount");
		table.setColumnHeader("currency","Currency");
		table.setColumnHeader("detail","Detail");
				
		table.addGeneratedColumn("costType", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
	    		return new Label(elementData.getContractCost().getCostType().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("date", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
		    	SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd"); 
	    		return new Label(sdf.format(elementData.getContractCost().getDate()));
		    }
		});
		
		table.addGeneratedColumn("amount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
	    		return new Label(elementData.getContractCost().getAmount().toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("payamount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
	    		return new Label(elementData.getAmount().toString());
		    	
		    }
		});
		
		
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
		    		return new Label(elementData.getCurrency().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("detail", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPaymentDetail elementData = (ContractPaymentDetail) itemId;
		    		return new Label(elementData.getContractCost().getDetail());
		    	
		    }
		});
		
		
		table.setVisibleColumns("costType","date","amount","payamount", "currency","detail");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);
		
		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		
		save.setWidth("100px");
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			if(contractPayment == null){
				contractPayment = new ContractPayment();
				contractPayment.setContract(contract);
				contractPayment.setRequestPaymentDate(new Date());
			}
			
			contractPayment.setPaymentRef(PaymentRefValue.getValue());
			contractPayment.setCounterparty((Company) CounterpartyValue.getValue());
			contractPayment.setRequester((User) OperationUserValue.getValue());
			contractPayment.setAmount(new Double(AmountValue.getValue()));
			contractPayment.setCurrency(currencyItem);
			contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());
			contractPayment.setBankAccount((BankAccount) AccountValue.getValue());
			contractPayment.setEstPaymentDate(estimatePaymentDateValue.getValue());
			contractPayment.setPaymentDate(PaymentDateValue.getValue());
			
			Item paymentStatus = new Item();
			paymentStatus.setId(35);
			contractPayment.setPaymentStatus(paymentStatus);
			
			contractPayment = contractPaymentService.save(contractPayment);
			
			//contractPaymentDetailService.deleteByPayment(contractPayment);
			
			List<ContractPaymentDetail> LcOldResourceMappingList = contractPaymentDetailService.findByPayment(contractPayment);
			
			for(ContractPaymentDetail lcresource :LcOldResourceMappingList){
				if(!PaymentDetailList.contains(lcresource)){
					contractPaymentDetailService.delete(lcresource);
				}
			}
			
			for(ContractPaymentDetail paymentDetail:PaymentDetailList){
				paymentDetail.setPayment(contractPayment);
				contractPaymentDetailService.save(paymentDetail);
			}
				
		    commitAfter();						
		});

		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			
			submit.setEnabled(false);
			
			if(contractPayment == null){
				contractPayment = new ContractPayment();
				contractPayment.setContract(contract);
				contractPayment.setRequestPaymentDate(new Date());
			}
			
			contractPayment.setPaymentRef(PaymentRefValue.getValue());
			contractPayment.setCounterparty((Company) CounterpartyValue.getValue());
			contractPayment.setRequester((User) OperationUserValue.getValue());
			contractPayment.setAmount(new Double(AmountValue.getValue() == null ? "0" : AmountValue.getValue()));
			contractPayment.setCurrency(currencyItem);
			contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());
			contractPayment.setBankAccount((BankAccount) AccountValue.getValue());
			contractPayment.setEstPaymentDate(estimatePaymentDateValue.getValue());
			contractPayment.setPaymentDate(PaymentDateValue.getValue());
			
			Item paymentStatus = new Item();
			paymentStatus.setId(36);
			contractPayment.setPaymentStatus(paymentStatus);
			
			contractPayment = contractPaymentService.save(contractPayment);
			
//			contractPaymentDetailService.deleteByPayment(contractPayment);
			
			List<ContractPaymentDetail> LcOldResourceMappingList = contractPaymentDetailService.findByPayment(contractPayment);
			
			for(ContractPaymentDetail lcresource :LcOldResourceMappingList){
				if(!PaymentDetailList.contains(lcresource)){
					contractPaymentDetailService.delete(lcresource);
				}
			}
			
			
			for(ContractPaymentDetail paymentDetail:PaymentDetailList){
				paymentDetail.setPayment(contractPayment);
				contractPaymentDetailService.save(paymentDetail);
				ContractCost contractCost = paymentDetail.getContractCost();
				contractCost.setRequestedAmount(contractCost.getRequestedAmount() + paymentDetail.getAmount());
				contractCostService.save(contractCost);
			}
				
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
		contractPayment = new ContractPayment();
		contractPayment.setContract(contract);
		PaymentDetailList = new Vector();
		List<Letterofcredit> LCValueList = lcResourceService.findLCByContract(contract);
		BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		LCValueContainer.addAll(LCValueList);
		LCValue.setContainerDataSource(LCValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");	
	}
	
	public void initEditData(ContractPayment contractPayment){
		this.contractPayment = contractPayment;
		this.contract = contractPayment.getContract();
		PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		contractCostContainer.removeAllItems();
		contractCostContainer.addAll(PaymentDetailList);
		Double amount = 0.0;
		for(ContractPaymentDetail paymentDetail:PaymentDetailList){
			CurrencyValue.setValue(paymentDetail.getCurrency().getName());
			currencyItem = paymentDetail.getCurrency();
			amount = amount + paymentDetail.getAmount();
		}
		AmountValue.setValue(amount.toString());
		table.setPageLength(table.getItemIds().size());
		
		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		CounterpartyValue.setValue(contractPayment.getCounterparty());
		OperationUserValue.setValue(contractPayment.getRequester());
		PaymentTermsValue.setValue(contractPayment.getPaymentTerm());
		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		if(contractPayment.getBankAccount()!=null){
			AccountValue.setValue(contractPayment.getBankAccount());
			BankValue.setValue(contractPayment.getBankAccount().getBank());
		}
		estimatePaymentDateValue.setValue(contractPayment.getEstPaymentDate());
		PaymentDateValue.setValue(contractPayment.getPaymentDate());
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd"); 
		requestDateValue.setValue(sdf.format(contractPayment.getRequestPaymentDate()));
		if(contractPayment.getDetail()!=null){
			detailValue.setValue(contractPayment.getDetail());
		}
		List<Letterofcredit> LCValueList = lcResourceService.findLCByContract(contract);
		BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		LCValueContainer.addAll(LCValueList);
		LCValue.setContainerDataSource(LCValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");	
		
	}
	
	public void initEditPaymentData(){
		contractCostContainer.removeAllItems();
		contractCostContainer.addAll(PaymentDetailList);
		Double amount = 0.0;
		for(ContractPaymentDetail paymentDetail:PaymentDetailList){
			CurrencyValue.setValue(paymentDetail.getCurrency().getName());
			currencyItem = paymentDetail.getCurrency();
			amount = amount + paymentDetail.getAmount();
		}
		AmountValue.setValue(amount.toString());
		table.setPageLength(table.getItemIds().size());
	}
	

    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractPaymentView().initDate(contract);
	}


	public BeanItemContainer<ContractPaymentDetail> getContractCostContainer() {
		return contractCostContainer;
	}


	public void setContractCostContainer(BeanItemContainer<ContractPaymentDetail> contractCostContainer) {
		this.contractCostContainer = contractCostContainer;
	}


	public List<ContractPaymentDetail> getPaymentDetailList() {
		return PaymentDetailList;
	}


	public void setPaymentDetailList(List<ContractPaymentDetail> paymentDetailList) {
		PaymentDetailList = paymentDetailList;
	}
		
	
}
