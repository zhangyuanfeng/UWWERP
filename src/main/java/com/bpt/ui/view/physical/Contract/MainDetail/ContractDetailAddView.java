package com.bpt.ui.view.physical.Contract.MainDetail;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.DateRangeValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractDetailAddView.CONTRACT_ADD)
public class ContractDetailAddView extends CustomComponent implements BaseView {

	public final static String CONTRACT_ADD = "contractAdd";
	private VerticalLayout mainInfoLayout;
	
	private Contract contract;
	
	private ContractService contractService;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private UserService userService;
	
	private PortService portService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private VerticalLayout commodityLayout;
	
	private HorizontalLayout operation;
	
	private ComboBox paymentDueDatePre;
	
	private TextField paymentDueDateTxt;
	
	private Button Edit;
	
	private TextField ContractRefValue;
	
	private OptionGroup roleValue;
	
	private DateField contractDateValue;
	
	private ComboBox contractTypeValue;
	
	private ComboBox incotermsValue;
	
	private ComboBox CounterpartyValue;
	
	private ComboBox regardCounterpartyValue;
	
	private ComboBox ICounterpartyValue;
	
	private ComboBox SCounterpartyValue;
	
	private ComboBox TraderValue;
	
	private ComboBox OperationUserValue;
	
	private ComboBox BrokerValue;
	
	private TextField CounterpartyRefValue;
	
	private ComboBox PaymentTermsValue;
	
	private ComboBox LoadLocationValue;
	
	private ComboBox UnloadLocationValue;
	
	private TextField IONumberValue;
	
	private DateField LoadStartDateValue;
	
	private DateField LoadEndDateValue;
	
	private DateField UnloadEndDateValue;
	
	private AddCommodityWindow addShipPartyWindow;
	
	// 2017-02-17 BE-45
	private UserMemeberService userMemeberService;
	
