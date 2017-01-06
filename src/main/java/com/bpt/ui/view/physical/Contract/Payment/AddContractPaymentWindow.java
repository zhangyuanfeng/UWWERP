package com.bpt.ui.view.physical.Contract.Payment;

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
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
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
public class AddContractPaymentWindow extends Window {

	private ComboBox costTypeValue;
	private ComboBox counterpartyValue;
	private DateField costDateValue;
	private TextField amountValue;
	private ComboBox currencyValue ;
	private TextField detailValue;
	private Button submit;
	
	private TextField PaymentRefValue;	
	private ComboBox CounterpartyValue;
	private ComboBox OperationUserValue;
	private TextField AmountValue;
	private TextField CurrencyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox BankValue;
	private ComboBox AccountValue;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private UserService userService;
	
	private ContractCostService contractCostService;
	
	private BankAccountService bankAccountService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Contract contract;
	
	private ContractCost contractCost;
	
	public AddContractPaymentWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		itemService = context.getBean(ItemService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		userService = context.getBean(UserService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		bankAccountService = context.getBean(BankAccountService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label PaymentRef = new Label("Payment Ref");
		gridLayout.addComponent(PaymentRef, 0, 0);
		
		PaymentRefValue = new TextField();
		gridLayout.addComponent(PaymentRefValue, 1, 0);
		
		Label CounterParty = new Label("Counter Party");
		gridLayout.addComponent(PaymentRef, 2, 0);
		
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");	
		CounterpartyValue.setValue(contract.getCounterpartyId());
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
		OperationUserValue.setValue(contract.getOperationUserId());
		gridLayout.addComponent(OperationUserValue, 5,0);
		

		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.setEnabled(false);
		gridLayout.addComponent(AmountValue, 1, 1);	
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new TextField();
		CurrencyValue.setEnabled(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);	
		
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
		PaymentTermsValue.setValue(contract.getPaymentTermId());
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
			BankValue.setValue(contract.getPaymentTermId());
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
			AccountValue.setValue(contract.getPaymentTermId());
		});
		
		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 5);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		gridLayout.addComponent(detailValue, 1, 5);
		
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
	}
	

    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractCostView().initDate(contract);
	}
		
}
