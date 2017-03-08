package com.bpt.activiti.view;

import java.text.SimpleDateFormat;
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
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.User;
import com.bpt.entity.UserMemeber;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.MainDetail.AddCommodityWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.UserMemeberItem;
import com.bpt.util.ObjectUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.DateRangeValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractApproveView extends CustomComponent {

	private GridLayout grid;

	private VerticalLayout mainInfoLayout;

	private ApplicationContext context;

	private Contract contract;

	private ContractService contractService;

	private ItemService itemService;

	private CompanyService companyService;

	private UserService userService;

	private PortService portService;

	private ContractresourceService contractresourceService;

	private ResourcePriceQPService resourcePriceQPService;

	private ContractresourcePriceService contractresourcePriceService;

	private ResourceComponentService resourceComponentService;

	private VerticalLayout commodityLayout;

	private HorizontalLayout operation;

	private Label refName;

	private Label role;

	private Label contractDate;

	private Label contractType;

	private Label incoterms;

	private Label counterparty;

	private Label scounterparty;

	private Label trader;

	private Label costCenter;

	private Label operationUser;

	private Label icounterparty;

	private Label broker;

	private Label counterpartyRef;

	private Label paymentTerm;

	private Label loadLocation;

	private Label unloadLocation;

	private Label ionumber;

	private Label loadDateStart;

	private Label loadDateEnd;

	private Label unloadDateEnd;

	private Label regardCounterparty;

	private Label paymentDueDate;

	private Button Edit;

	private Button templateBtn;

	// private Button Download;

	private Button Cancel;

	private Button ConSubmit;

	private Button Submit;

	private Button commAdd;

	private OptionGroup roleValue;

	private DateField contractDateValue;

	private ComboBox contractTypeValue;

	private ComboBox incotermsValue;

	private ComboBox CounterpartyValue;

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

	private ComboBox regardCounterpartyValue;
	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;

	private AddCommodityWindow addShipPartyWindow;

	// 2017-02-17 BE-45
	private UserMemeberService userMemeberService;

	private ComboBox TeamValue;
	private BeanItemContainer<UserMemeberItem> TeamContainer;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private UserMemeberService userMemberService;
	
	//主信息容器
	private ERPPanel mainInfoPanel;

	public ContractApproveView(@Autowired ApplicationContext context) {

		this.context = context;
		contract = new Contract();

		contractService = context.getBean(ContractService.class);

		itemService = context.getBean(ItemService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		resourcePriceQPService = context.getBean(ResourcePriceQPService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		companyService = context.getBean(CompanyService.class);

		userService = context.getBean(UserService.class);

		portService = context.getBean(PortService.class);

		userMemeberService = context.getBean(UserMemeberService.class);

		// setSizeFull();

		setCaption("Main");

		Panel panel = new Panel();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		// mainLayout.setWidth("100%");
		mainLayout.addStyleName("erp-box-block erp-p-15");

		// 主信息布局
		mainInfoLayout = new VerticalLayout();
		// 初始化页面布局用Label显示
		buildMainInfo();
		mainInfoLayout.setWidth("100%");
		mainInfoLayout.setSpacing(true);
		mainLayout.addComponent(mainInfoLayout);

		operation = new HorizontalLayout();

		mainLayout.addComponent(operation);

		operation.setWidth("100%");

		/*
		 * Edit = new Button("Edit"); Edit.addStyleName("erp-btn erp-primary");
		 * //operation.addComponent(Edit);
		 * //operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		 * 
		 * Edit.addClickListener(e -> { buildEditMainInfo(); });
		 */

		// 主信息布局
		commodityLayout = new VerticalLayout();
		commodityLayout.setWidth("100%");
		commodityLayout.setCaption("Commodity");
		commodityLayout.setSpacing(true);

		mainLayout.addComponent(commodityLayout);

		VerticalLayout footLayout = new VerticalLayout();
		footLayout.setWidth("100%");
		footLayout.setHeight("5%");

		//编辑主信息
		Edit = new Button("Edit Contract Detail");
		Edit.addStyleName("erp-btn erp-primary");
		//operation.addComponent(Edit);
		//operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
		mainInfoPanel.addHeaderComponents(Edit);

		//提交主信息
		ConSubmit = new Button("Submit Contract");
		ConSubmit.addStyleName("erp-btn erp-primary");
		//operation.addComponent(ConSubmit);
		//operation.setComponentAlignment(ConSubmit, Alignment.MIDDLE_CENTER);
		mainInfoPanel.addHeaderComponents(ConSubmit);
		
		Edit.addClickListener(e -> {
			buildEditMainInfo();
		});

		ConSubmit.addClickListener(e -> {
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("ContractConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contract.getId()).toString());

			ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(), variables);

			UI.getCurrent().getNavigator().navigateTo(ContractView.CONTRACT_VIEW);
			ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
		});

		//添加商品
		commAdd = new Button("Add Commodity");
		commAdd.addStyleName("erp-btn erp-primary");
		commAdd.addClickListener(e -> {
			addShipPartyWindow = new AddCommodityWindow(context);
			Contractresource resourceItem = new Contractresource();
			addShipPartyWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity((double) 0);
			resourceItem.setTolerancePlus(10.0);
			resourceItem.setToleranceMinus(10.0);
			addShipPartyWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addShipPartyWindow);
		});
		mainInfoPanel.addBottomComponents(commAdd,"left");

		//mainLayout.addComponent(commAdd);
		mainInfoPanel.addBottomComponents(commAdd, "left");
		
		mainLayout.addComponent(footLayout);
		mainLayout.setSizeFull();
		panel.setSizeFull();
		panel.setContent(mainLayout);

		setCompositionRoot(panel);
	}

	//编辑主信息
	private void buildEditMainInfo() {

		mainInfoLayout.removeAllComponents();

		//自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader("Main Detail");
		mainInfoLayout.addComponent(mainInfoPanel);
		
		//gridview
		GridLayout mainInfo  = new GridLayout(6, 8);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		//mainInfo.setCaption("Main Detail");

		//
		Label ContractReference = new Label("Contract Reference:");
		ContractReference.addStyleName("erp-form-label");
		refName = new Label(contract.getContractId());
		refName.addStyleName("erp-form-label");
		mainInfo.addComponent(ContractReference, 0,0);
		mainInfo.addComponent(refName, 1,0);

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
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(roleValue, 3, 0, 5, 0);

		roleValue.addValueChangeListener(e -> {
			try {
				roleValue.validate();
				Submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				roleValue.setValidationVisible(true);
				Submit.setEnabled(false);
			}
		});

		Label ContractDate = new Label("Contract Date:");
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		contractDateValue.setValue(contract.getContractDate());
		mainInfo.addComponent(ContractDate, 0, 1);
		mainInfo.addComponent(contractDateValue, 1, 1);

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
		mainInfo.addComponent(ContractType, 2, 1);
		mainInfo.addComponent(contractTypeValue, 3, 1);

		contractTypeValue.addValueChangeListener(e -> {
			try {
				contractTypeValue.validate();
				Submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				contractTypeValue.setValidationVisible(true);
				Submit.setEnabled(false);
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

		mainInfo.addComponent(INCOTERMS, 4, 1);
		mainInfo.addComponent(incotermsValue, 5, 1);

		incotermsValue.addValueChangeListener(e -> {
			try {
				incotermsValue.validate();
				Submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				incotermsValue.setValidationVisible(true);
				Submit.setEnabled(false);
			}
		});

		Label Counterparty = new Label("Counterparty:");
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		CounterpartyValue.setValue(contract.getCounterpartyId());
		mainInfo.addComponent(Counterparty, 0, 2);
		mainInfo.addComponent(CounterpartyValue, 1, 2);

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
		mainInfo.addComponent(Scounterparty, 2, 2);
		mainInfo.addComponent(SCounterpartyValue, 3, 2);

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
		mainInfo.addComponent(Icounterparty, 4, 2);
		mainInfo.addComponent(ICounterpartyValue, 5, 2);

		Label Trader = new Label("Trader:");
		Trader.addStyleName("erp-form-label");
		mainInfo.addComponent(Trader, 0,3);
		TraderValue = new ComboBox();
		TraderValue.addStyleName("erp-form-control");
		mainInfo.addComponent(TraderValue, 1, 3);
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");
		TraderValue.setValue(contract.getTraderId());

		Label CostCenter = new Label("Cost Center:");
		CostCenter.addStyleName("erp-form-label");
		mainInfo.addComponent(CostCenter, 2,3);
		TeamValue = new ComboBox();
		TeamValue.addStyleName("erp-form-control");
		mainInfo.addComponent(TeamValue, 3, 3);
		TeamValue.setRequired(true);
		TeamValue.setRequiredError("Cost Center can not be null.");
		List<CompanyTeam> costCenterList = userMemberService
				.findTeamByUser((User) VaadinSession.getCurrent().getAttribute(User.class.getName()));
		BeanItemContainer<CompanyTeam> costCenterContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		costCenterContainer.addAll(costCenterList);
		TeamValue.setContainerDataSource(costCenterContainer);
		TeamValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TeamValue.setItemCaptionPropertyId("name");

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

		UserMemeber item = userMemeberService.findByUserAndTeam(contract.getTraderId(), contract.getCostCenter());
		TeamValue.setValue(new UserMemeberItem(item));

		// TraderLayout.addComponents(TraderValue, TeamValue);
		// mainInfo.addComponent(TraderLayout, 1, 3, 3, 3);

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

				// TeamValue.setRequired(true);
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
		mainInfo.addComponent(OperationUser, 4, 3);
		mainInfo.addComponent(OperationUserValue, 5, 3);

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
		mainInfo.addComponent(Broker, 0, 4);
		mainInfo.addComponent(BrokerValue, 1, 4);

		Label CounterpartyRef = new Label("Counterparty Ref:");
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");
		if (contract.getCounterpartyRef() != null)
			CounterpartyRefValue.setValue(contract.getCounterpartyRef());
		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));
		mainInfo.addComponent(CounterpartyRef, 2, 4);
		mainInfo.addComponent(CounterpartyRefValue, 3, 4);

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
				Submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
				Submit.setEnabled(false);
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
		mainInfo.addComponent(PaymentTerms, 4, 4);
		mainInfo.addComponent(PaymentTermsValue, 5, 4);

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
		mainInfo.addComponent(LoadLocation, 0, 5);
		mainInfo.addComponent(LoadLocationValue, 1, 5);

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
		mainInfo.addComponent(UnloadLocation, 2, 5);
		mainInfo.addComponent(UnloadLocationValue, 3, 5);

		Label IONumber = new Label("IO Number:");
		IONumber.addStyleName("erp-form-label");
		IONumberValue = new TextField();
		IONumberValue.addStyleName("erp-form-label");
		IONumberValue.addValidator(new StringLengthValidator("The IO Number must be 0-50 characters.", 0, 50, true));
		IONumberValue.setValue(contract.getIoNumber());
		if (contract.getIoNumber() != null)
			mainInfo.addComponent(IONumber, 4, 5);
		mainInfo.addComponent(IONumberValue, 5, 5);

		IONumberValue.addValueChangeListener(e -> {
			try {
				IONumberValue.validate();
				Submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				IONumberValue.setValidationVisible(true);
				Submit.setEnabled(false);
			}
		});

		Calendar startCalendar = Calendar.getInstance();
		startCalendar.add(Calendar.YEAR, -2);

		Calendar endCalendar = Calendar.getInstance();
		endCalendar.add(Calendar.YEAR, 8);

		DateRangeValidator startValidator = new DateRangeValidator(
				"The Load Date Start is less than or equal to The Load Date End.", startCalendar.getTime(),
				endCalendar.getTime(), null);
		DateRangeValidator endValidator = new DateRangeValidator(
				"The Load Date End is greater than or equal to The Load Date Start.", startCalendar.getTime(),
				endCalendar.getTime(), null);

		if (contract.getLoadStartDate() != null && contract.getLoadEndDate() != null) {

			endValidator.setMinValue(contract.getLoadStartDate());

			if (contract.getLoadEndDate().compareTo(contract.getLoadStartDate()) > 0) {
				startValidator.setMaxValue(contract.getLoadEndDate());
			}
		} else {
			if (contract.getLoadStartDate() != null) {
				endValidator.setMinValue(contract.getLoadStartDate());
			}

			if (contract.getLoadEndDate() != null) {
				startValidator.setMaxValue(contract.getLoadEndDate());
			}
		}

		Label LoadDateStart = new Label("Load Date Start:");
		LoadDateStart.addStyleName("erp-form-label");
		LoadStartDateValue = new DateField();
		LoadStartDateValue.addStyleName("erp-form-control");
		LoadStartDateValue.addValidator(startValidator);
		LoadStartDateValue.setDateFormat("yyyy-MM-dd");
		LoadStartDateValue.setValue(contract.getLoadStartDate());
		mainInfo.addComponent(LoadDateStart, 0, 6);
		mainInfo.addComponent(LoadStartDateValue, 1, 6);

		Label LoadDateEnd = new Label("Load Date End:");
		LoadDateEnd.addStyleName("erp-form-label");
		LoadEndDateValue = new DateField();
		LoadEndDateValue.addStyleName("erp-form-control");
		LoadEndDateValue.addValidator(endValidator);
		LoadEndDateValue.setDateFormat("yyyy-MM-dd");
		LoadEndDateValue.setValue(contract.getLoadEndDate());
		mainInfo.addComponent(LoadDateEnd, 2, 6);
		mainInfo.addComponent(LoadEndDateValue, 3, 6);

		Label UnloadDateEnd = new Label("Unload Date End:");
		UnloadDateEnd.addStyleName("erp-form-label");
		UnloadEndDateValue = new DateField();
		UnloadEndDateValue.addStyleName("erp-form-control");
		UnloadEndDateValue.setDateFormat("yyyy-MM-dd");
		UnloadEndDateValue.setValue(contract.getLatestUnloadDate());
		mainInfo.addComponent(UnloadDateEnd, 4, 6);
		mainInfo.addComponent(UnloadEndDateValue, 5, 6);
		
		// 视为对手
		Label regardCounterparty = new Label("Regard as Counterparty:");
		Counterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		regardCounterpartyValue.setItemCaptionPropertyId("companyCode");
		regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());
		mainInfo.addComponent(regardCounterparty, 0, 7);
		mainInfo.addComponent(regardCounterpartyValue, 1, 7);

		// 最后付款日期
		Label paymentDueDate = new Label("paymentDueDate:");
		paymentDueDate.addStyleName("erp-form-label");
		mainInfo.addComponent(paymentDueDate, 2,7);
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("200px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addStyleName("erp-form-control");
		paymentDueDatePre.addItems("LD","CD","DD");
		paymentDueDatePre.setWidth("80px");

		String name = contract.getPaymentDueDate();
		String lastName = "";
		if (name != null) {
			String preName = name.substring(0, 2);
			if (preName.equals("LD")) {
				paymentDueDatePre.select("LD");
			} else if (preName.equals("CD")) {
				paymentDueDatePre.select("CD");
			} else if (preName.equals("DD")) {
				paymentDueDatePre.select("DD");
			}
			lastName = name.substring(2, name.length());
		}
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("90px");
		paymentDueDateTxt.setValue(lastName);
		paymentDueDateLayout.addComponents(paymentDueDatePre, paymentDueDateTxt);
		mainInfo.addComponent(paymentDueDateLayout, 3, 7);

		LoadStartDateValue.addValueChangeListener(e -> {
			try {
				LoadStartDateValue.validate();

				endValidator.setMinValue(LoadStartDateValue.getValue());
				// LoadEndDateValue.validate();

				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				LoadStartDateValue.setValidationVisible(true);
				// LoadEndDateValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});

		LoadEndDateValue.addValueChangeListener(e -> {
			try {
				LoadEndDateValue.validate();

				startValidator.setMaxValue(LoadEndDateValue.getValue());
				// LoadStartDateValue.validate();

				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				// LoadStartDateValue.setValidationVisible(true);
				LoadEndDateValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});

		//mainInfoLayout.addComponent(mainInfo);

		//删除所有自定义容器头部组件
		//operation.removeAllComponents();
		mainInfoPanel.removeAllHeaderComponents();

		//提交编辑
		Submit = new Button("Submit");
		Submit.addStyleName("erp-btn erp-dark");
		Submit.addClickListener(e -> {
			Submit.setEnabled(false);

			UpdateMainInfo();
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			
			//operation.removeAllComponents();
			mainInfoPanel.removeAllHeaderComponents();
			
			//operation.addComponent(Edit);
			mainInfoPanel.addHeaderComponents(Edit);
			
			//operation.addComponent(ConSubmit);
			mainInfoPanel.addHeaderComponents(Edit);
			
			//operation.setComponentAlignment(ConSubmit, Alignment.MIDDLE_CENTER);
			//operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
			
			//operation.addComponent(templateBtn);
			//operation.setComponentAlignment(templateBtn, Alignment.MIDDLE_LEFT);
			mainInfoPanel.addHeaderComponents(templateBtn);
			
		});

		//取消编辑
		Cancel = new Button("Cancel");
		Cancel.addStyleName("erp-btn erp-secondary");
		Cancel.addClickListener(e -> {
			mainInfoLayout.removeAllComponents();
			buildMainInfo();
			initDate(contract);
			
			//operation.removeAllComponents();
			mainInfoPanel.removeAllHeaderComponents();
			
			//operation.addComponent(Edit);
			mainInfoPanel.addHeaderComponents(Edit);
			
			//operation.addComponent(ConSubmit);
			mainInfoPanel.addHeaderComponents(ConSubmit);
			
			//operation.setComponentAlignment(Edit, Alignment.MIDDLE_LEFT);
			//operation.setComponentAlignment(ConSubmit, Alignment.MIDDLE_CENTER);
		});

		//operation.addComponent(Submit);
		mainInfoPanel.addHeaderComponents(Submit);
		//operation.addComponent(Cancel);
		mainInfoPanel.addHeaderComponents(Cancel);
		//operation.setComponentAlignment(Submit, Alignment.MIDDLE_LEFT);
		//operation.setComponentAlignment(Cancel, Alignment.MIDDLE_LEFT);

	}

	//更新主信息
	private void UpdateMainInfo() {

		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setShipCounterpartyId((Company) ICounterpartyValue.getValue());
		contract.setInvoiceCounterpartyId((Company) SCounterpartyValue.getValue());
		contract.setTraderId((User) TraderValue.getValue());
		contract.setOperationUserId((User) OperationUserValue.getValue());
		contract.setBroker((Company) BrokerValue.getValue());
		contract.setIncorterms((Item) incotermsValue.getValue());
		contract.setCounterpartyRef(CounterpartyRefValue.getValue());
		contract.setPaymentTermId((Item) PaymentTermsValue.getValue());
		contract.setLoadLocation((Port) LoadLocationValue.getValue());
		contract.setUnloadLocation((Port) UnloadLocationValue.getValue());
		contract.setIoNumber(IONumberValue.getValue());
		contract.setLoadStartDate(LoadStartDateValue.getValue());
		contract.setLoadEndDate(LoadEndDateValue.getValue());
		contract.setLatestUnloadDate(UnloadEndDateValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());

		// 2017-02-14 BE-30
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

		// 2017-02-14 BE-45
		if (TeamValue.getValue() != null) {
			UserMemeberItem item = (UserMemeberItem) TeamValue.getValue();

			contract.setCostCenter(item.getTeam());
		}

		contractService.save(contract);
	}

	// Label显示的页面
	private void buildMainInfo() {

		mainInfoLayout.removeAllComponents();

		//自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader("Main Detail");
		mainInfoLayout.addComponent(mainInfoPanel);
		
		//gridview
		GridLayout mainInfo = new GridLayout(6, 8);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		//mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);

		//
		Label ContractReference = new Label("Contract Reference:");
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractReference, 0,0);
		mainInfo.addComponent(refName, 1,0);

		Label Role = new Label("Role:");
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");
		mainInfo.addComponent(Role, 2,0);
		mainInfo.addComponent(role, 3,0);

		Label ContractDate = new Label("Contract Date:");
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractDate, 0,1);
		mainInfo.addComponent(contractDate, 1,1);

		Label ContractType = new Label("Contract Type:");
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractType, 2,1);
		mainInfo.addComponent(contractType, 3,1);

		Label INCOTERMS = new Label("INCOTERMS:");
		INCOTERMS.addStyleName("erp-control-label");
		incoterms = new Label();
		incoterms.addStyleName("erp-form-control");
		mainInfo.addComponent(INCOTERMS, 4,1);
		mainInfo.addComponent(incoterms, 5,1);

		Label Counterparty = new Label("Counterparty:");
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Counterparty, 0,2);
		mainInfo.addComponent(counterparty, 1,2);

		Label Scounterparty = new Label("Ship to Counterparty:");
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Scounterparty, 2,2);
		mainInfo.addComponent(scounterparty, 3,2);

		Label Icounterparty = new Label("Invoice to Counterparty:");
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Icounterparty, 4,2);
		mainInfo.addComponent(icounterparty, 5,2);

		Label Trader = new Label("Trader:");
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");
		mainInfo.addComponent(Trader, 0,3);
		mainInfo.addComponent(trader, 1,3);

		Label CostCenter = new Label("Cost Center:");
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");
		mainInfo.addComponent(CostCenter, 2,3);
		mainInfo.addComponent(costCenter, 3,3);

		Label OperationUser = new Label("Operation User:");
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Label();
		operationUser.addStyleName("erp-form-control");
		mainInfo.addComponent(OperationUser, 4,3);
		mainInfo.addComponent(operationUser, 5,3);

		Label Broker = new Label("Broker:");
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");
		mainInfo.addComponent(Broker, 0,4);
		mainInfo.addComponent(broker, 1,4);

		Label CounterpartyRef = new Label("Counterparty Ref:");
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");
		mainInfo.addComponent(CounterpartyRef, 2,4);
		mainInfo.addComponent(counterpartyRef, 3,4);

		Label PaymentTerms = new Label("Payment Terms:");
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentTerms, 4,4);
		mainInfo.addComponent(paymentTerm, 5,4);

		Label LoadLocation = new Label("Load Location:");
		LoadLocation.addStyleName("erp-control-label");
		loadLocation = new Label();
		loadLocation.addStyleName("erp-form-control");
		mainInfo.addComponent(LoadLocation, 0,5);
		mainInfo.addComponent(loadLocation, 1,5);

		Label UnloadLocation = new Label("Unload Location:");
		UnloadLocation.addStyleName("erp-control-label");
		unloadLocation = new Label();
		unloadLocation.addStyleName("erp-form-control");
		mainInfo.addComponent(UnloadLocation, 2,5);
		mainInfo.addComponent(unloadLocation, 3,5);

		Label IONumber = new Label("IO Number:");
		IONumber.addStyleName("erp-control-label");
		ionumber = new Label();
		ionumber.addStyleName("erp-form-control");
		mainInfo.addComponent(IONumber, 4,5);
		mainInfo.addComponent(ionumber, 5,5);

		Label LoadDateStart = new Label("Load Date Start:");
		LoadDateStart.addStyleName("erp-control-label");
		loadDateStart = new Label();
		loadDateStart.addStyleName("erp-form-control");
		mainInfo.addComponent(LoadDateStart, 0,6);
		mainInfo.addComponent(loadDateStart, 1,6);

		Label LoadDateEnd = new Label("Load Date End:");
		LoadDateEnd.addStyleName("erp-control-label");
		loadDateEnd = new Label();
		loadDateEnd.addStyleName("erp-form-control");
		mainInfo.addComponent(LoadDateEnd, 2,6);
		mainInfo.addComponent(loadDateEnd, 3,6);

		Label UnloadDateEnd = new Label("Unload Date End:");
		UnloadDateEnd.addStyleName("erp-control-label");
		unloadDateEnd = new Label();
		unloadDateEnd.addStyleName("erp-form-control");
		mainInfo.addComponent(UnloadDateEnd, 4,6);
		mainInfo.addComponent(unloadDateEnd, 5,6);

		Label RegardCounterparty = new Label("Regard as Counterparty:");
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(RegardCounterparty, 0,7);
		mainInfo.addComponent(regardCounterparty, 1,7);

		Label PaymentDueDate = new Label("paymentDueDate:");
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentDueDate, 2,7);
		mainInfo.addComponent(paymentDueDate, 3,7);

		//mainInfoLayout.addComponent(mainInfo);
	}

	// 初始化数据
	public void initDate(Contract contract) {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		this.contract = contract;

		refName.setValue(contract.getContractId());
		role.setValue(contract.getRoleId().getName());
		if (contract.getContractDate() != null)
			contractDate.setValue(sdf.format(contract.getContractDate()));
		if (contract.getContractTypeId() != null)
			contractType.setValue(contract.getContractTypeId().getName());
		if (contract.getIncorterms() != null)
			incoterms.setValue(contract.getIncorterms().getName());
		if (contract.getCounterpartyId() != null)
			counterparty.setValue(contract.getCounterpartyId().getCompanyCode());
		if (contract.getShipCounterpartyId() != null)
			scounterparty.setValue(contract.getShipCounterpartyId().getCompanyCode());
		if (contract.getInvoiceCounterpartyId() != null)
			icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());
		if (contract.getTraderId() != null)
			trader.setValue(contract.getTraderId().getUserid());
		if (contract.getCostCenter() != null)
			costCenter.setValue(contract.getCostCenter().getName());
		if (contract.getOperationUserId() != null)
			operationUser.setValue(contract.getOperationUserId().getUserid());
		if (contract.getBroker() != null)
			broker.setValue(contract.getBroker().getCompanyCode());
		counterpartyRef.setValue(contract.getCounterpartyRef());
		if (contract.getPaymentTermId() != null)
			paymentTerm.setValue(contract.getPaymentTermId().getName());
		if (contract.getLoadLocation() != null)
			loadLocation.setValue(contract.getLoadLocation().getName());
		if (contract.getUnloadLocation() != null)
			unloadLocation.setValue(contract.getUnloadLocation().getName());
		ionumber.setValue(contract.getIoNumber());
		loadDateStart.setValue(sdf.format(contract.getLoadStartDate()));
		loadDateEnd.setValue(sdf.format(contract.getLoadEndDate()));
		unloadDateEnd.setValue(sdf.format(contract.getLatestUnloadDate()));
		if (contract.getRegardCounterpartyId() != null) {
			regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyCode());
		}
		if (contract.getPaymentDueDate() != null) {
			paymentDueDate.setValue(contract.getPaymentDueDate());
		}

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
			Edit.setVisible(true);
			ConSubmit.setVisible(true);
			commAdd.setVisible(true);
		} else {
			Edit.setVisible(false);
			ConSubmit.setVisible(false);
			commAdd.setVisible(false);
		}

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				//自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				commodityInfoPanel.setHeader("Resource"+i+": "+resourceItem.getResourceRef());
				commodityLayout.addComponent(commodityInfoPanel);
				
				//gridview
				GridLayout commodityInfo = new GridLayout(4, 4);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				//commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				//commodityInfo.setCaption("Resource"+i+": "+resourceItem.getResourceRef());
				Label Commodity = new Label("Commodity:");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(resourceItem.getCommodity().getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0,0);
				commodityInfo.addComponent(CommodityValue, 1,0);

				Label Brand = new Label("Brand:");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(resourceItem.getCommodity().getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2,0);
				commodityInfo.addComponent(BrandValue, 3,0);

				Label Quantity = new Label("Quantity:");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(new Double(resourceItem.getQuantity()).toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+"+new Double(resourceItem.getTolerancePlus()).toString()+"%/-"+new Double(resourceItem.getToleranceMinus()).toString()+"%");
				Tolerance.addStyleName("erp-form-control");
				Label unit = new Label(resourceItem.getUint()==null?"":resourceItem.getUint().getName());
				unit.addStyleName("erp-form-control");
				commodityInfo.addComponent(Quantity, 0,1);
				commodityInfo.addComponent(QuantityValue, 1,1);
				commodityInfo.addComponent(Tolerance, 2,1);
				commodityInfo.addComponent(unit, 3,1);

				Label priceshortform = new Label("Price Short Form:");
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0,2);
				commodityInfo.addComponent(priceshortformValue, 1,2,3,2);

				Label priceformula = new Label("Price Detail:");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceformula, 0,3);
				commodityInfo.addComponent(priceformulaValue, 1,3);

				Label currency = new Label("Currency:");
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2,3);
				commodityInfo.addComponent(cuurencyValue, 3,3);

				//commodityLayout.addComponent(commodityInfo);
				//HorizontalLayout commoperation = new HorizontalLayout();
				//commodityLayout.addComponent(commoperation);
				//commoperation.setWidth("100%");

				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-primary");
				//commoperation.addComponent(commEdit);
				//commoperation.setComponentAlignment(commEdit, Alignment.MIDDLE_LEFT);
				commodityInfoPanel.addHeaderComponents(commEdit);
				// 子项的编辑按钮
				commEdit.addClickListener(e -> {
					addShipPartyWindow = new AddCommodityWindow(context);
					addShipPartyWindow.setWidth("1000");
					addShipPartyWindow.initData(resourceItem);
					UI.getCurrent().addWindow(addShipPartyWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-secondary");
				//commoperation.addComponent(commDel);
				//commoperation.setComponentAlignment(commDel, Alignment.MIDDLE_LEFT);
				commodityInfoPanel.addHeaderComponents(commDel);
				commDel.addClickListener(e -> {
					Double useAmount = contractresourceService
							.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
					if (useAmount != null) {
						Notification.show("This Resouce has been allocated, Cannot be delete!");
					} else {
						resourcePriceQPService.deleteByContractresource(resourceItem);
						resourceComponentService.deleteByContractresource(resourceItem);
						contractresourcePriceService.deleteByContractResource(resourceItem);
						contractresourceService.delete(resourceItem);
						if (resourceItem.getCounterpartyResource() != null) {
							Double CTuseAmount = contractresourceService
									.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
							if (CTuseAmount != null) {
								resourceItem.getCounterpartyResource()
										.setBalQty(resourceItem.getCounterpartyResource().getQuantity() - CTuseAmount);
							} else {
								resourceItem.getCounterpartyResource()
										.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
							}
							contractresourceService.save(resourceItem.getCounterpartyResource());
						}
						refreshCommodity();
					}
				});

				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
					commEdit.setVisible(true);
					commDel.setVisible(true);
				} else {
					commEdit.setVisible(false);
					commDel.setVisible(false);
				}

				i++;
			}
		}

		/*
		 * 测试下载案例
		 **/
		/*
		 * Map<String, String> map = new HashMap<String, String>();
		 * map.put("contractId", contract.getContractId()); map.put("roleId",
		 * contract.getRoleId().getName());
		 * 
		 * ExcelDownload excelDownload = context.getBean(ExcelDownload.class);
		 * excelDownload.init("contract.xlsx", map);
		 * 
		 * StreamResource resource = new StreamResource(excelDownload,
		 * "contract.xlsx"); FileDownloader xlsxDownloader = new
		 * FileDownloader(resource); xlsxDownloader.extend(Download);
		 */
	}

	public void refreshCommodity() {

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				//自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				commodityInfoPanel.setHeader("Resource"+i+": "+resourceItem.getResourceRef());
				commodityLayout.addComponent(commodityInfoPanel);
				
				//gridview
				GridLayout commodityInfo = new GridLayout(4, 4);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				//commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				//commodityInfo.setCaption("Resource"+i+": "+resourceItem.getResourceRef());
				Label Commodity = new Label("Commodity:");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(resourceItem.getCommodity().getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0,0);
				commodityInfo.addComponent(CommodityValue, 1,0);

				Label Brand = new Label("Brand:");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(resourceItem.getCommodity().getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2,0);
				commodityInfo.addComponent(BrandValue, 3,0);

				Label Quantity = new Label("Quantity:");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(new Double(resourceItem.getQuantity()).toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+"+new Double(resourceItem.getTolerancePlus()).toString()+"%/-"+new Double(resourceItem.getToleranceMinus()).toString()+"%");
				Tolerance.addStyleName("erp-form-control");
				Label unit = new Label(resourceItem.getUint()==null?"":resourceItem.getUint().getName());
				commodityInfo.addComponent(Quantity, 0,1);
				commodityInfo.addComponent(QuantityValue, 1,1);
				commodityInfo.addComponent(Tolerance, 2,1);
				commodityInfo.addComponent(unit, 3,1);

				Label priceshortform = new Label("Price Short Form:");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				commodityInfo.addComponent(priceshortform, 0, 2);
				commodityInfo.addComponent(priceshortformValue, 1, 2, 3, 2);

				Label priceformula = new Label("Price Formula:");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				commodityInfo.addComponent(priceformula, 0, 3);
				commodityInfo.addComponent(priceformulaValue, 1, 3);

				Label currency = new Label("Currency:");
				Label cuurencyValue = new Label(resourceItem.getCurrency().getName());
				commodityInfo.addComponent(currency, 2, 3);
				commodityInfo.addComponent(cuurencyValue, 3, 3);

				//commodityLayout.addComponent(commodityInfo);
				/*
				 * Table table = new Table();
				 * 
				 * table.setCaption("QP Detail");
				 * 
				 * BeanItemContainer<ResourcePriceQp> container;
				 * 
				 * container = new
				 * BeanItemContainer<ResourcePriceQp>(ResourcePriceQp.class);
				 * table.setContainerDataSource(container);
				 * 
				 * table.setColumnHeader("priceIndexName","Index Name");
				 * table.setColumnHeader("periodType","QP Type");
				 * table.setColumnHeader("referenceEvent","QP Event");
				 * table.setColumnHeader("dayBefore","Before Days");
				 * table.setColumnHeader("dayAfter","After Days");
				 * 
				 * table.addGeneratedColumn("priceIndexName", new
				 * ColumnGenerator() { // or instead of "Action" you can add ""
				 * 
				 * @Override public Object generateCell(final Table source,
				 * final Object itemId, Object columnId) { ResourcePriceQp
				 * elementData = (ResourcePriceQp) itemId; return new
				 * Label(elementData.getPriceIndexNameId().getComponentCode());
				 * } });
				 * 
				 * table.addGeneratedColumn("periodType", new ColumnGenerator()
				 * { // or instead of "Action" you can add ""
				 * 
				 * @Override public Object generateCell(final Table source,
				 * final Object itemId, Object columnId) { ResourcePriceQp
				 * elementData = (ResourcePriceQp) itemId; return new
				 * Label(elementData.getPeriodTypeId().getName()); } });
				 * 
				 * table.addGeneratedColumn("referenceEvent", new
				 * ColumnGenerator() { // or instead of "Action" you can add ""
				 * 
				 * @Override public Object generateCell(final Table source,
				 * final Object itemId, Object columnId) { ResourcePriceQp
				 * elementData = (ResourcePriceQp) itemId; return new
				 * Label(elementData.getReferenceEventId().getName()); } });
				 * 
				 * table.setVisibleColumns("priceIndexName","periodType",
				 * "referenceEvent","dayBefore","dayAfter");
				 * 
				 * container.addAll(resourcePriceQPService.
				 * findByContractresource(resourceItem));
				 * 
				 * table.setPageLength(table.getItemIds().size());
				 * 
				 * commodityLayout.addComponent(table);
				 */
				HorizontalLayout commoperation = new HorizontalLayout();
				commodityLayout.addComponent(commoperation);
				commoperation.setWidth("100%");

				Button commEdit = new Button("Edit");
				commoperation.addComponent(commEdit);
				commoperation.setComponentAlignment(commEdit, Alignment.MIDDLE_LEFT);

				commEdit.addClickListener(e -> {
					addShipPartyWindow = new AddCommodityWindow(context);
					addShipPartyWindow.initData(resourceItem);
					addShipPartyWindow.setWidth("1000");
					UI.getCurrent().addWindow(addShipPartyWindow);
				});

				Button commDel = new Button("Delete");
				commoperation.addComponent(commDel);
				commoperation.setComponentAlignment(commDel, Alignment.MIDDLE_LEFT);

				commDel.addClickListener(e -> {
					Double useAmount = contractresourceService
							.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
					if (useAmount != null) {
						Notification.show("This Resouce has been allocated, Cannot be delete!");
					} else {
						resourcePriceQPService.deleteByContractresource(resourceItem);
						resourceComponentService.deleteByContractresource(resourceItem);
						contractresourcePriceService.deleteByContractResource(resourceItem);
						contractresourceService.delete(resourceItem);
						if (resourceItem.getCounterpartyResource() != null) {
							Double CTuseAmount = contractresourceService
									.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
							if (CTuseAmount != null) {
								resourceItem.getCounterpartyResource()
										.setBalQty(resourceItem.getCounterpartyResource().getQuantity() - CTuseAmount);
							} else {
								resourceItem.getCounterpartyResource()
										.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
							}
							contractresourceService.save(resourceItem.getCounterpartyResource());
						}

						refreshCommodity();
					}
				});

				i++;
			}

		}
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