	private ComboBox TeamValue;
	private BeanItemContainer<UserMemeberItem> TeamContainer;
	
	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	public ContractDetailAddView(@Autowired ApplicationContext context) {
		contract = new Contract();
		
		contractService = context.getBean(ContractService.class);
		
		itemService = context.getBean(ItemService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		userService = context.getBean(UserService.class);
		
		portService = context.getBean(PortService.class);
		
		userMemeberService = context.getBean(UserMemeberService.class);
		
		//setCaption("New Contract");
		
		//Panel panel = new Panel();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		// 主信息布局
		//mainInfoLayout = new VerticalLayout();
		//buildEditMainInfo();
		//mainInfoLayout.setWidth("100%");
		//mainInfoLayout.setSpacing(true);
		//mainLayout.addComponent(mainInfoLayout);
		
		ERPPanel panel = buildEditMainInfo();
		mainLayout.addComponent(panel);
		
		
		// 主信息布局
	   // commodityLayout = new VerticalLayout();
	   // commodityLayout.setWidth("100%");
	   // commodityLayout.setSpacing(true);
		//commodityLayout.setCaption("Commodity");
		//mainLayout.addComponent(commodityLayout);
		
		
		//operation = new HorizontalLayout();
		//operation.setWidth("100%");
		//保存按钮
		Edit = new Button("Save Contract");
		Edit.setIcon(FontAwesome.SAVE);
		Edit.addStyleName("erp-btn erp-primary");
		//operation.addComponent(Edit);
		//operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		panel.addHeaderComponents(Edit);
		
		Edit.addClickListener(e -> {
			UpdateMainInfo();
			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(contract);
		});	
		//mainLayout.addComponent(operation);
		
		//VerticalLayout footLayout = new VerticalLayout();
		//footLayout.setWidth("100%");
		//footLayout.setHeight("5%");
		//mainLayout.addComponent(footLayout);
		
		//panel.setSizeFull();
		//panel.setContent(mainLayout);
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private ERPPanel buildEditMainInfo() {
		
		//mainInfoLayout.removeAllComponents();
		
		//自定义面板
		ERPPanel panel = new ERPPanel();
		panel.setHeader("Main Detail");
		
		GridLayout mainInfo  = new GridLayout(6, 8);
		mainInfo.addStyleName("erp-form");
		panel.addBodyContent(mainInfo);	//添加grid
		//mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainInfo.setSizeFull();
		
		//mainInfo.setCaption("Main Detail");
		Label ContractReference = new Label("Contract Reference:");
		ContractReference.addStyleName("erp-form-label");
		ContractRefValue = new TextField();
		ContractRefValue.addStyleName("erp-form-control");
		ContractRefValue.setRequired(true);
		ContractRefValue.setRequiredError("Contract Reference can not be null.");
		ContractRefValue.addValidator(new StringLengthValidator("The Contract Reference must be 1-50 characters.", 1, 50, false));
		if(contract.getContractId()!=null){
			ContractRefValue.setValue(contract.getContractId());
		}else{
			ContractRefValue.setValue(contractService.findContractSequeue());
		}
		mainInfo.addComponent(ContractReference, 0,0);
		mainInfo.addComponent(ContractRefValue, 1,0);
		
		ContractRefValue.addValueChangeListener(e -> {
			try {
				ContractRefValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				ContractRefValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label Role = new Label("Role:");
		Role.addStyleName("erp-form-label");
		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.setRequired(true);
		roleValue.setRequiredError("Role can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setItemCaptionPropertyId("name");	
		roleValue.setValue(contract.getRoleId());
		roleValue.addStyleName("horizontal");
		mainInfo.addComponent(Role, 2,0);
		mainInfo.addComponent(roleValue, 3,0,5,0);
		
		roleValue.addValueChangeListener(e -> {
			try {
				roleValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				roleValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label ContractDate = new Label("Contract Date:");
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		contractDateValue.setValue(contract.getContractDate());
		mainInfo.addComponent(ContractDate, 0,1);
		mainInfo.addComponent(contractDateValue, 1,1);
		
		Label ContractType = new Label("Contract Type:");
		ContractType.addStyleName("erp-form-label");
		contractTypeValue = new ComboBox();
		contractTypeValue.addStyleName("erp-form-control");
		contractTypeValue.setRequired(true);
		contractTypeValue.setRequiredError("Contract Type can not be null.");
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_CONTRACT_TYPE);
		List<Item> contractTypeList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> contractTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");	
		contractTypeValue.setValue(contract.getContractTypeId());
		mainInfo.addComponent(ContractType, 2,1);
		mainInfo.addComponent(contractTypeValue, 3,1);
		
		contractTypeValue.addValueChangeListener(e -> {
			try {
				contractTypeValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				contractTypeValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label INCOTERMS = new Label("INCOTERMS:");
		INCOTERMS.addStyleName("erp-form-label");
		incotermsValue = new ComboBox();
		incotermsValue.addStyleName("erp-form-control");
		incotermsValue.setRequired(true);
		incotermsValue.setRequiredError("INCOTERMS can not be null.");
		ItemGroup incotermsGroup = new ItemGroup();
		incotermsGroup.setId(ItemConstants.GROUP_INCORTERM_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsGroup);
		BeanItemContainer<Item> incotermsValueContainer = new BeanItemContainer<Item>(Item.class);
		incotermsValueContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsValueContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");	
		incotermsValue.setValue(contract.getIncorterms());
		mainInfo.addComponent(INCOTERMS, 4,1);
		mainInfo.addComponent(incotermsValue, 5,1);	
		
		incotermsValue.addValueChangeListener(e -> {
			try {
				incotermsValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				incotermsValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label Counterparty = new Label("Counterparty:");
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		//List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		List<Company> CounterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");	
		CounterpartyValue.setValue(contract.getCounterpartyId());
		mainInfo.addComponent(Counterparty, 0,2);
		mainInfo.addComponent(CounterpartyValue, 1,2);
		
		Label Scounterparty = new Label("Ship to Counterparty:");
		Scounterparty.addStyleName("erp-form-label");
		SCounterpartyValue = new ComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		List<Company> SCounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(SCounterpartyValueList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);
		SCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		SCounterpartyValue.setItemCaptionPropertyId("companyCode");	
		SCounterpartyValue.setValue(contract.getShipCounterpartyId());
		mainInfo.addComponent(Scounterparty, 2,2);
		mainInfo.addComponent(SCounterpartyValue, 3,2);
		
		Label Icounterparty = new Label("Invoice to Counterparty:");
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		List<Company> ICounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(ICounterpartyValueList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);
		ICounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ICounterpartyValue.setItemCaptionPropertyId("companyCode");	
		ICounterpartyValue.setValue(contract.getInvoiceCounterpartyId());
		mainInfo.addComponent(Icounterparty, 4,2);
		mainInfo.addComponent(ICounterpartyValue, 5,2);
		
		Label Trader = new Label("Trader:");
		mainInfo.addComponent(Trader, 0,3);
		Trader.addStyleName("erp-form-label");
		
		HorizontalLayout TraderLayout = new HorizontalLayout();
		
		TraderValue = new ComboBox();
		mainInfo.addComponent(TraderValue, 1,3);
		TraderValue.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");	
		TraderValue.setValue(contract.getTraderId());
		
		Label CostCenter = new Label("Cost Center:");
		mainInfo.addComponent(CostCenter, 2,3);
		CostCenter.addStyleName("erp-form-label");
		
		TeamValue = new ComboBox();
		mainInfo.addComponent(TeamValue, 3,3);
		TeamValue.setRequiredError("Team can not be null.");
		TeamValue.addStyleName("erp-form-control");
//		TeamValue.setWidth("350px");
		
		List<UserMemeber> teams = userMemeberService.findByUser(contract.getTraderId());
		List<UserMemeberItem> items = new ArrayList<UserMemeberItem>();
		
		if (!ObjectUtils.isEmpty(teams)) {
			for (UserMemeber tmp : teams) {
				items.add(new UserMemeberItem(tmp));
			}
		}
		
		TeamContainer = new BeanItemContainer<UserMemeberItem>(UserMemeberItem.class);
		TeamContainer.addAll(items);
		
		TeamValue.setContainerDataSource(TeamContainer);
		TeamValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TeamValue.setItemCaptionPropertyId("desc");	
		
//		TraderLayout.addComponents(TraderValue, TeamValue);
//		mainInfo.addComponent(TraderLayout, 1, 3, 3, 3);
		
		TraderValue.addValueChangeListener(e -> {
			TeamContainer.removeAllItems();
			
			if (e.getProperty().getValue() == null) {
				TeamValue.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();
				
				List<UserMemeber> teamList = userMemeberService.findByUser(user);
				
				List<UserMemeberItem> itemList = new ArrayList<UserMemeberItem>();
				
				if (!ObjectUtils.isEmpty(teamList)) {
					for (UserMemeber tmp : teamList) {
						itemList.add(new UserMemeberItem(tmp));
					}
				}
				
				TeamContainer.addAll(itemList);
				
//				TeamValue.setRequired(true);
			}
		});
		
		TeamValue.addValueChangeListener(e -> {
			try {
				if (TeamValue.isRequired()) {
					TeamValue.validate();
					Edit.setEnabled(true);
				}
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				TeamValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label OperationUser = new Label("Operation User:");
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.addStyleName("erp-form-control");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");	
		OperationUserValue.setValue(contract.getOperationUserId());
		mainInfo.addComponent(OperationUser, 4,3);
		mainInfo.addComponent(OperationUserValue, 5,3);
		
		Label Broker = new Label("Broker:");
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);
		BrokerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BrokerValue.setItemCaptionPropertyId("companyCode");	
		BrokerValue.setValue(contract.getBroker());
		mainInfo.addComponent(Broker, 0,4);
		mainInfo.addComponent(BrokerValue, 1,4);
		
		Label CounterpartyRef = new Label("Counterparty Ref:");
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");
		CounterpartyRefValue.setValue(contract.getCounterpartyRef());
		CounterpartyRefValue.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));
		mainInfo.addComponent(CounterpartyRef, 2,4);
		mainInfo.addComponent(CounterpartyRefValue, 3,4);
		
		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Label PaymentTerms = new Label("Payment Terms:");
		PaymentTerms.addStyleName("erp-form-label");
		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");	
		PaymentTermsValue.setValue(contract.getPaymentTermId());
		mainInfo.addComponent(PaymentTerms, 4,4);
		mainInfo.addComponent(PaymentTermsValue, 5,4);
		
		Label LoadLocation = new Label("Load Location:");
		LoadLocation.addStyleName("erp-form-label");
		LoadLocationValue = new ComboBox();
		LoadLocationValue.addStyleName("erp-form-control");
		List<Port> LoadLocationValueList = portService.findAll();
		BeanItemContainer<Port> LoadLocationValueContainer = new BeanItemContainer<Port>(Port.class);
		LoadLocationValueContainer.addAll(LoadLocationValueList);
		LoadLocationValue.setContainerDataSource(LoadLocationValueContainer);
		LoadLocationValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LoadLocationValue.setItemCaptionPropertyId("name");	
		LoadLocationValue.setValue(contract.getLoadLocation());
		mainInfo.addComponent(LoadLocation, 0,5);
		mainInfo.addComponent(LoadLocationValue, 1,5);
		
		Label UnloadLocation = new Label("Unload Location:");
		UnloadLocation.addStyleName("erp-form-label");
		UnloadLocationValue = new ComboBox();
		UnloadLocationValue.addStyleName("erp-form-control");
		List<Port> UnloadLocationValueList = portService.findAll();
		BeanItemContainer<Port> UnloadLocationValueContainer = new BeanItemContainer<Port>(Port.class);
		UnloadLocationValueContainer.addAll(UnloadLocationValueList);
		UnloadLocationValue.setContainerDataSource(UnloadLocationValueContainer);
		UnloadLocationValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		UnloadLocationValue.setItemCaptionPropertyId("name");	
		UnloadLocationValue.setValue(contract.getUnloadLocation());
		mainInfo.addComponent(UnloadLocation, 2,5);
		mainInfo.addComponent(UnloadLocationValue, 3,5);
		
		Label IONumber = new Label("IO Number:");
		IONumber.addStyleName("erp-form-label");
		IONumberValue = new TextField();
		IONumberValue.addStyleName("erp-form-control");
		IONumberValue.addValidator(new StringLengthValidator("The IO Number must be 0-50 characters.", 0, 50, true));
		if(contract.getIoNumber()!=null)
			IONumberValue.setValue(contract.getIoNumber());
		mainInfo.addComponent(IONumber, 4,5);
		mainInfo.addComponent(IONumberValue, 5,5);
		
		IONumberValue.addValueChangeListener(e -> {
			try {
				IONumberValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				IONumberValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		Calendar startCalendar = Calendar.getInstance();
		startCalendar.add(Calendar.YEAR, -2);
		
		Calendar endCalendar = Calendar.getInstance();
		endCalendar.add(Calendar.YEAR, 8);
		
		DateRangeValidator startValidator = new DateRangeValidator("The Load Date Start is less than or equal to The Load Date End.", startCalendar.getTime(), endCalendar.getTime(), null);
		DateRangeValidator endValidator = new DateRangeValidator("The Load Date End is greater than or equal to The Load Date Start.", startCalendar.getTime(), endCalendar.getTime(), null);
		
		Label LoadDateStart = new Label("Load Date Start:");
		LoadDateStart.addStyleName("erp-form-label");
		LoadStartDateValue = new DateField();
		LoadStartDateValue.addStyleName("erp-form-control");
		LoadStartDateValue.addValidator(startValidator);
		LoadStartDateValue.setDateFormat("yyyy-MM-dd");
		LoadStartDateValue.setValue(contract.getLoadStartDate());
		mainInfo.addComponent(LoadDateStart, 0,6);
		mainInfo.addComponent(LoadStartDateValue, 1,6);
		
		Label LoadDateEnd = new Label("Load Date End:");
		LoadDateEnd.addStyleName("erp-form-label");
		LoadEndDateValue = new DateField();
		LoadEndDateValue.addStyleName("erp-form-control");
		LoadEndDateValue.addValidator(endValidator);
		LoadEndDateValue.setDateFormat("yyyy-MM-dd");
		LoadEndDateValue.setValue(contract.getLoadEndDate());
		mainInfo.addComponent(LoadDateEnd, 2,6);
		mainInfo.addComponent(LoadEndDateValue, 3,6);
		
		Label UnloadDateEnd = new Label("Unload Date End:");
		UnloadDateEnd.addStyleName("erp-form-label");
		UnloadEndDateValue = new DateField();
		UnloadEndDateValue.addStyleName("erp-form-control");
		UnloadEndDateValue.setDateFormat("yyyy-MM-dd");
		UnloadEndDateValue.setValue(contract.getLatestUnloadDate());
		mainInfo.addComponent(UnloadDateEnd, 4,6);
		mainInfo.addComponent(UnloadEndDateValue, 5,6);
		
	    // 视为对手
		Label regardCounterparty = new Label("Regard as Counterparty:");
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		regardCounterpartyValue.setItemCaptionPropertyId("companyCode");	
		regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());
		mainInfo.addComponent(regardCounterparty, 0,7);
		mainInfo.addComponent(regardCounterpartyValue, 1,7);
		// 最后付款日期
		Label paymentDueDate = new Label("paymentDueDate:");
		mainInfo.addComponent(paymentDueDate, 2,7);
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("200px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.setWidth("80px");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDatePre.addItems("LD","CD","DD");
		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("90px");
		paymentDueDateLayout.addComponents(paymentDueDatePre,paymentDueDateTxt);
		mainInfo.addComponent(paymentDueDateLayout, 3,7);
		
		
		LoadStartDateValue.addValueChangeListener(e -> {
			try {
				LoadStartDateValue.validate();
				Edit.setEnabled(true);
				
				endValidator.setMinValue(LoadStartDateValue.getValue());
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				LoadStartDateValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		LoadEndDateValue.addValueChangeListener(e -> {
			try {
				LoadEndDateValue.validate();
				Edit.setEnabled(true);
				
				startValidator.setMaxValue(LoadEndDateValue.getValue());
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				LoadEndDateValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});
		
		//mainInfoLayout.addComponent(mainInfo);
		return panel;
	}

	private void UpdateMainInfo() {
		
		contract.setContractId(ContractRefValue.getValue());
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setShipCounterpartyId((Company) ICounterpartyValue.getValue());
		contract.setInvoiceCounterpartyId((Company) SCounterpartyValue.getValue());
		contract.setTraderId((User) TraderValue.getValue());
		contract.setOperationUserId((User) OperationUserValue.getValue());
		contract.setIncorterms((Item)incotermsValue.getValue());
		contract.setBroker((Company) BrokerValue.getValue());
		contract.setCounterpartyRef(CounterpartyRefValue.getValue());
		contract.setPaymentTermId((Item) PaymentTermsValue.getValue());
		contract.setLoadLocation((Port) LoadLocationValue.getValue());
		contract.setUnloadLocation((Port) UnloadLocationValue.getValue());
		contract.setIoNumber(IONumberValue.getValue());
		contract.setLoadStartDate(LoadStartDateValue.getValue());
		contract.setLoadEndDate(LoadEndDateValue.getValue());
		contract.setLatestUnloadDate(UnloadEndDateValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setPaymentDueDate(paymentDueDatePre.getValue()+paymentDueDateTxt.getValue());
		//contract.setContractId(contractService.findContractSequeue());
		
		// 2017-02-14 BE-30
		contract.setCreateBy(getCurrentUser());
		contract.setCreateTime(new Date());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		
		// 2017-02-14 BE-45
		if (TeamValue.getValue() != null) {
			UserMemeberItem item = (UserMemeberItem) TeamValue.getValue();
			
			contract.setCostCenter(item.getTeam());
		}
        
		contract = contractService.save(contract);
		
		ContractShipmentEvent createEvent = new ContractShipmentEvent();
		createEvent.setContract(contract);
		Item createItem = new Item();
		createItem.setId(ItemConstants.ITEM_CONTRACT);
		createEvent.setEventId(createItem);
		createEvent.setEventName("Contract Create");
		createEvent.setEventTime(new Date());
		createEvent.setParamenterUpdateNeed(1);
		contractShipmentEventService.save(createEvent,null);
		
		/*
		ContractShipmentEvent loadEvent = new ContractShipmentEvent();
		loadEvent.setContract(contract);
		Item loadItem = new Item();
		loadItem.setId(ItemConstants.ITEM_LOAD);
		loadEvent.setEventId(loadItem);
		loadEvent.setEventName("Load");
		loadEvent.setEventTime(LoadEndDateValue.getValue());
		loadEvent.setParamenterUpdateNeed(1);
		loadEvent.setLocation(((Port) LoadLocationValue.getValue()).getPlace());
		
		contractShipmentEventService.save(loadEvent,null);
		
		ContractShipmentEvent unloadEvent = new ContractShipmentEvent();
		loadEvent.setContract(contract);
		Item unloadItem = new Item();
		unloadItem.setId(ItemConstants.ITEM_UNLOAD);
		unloadEvent.setEventId(unloadItem);
		unloadEvent.setEventName("Unload");
		unloadEvent.setEventTime(UnloadEndDateValue.getValue());
		unloadEvent.setParamenterUpdateNeed(1);
		unloadEvent.setLocation(((Port) UnloadLocationValue.getValue()).getPlace());
		
		contractShipmentEventService.save(unloadEvent,null);	

		ProcessDefinition processDefintition = 	repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey("SaveDraft").latestVersion().singleResult();

		Map<String,String> variables = new HashMap<String,String>();
		variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
		variables.put("eventType", "Contract");
		variables.put("eventAction", "Submit");
		variables.put("eventUser", getCurrentUser().getUserid());
		variables.put("eventId", new Integer(contract.getId()).toString());

		ProcessInstance processInstance =  formService.submitStartFormData(processDefintition.getId(), variables);
		*/
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public AddCommodityWindow getAddShipPartyWindow() {
		return addShipPartyWindow;
	}

	public void setAddShipPartyWindow(AddCommodityWindow addShipPartyWindow) {
		this.addShipPartyWindow = addShipPartyWindow;
	}

	@Override
	public void enter(ViewChangeEvent event) {
//		contract = new Contract();
//		buildEditMainInfo();
//		Edit.addClickListener(e -> {
//			Edit.setEnabled(false);
//			
//			UpdateMainInfo();
//			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
//			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
//			view.initData(contract);
//		});
	}

	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }

	@Override
	public String getPathName() {
		return "Add Contract";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.PLUS;
	}

	@Override
	public String getViewName() {
		return CONTRACT_ADD;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}
}
