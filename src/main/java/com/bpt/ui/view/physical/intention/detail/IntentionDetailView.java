package com.bpt.ui.view.physical.intention.detail;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.impl.persistence.entity.HistoricActivityInstanceEntity;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.User;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.constant.ItemConstants;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.util.ERPPanel;
import com.bpt.util.ObjectUtils;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.DateRangeValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;


@Component
@UIScope
@SuppressWarnings("serial")
public class IntentionDetailView extends CustomComponent{

	private ApplicationContext context;
	private Contract contract;
	private ContractService contractService;	
	private ItemService itemService;	
	private CompanyService companyService;	
	private ContractresourceService contractresourceService;
	private UserService userService;	
	private PortService portService;	
	private ResourceComponentService resourceComponentService;;
	private ContractresourcePriceService contractresourcePriceService;
	private TextField  intentionRef;
	private OptionGroup roleValue;
	private ComboBox counterpartyBox;
    private ComboBox  incotermsBox;	
    private ComboBox traderBox;
    private ComboBox operationUserBox;
    private ComboBox brokerBox;
    private ComboBox loadLocationBox;
    private ComboBox unloadLocationBox;
    private DateField loadStartDateValue;
    private DateField loadEndDateValue;
    private DateField unloadEndDateValue;
    private ComboBox contractTypeValue;  
    private VerticalLayout mainLayout;
    private Button editBtn;
    private ComboBox costCenterBox;
    private ComboBox regardCounterpartyValue;
    private ComboBox paymentDueDatePre;
    private TextField paymentDueDateTxt;
    
    private Label intentionRefLabel;
    private Label roleLLabel;
    private Label counterpartyLLabel;
    private Label incotermsLLabel;
    private Label traderLLabel;
    private Label operationUserLLabel;
    private Label brokerLLabel;
    private Label loadLocationLLabel;
    private Label unloadLocationLLabel;
    private Label loadStartDateLLabel;
    private Label loadEndDateLLabel;
    private Label unloadEndDateLLabel;
    private Label contractTypeLLabel;
    private Label statusValueLabel;
    private Label costCenterLabel;
    private Label paymentDueDate;
    private Label regardCounterparty;
    
    private Button submitBtn;
    private Button postBtn;
    private Button cancelBtn;
    private Button deleteBtn;
    private HorizontalLayout commodityLayout;
    private GridLayout infoGrid;
    
    private AddIntentionCommodityWindow addIntentionCommodityWindow;
    
    // 2017-02-15 BE-40
    private ContractShipmentEventService contractShipmentEventService;
    private ContractStatusService contractStatusService;
    
	private CommodityTypicalValueService commodityTypicalValueService;
	
	private PriceComponentService priceComponentService;
    
    private HorizontalLayout actionLayout;
   
    private Button generateBtn;
    
    private Button commAdd;
    
	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private UserMemeberService userMemberService;
	
	//意向容器
	private ERPPanel infoPanel;
	
	public IntentionDetailView(@Autowired ApplicationContext context){
		this.context=context;
		itemService=context.getBean(ItemService.class);
		companyService=context.getBean(CompanyService.class);
		userService=context.getBean(UserService.class);
		portService=context.getBean(PortService.class);
		contractService=context.getBean(ContractService.class);
		contractresourceService=context.getBean(ContractresourceService.class);
		resourceComponentService=context.getBean(ResourceComponentService.class);
		contractresourcePriceService=context.getBean(ContractresourcePriceService.class);
		// 2017-02-15 BE-40
		contractShipmentEventService=context.getBean(ContractShipmentEventService.class);
		contractStatusService=context.getBean(ContractStatusService.class);
		
		priceComponentService = context.getBean(PriceComponentService.class);
		
		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);
		initUI();

	}


	public void initUI(){
		setSizeFull();
		//setCaption("Intention");
		//Panel panel=new Panel();
		//panel.setSizeFull();
		//setCompositionRoot(panel);

		//水平主布局
		mainLayout=new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		//panel.setContent(mainLayout);
		setCompositionRoot(mainLayout);
		
		/*----------------------------意向详情----------------------------------------*/
		//容器
		infoPanel = new ERPPanel();
		infoPanel.setWidth("");
		infoPanel.setHeader("Intention Detail");
		mainLayout.addComponent(infoPanel);
		//gridview
		infoGrid=new GridLayout(6,6);
		infoGrid.addStyleName("erp-form-view");
		//infoGrid.setCaption("Intention Detail");
		//infoGrid.setSizeFull();
		infoGrid.setSizeUndefined();
		infoPanel.addBodyContent(infoGrid);

		
		/*----------------------------商品详情----------------------------------------*/
		//容器
		//ERPPanel commodityPanel = new ERPPanel();
		//commodityPanel.setWidth("");
		//commodityPanel.setHeader("Commodity");
		//mainLayout.addComponent(commodityPanel);
		
		//布局
		commodityLayout = new HorizontalLayout();
		commodityLayout.addStyleName("erp-scrollable-x");
		commodityLayout.setWidth("100%");
		//commodityLayout.setCaption("Commodity");
		mainLayout.addComponent(commodityLayout);
		//commodityPanel.addBodyContent(commodityLayout);	

		/*--------------------------------------------------------------------*/
		actionLayout = new HorizontalLayout();
		//actionLayout.setWidth("30%");
		//mainLayout.addComponent(actionLayout);	

		
		//actionLayout.removeAllComponents();
		editBtn =new Button("Edit");
		editBtn.addStyleName("erp-btn erp-dark");
		//editBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		postBtn =new Button("Post");
		postBtn.addStyleName("erp-btn erp-dark");
		//postBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		generateBtn = new Button("Generate Contract");
		generateBtn.addStyleName("erp-btn erp-dark");
		//generateBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		deleteBtn = new Button("Delete");
		deleteBtn.addStyleName("erp-btn erp-dark");
		//deleteBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		editBtn.addClickListener(e->{
			editInfo();
			buildEditBtn();
			updateData();
		});

		postBtn.addClickListener(e->{
			ProcessDefinition processDefintition = 	repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("IntentionConfirm").latestVersion().singleResult();

			Map<String,String> variables = new HashMap<String,String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contract.getId()).toString());

			ProcessInstance processInstance =  formService.submitStartFormData(processDefintition.getId(), variables);
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

		deleteBtn.addClickListener(e->{
			ProcessDefinition processDefintition = 	repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("IntentionConfirm").latestVersion().singleResult();

			Map<String,String> variables = new HashMap<String,String>();
			variables.put("costCenter", "R");
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Cancel");
			variables.put("eventId", new Integer(contract.getId()).toString());

			ProcessInstance processInstance =  formService.submitStartFormData(processDefintition.getId(), variables);

			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

		// 2017-02-15 BE-40
		generateBtn.addClickListener(e->{
			Contract newContract = UpdateMainInfo();
			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(newContract);
		});

		//actionLayout.removeAllComponents();
		infoPanel.removeAllHeaderComponents();
		submitBtn =new Button("Submit");
		submitBtn.addStyleName("erp-btn erp-dark");
		//submitBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		cancelBtn=new Button("Cancel");
		cancelBtn.addStyleName("erp-btn erp-dark");
		//cancelBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);

		submitBtn.addClickListener(e->{
		    
			submit();
			buildInfo();
			buildBtn();
			refreshDate();
		});

		cancelBtn.addClickListener(e->{
			buildInfo();
			buildBtn();
			refreshDate();
		});

		commAdd = new Button("Add Commodity");
		commAdd.addStyleName("erp-btn erp-dark");
		//commAdd.addStyleName(ValoTheme.BUTTON_PRIMARY);


		commAdd.addClickListener(e -> {
			addIntentionCommodityWindow = new AddIntentionCommodityWindow(context);
			Contractresource resourceItem = new Contractresource();
			addIntentionCommodityWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity((double) 0);
			resourceItem.setTolerancePlus(10.0);
			resourceItem.setToleranceMinus(10.0);
			addIntentionCommodityWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addIntentionCommodityWindow);
			//刷新
			refreshCommodity();
		});

		//mainLayout.addComponent(commAdd);
		infoPanel.addFooterCompents(commAdd,"left");

	}

	//编辑界面的创建
	public void editInfo(){
		infoGrid.removeAllComponents();
		//意向号
		Label ContractReference = new Label("Intention Reference:");
		ContractReference.addStyleName("erp-form-label");
		infoGrid.addComponent(ContractReference, 0, 0);		
		intentionRef=new TextField();
		intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);

		//合同角色
		Label roleLabel = new Label("Role:");
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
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
		roleValue.addStyleName("horizontal");
		infoGrid.addComponent(roleValue, 3, 0);

		Label counterpartyLabel = new Label("Counterparty:");
		counterpartyLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ComboBox();
		counterpartyBox.addStyleName("erp-form-control");
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		counterpartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBox.setItemCaptionPropertyId("companyCode");	
		infoGrid.addComponent(counterpartyBox, 1, 1);

		Label incotermsLabel = new Label("Incoterms:");
		incotermsLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(incotermsLabel, 2, 1);
		incotermsBox = new ComboBox();
		incotermsBox.addStyleName("erp-form-control");
		ItemGroup incotermsGroup = new ItemGroup();
		incotermsGroup.setId(ItemConstants.GROUP_INCORTERM_TYPE);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsGroup);
		BeanItemContainer<Item> incotermsValueContainer = new BeanItemContainer<Item>(Item.class);
		incotermsValueContainer.addAll(incotermsValueList);
		incotermsBox.setContainerDataSource(incotermsValueContainer);
		incotermsBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsBox.setItemCaptionPropertyId("name");	
		infoGrid.addComponent(incotermsBox, 3, 1);

		Label traderLabel = new Label("Trader:");
		traderLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(traderLabel, 0, 2);
		infoGrid.addStyleName("erp-form-control");
		traderBox = new ComboBox();
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		traderBox.setContainerDataSource(TraderValueContainer);
		traderBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderBox.setItemCaptionPropertyId("userid");	
		infoGrid.addComponent(traderBox, 1, 2);

		Label operationUserLabel = new Label("Operation User:");
		operationUserLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(operationUserLabel, 2, 2);
		operationUserBox = new ComboBox();
		operationUserBox.addStyleName("erp-form-control");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		operationUserBox.setContainerDataSource(OperationUserValueContainer);
		operationUserBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserBox.setItemCaptionPropertyId("userid");	
		infoGrid.addComponent(operationUserBox, 3, 2);

		Label brokerLabel = new Label("Broker:");
		brokerLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(brokerLabel, 4, 2);
		brokerBox = new ComboBox();
		brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		brokerBox.setItemCaptionPropertyId("companyCode");	
		infoGrid.addComponent(brokerBox, 5, 2);

		Label loadLocationLabel = new Label("Load Location:");
		infoGrid.addComponent(loadLocationLabel, 0, 3);
		loadLocationBox = new ComboBox();
		List<Port> LoadLocationValueList = portService.findAll();
		BeanItemContainer<Port> LoadLocationValueContainer = new BeanItemContainer<Port>(Port.class);
		LoadLocationValueContainer.addAll(LoadLocationValueList);
		loadLocationBox.setContainerDataSource(LoadLocationValueContainer);
		loadLocationBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		loadLocationBox.setItemCaptionPropertyId("name");	
		infoGrid.addComponent(loadLocationBox, 1, 3);

		Label unloadLocationLabel = new Label("Unload Location:");
		infoGrid.addComponent(unloadLocationLabel, 2, 3);
		unloadLocationBox = new ComboBox();
		List<Port> UnloadLocationValueList = portService.findAll();
		BeanItemContainer<Port> UnloadLocationValueContainer = new BeanItemContainer<Port>(Port.class);
		UnloadLocationValueContainer.addAll(UnloadLocationValueList);
		unloadLocationBox.setContainerDataSource(UnloadLocationValueContainer);
		unloadLocationBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		unloadLocationBox.setItemCaptionPropertyId("name");	
		infoGrid.addComponent(unloadLocationBox, 3, 3);

		Calendar startCalendar = Calendar.getInstance();
		startCalendar.add(Calendar.YEAR, -2);

		Calendar endCalendar = Calendar.getInstance();
		endCalendar.add(Calendar.YEAR, 8);

		DateRangeValidator startValidator = new DateRangeValidator("The Load Date Start is less than or equal to The Load Date End.", startCalendar.getTime(), endCalendar.getTime(), null);
		DateRangeValidator endValidator = new DateRangeValidator("The Load Date End is greater than or equal to The Load Date Start.", startCalendar.getTime(), endCalendar.getTime(), null);

		Label loadDateStartLabel = new Label("Load Date Start:");
		infoGrid.addComponent(loadDateStartLabel, 0, 4);
		loadStartDateValue = new DateField();
		loadStartDateValue.addValidator(startValidator);
		loadStartDateValue.setDateFormat("yyyy-MM-dd");
		infoGrid.addComponent(loadStartDateValue, 1, 4);

		Label loadDateEndLabel = new Label("Load Date End:");
		infoGrid.addComponent(loadDateEndLabel, 2, 4);
		loadEndDateValue = new DateField();
		loadEndDateValue.addValidator(endValidator);
		loadEndDateValue.setDateFormat("yyyy-MM-dd");
		infoGrid.addComponent(loadEndDateValue, 3, 4);

		Label unloadDateEndLabel = new Label("Unload Date End:");
		infoGrid.addComponent(unloadDateEndLabel, 4, 4);
		unloadEndDateValue = new DateField();
		unloadEndDateValue.setDateFormat("yyyy-MM-dd");
		infoGrid.addComponent(unloadEndDateValue, 5, 4);	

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
		infoGrid.addComponent(ContractType, 4, 3);
		infoGrid.addComponent(contractTypeValue, 5, 3);	

		Label status=new Label("Status:");

		infoGrid.addComponent(status, 4, 1);
		infoGrid.addComponent(statusValueLabel, 5, 1);


		Label costCenter=new Label("Cost Center:");

		infoGrid.addComponent(costCenter, 4, 0);

		costCenterBox = new ComboBox();
		costCenterBox.setRequired(true);
		costCenterBox.setRequiredError("Cost Center can not be null.");
		List<CompanyTeam> costCenterList = userMemberService.findTeamByUser((User) VaadinSession.getCurrent().getAttribute(User.class.getName()));
		BeanItemContainer<CompanyTeam> costCenterContainer= new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		costCenterContainer.addAll(costCenterList);
		costCenterBox.setContainerDataSource(costCenterContainer);
		costCenterBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costCenterBox.setItemCaptionPropertyId("name");	

		infoGrid.addComponent(costCenterBox, 5, 0);

		// 视为对手
		Label regardCounterparty = new Label("Regard as Counterparty:");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		regardCounterpartyValue.setItemCaptionPropertyId("companyCode");	
		infoGrid.addComponent(regardCounterparty, 0,5);
		infoGrid.addComponent(regardCounterpartyValue, 1,5);

		// 最后付款日期
		Label paymentDueDate = new Label("paymentDueDate:");
		infoGrid.addComponent(paymentDueDate, 2,5);
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("200px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addItems("LD","CD","DD");
		paymentDueDatePre.setWidth("80px");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("90px");
		paymentDueDateLayout.addComponents(paymentDueDatePre,paymentDueDateTxt);
		infoGrid.addComponent(paymentDueDateLayout, 3,5);

	}

	//显示信息界面对应编辑按钮的创建
	public void buildBtn(){

		//actionLayout.removeAllComponents();
		infoPanel.removeAllHeaderComponents();
		
		if (contract.getStatusId() != null  && contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionConfirm) {
			//actionLayout.setVisible(true);
			//actionLayout.addComponent(generateBtn);
			infoPanel.addHeaderBtns(generateBtn);
		}else if (contract.getStatusId() != null  && 
				(contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
				||contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			//actionLayout.setVisible(true);
			//actionLayout.addComponent(editBtn);
			infoPanel.addHeaderBtns(editBtn);
			//actionLayout.addComponent(postBtn);
			infoPanel.addHeaderBtns(postBtn);
			//actionLayout.addComponent(editBtn);
			infoPanel.addHeaderBtns(editBtn);
		}else{
			//actionLayout.setVisible(false);
		}
	}

	//编辑界面对应的按钮的创建
	public void buildEditBtn(){
		//actionLayout.removeAllComponents();	
		infoPanel.removeAllHeaderComponents();
		//actionLayout.addComponent(submitBtn);
		infoPanel.addHeaderBtns(submitBtn);
		//actionLayout.addComponent(cancelBtn);
		infoPanel.addHeaderBtns(cancelBtn);
	}

	//显示信息Label界面的创建
	public void buildInfo(){
		infoGrid.removeAllComponents();

		//意向号
		Label ContractReference = new Label("Intention Reference:");
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);		
		intentionRefLabel=new Label();
		intentionRefLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRefLabel, 1, 0);

		//合同角色
		Label roleLabel = new Label("Role:");
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleLLabel = new Label();
		roleLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(roleLLabel, 3, 0);

		Label counterpartyLabel = new Label("Counterparty:");
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyLLabel = new Label();
		counterpartyLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(counterpartyLLabel, 1, 1);

		Label incotermsLabel = new Label("Incoterms:");
		incotermsLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(incotermsLabel, 2, 1);
		incotermsLLabel = new Label();
		incotermsLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(incotermsLLabel, 3, 1);

		Label traderLabel = new Label("Trader:");
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 0, 2);
		traderLLabel = new Label();
		traderLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(traderLLabel, 1, 2);

		Label operationUserLabel = new Label("Operation User:");
		operationUserLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(operationUserLabel, 2, 2);
		operationUserLLabel = new Label();
		operationUserLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(operationUserLLabel, 3, 2);

		Label brokerLabel = new Label("Broker:");
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 4, 2);
		brokerLLabel = new Label();
		brokerLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(brokerLLabel, 5, 2);

		Label loadLocationLabel = new Label("Load Location:");
		loadLocationLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(loadLocationLabel, 0, 3);
		loadLocationLLabel = new Label();
		loadLocationLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(loadLocationLLabel, 1, 3);

		Label unloadLocationLabel = new Label("Unload Location:");
		unloadLocationLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(unloadLocationLabel, 2, 3);
		unloadLocationLLabel = new Label();
		unloadLocationLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(unloadLocationLLabel, 3, 3);

		Label loadDateStartLabel = new Label("Load Date Start:");
		loadDateStartLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(loadDateStartLabel, 0, 4);
		loadStartDateLLabel = new Label();
		loadStartDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(loadStartDateLLabel, 1, 4);

		Label loadDateEndLabel = new Label("Load Date End:");
		loadDateEndLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(loadDateEndLabel, 2, 4);
		loadEndDateLLabel = new Label();
		loadEndDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(loadEndDateLLabel, 3, 4);

		Label unloadDateEndLabel = new Label("Unload Date End:");
		unloadDateEndLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(unloadDateEndLabel, 4, 4);
		unloadEndDateLLabel = new Label();
		unloadEndDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(unloadEndDateLLabel, 5, 4);	

		Label ContractType = new Label("Contract Type:");
		ContractType.addStyleName("erp-control-label");
		contractTypeLLabel = new Label();
		contractTypeLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(ContractType, 4, 3);
		infoGrid.addStyleName("erp-form-control");
		infoGrid.addComponent(contractTypeLLabel, 5, 3);	

		Label status=new Label("Status:");
		status.addStyleName("erp-control-label");
		infoGrid.addComponent(status, 4, 1);
		statusValueLabel = new Label();
		statusValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(statusValueLabel, 5, 1);


		Label costCenter=new Label("Cost Center:");
		costCenter.addStyleName("erp-control-label");
		costCenterLabel = new Label();
		costCenterLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(costCenter, 4, 0);
		infoGrid.addComponent(costCenterLabel, 5, 0);
		// 视为对手
		Label RegardCounterparty = new Label("Regard as Counterparty:");
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");
		infoGrid.addComponent(RegardCounterparty, 0,5);
		infoGrid.addComponent(regardCounterparty, 1,5);

		Label PaymentDueDate = new Label("paymentDueDate:");
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");
		infoGrid.addComponent(PaymentDueDate, 2,5);
		infoGrid.addComponent(paymentDueDate, 3,5,5,5);
	}


	public void refreshDate(){
		intentionRefLabel.setValue(contract.getContractId());
		if(contract.getRoleId()!=null)
			roleLLabel.setValue(contract.getRoleId().getName());
		if(contract.getCounterpartyId()!=null)
			counterpartyLLabel.setValue(contract.getCounterpartyId().getCompanyName());
		if(contract.getIncorterms()!=null)
			incotermsLLabel.setValue(contract.getIncorterms().getName());
		if(contract.getTraderId()!=null)
			traderLLabel.setValue(contract.getTraderId().getLastname()+contract.getTraderId().getFirstname());
		if(contract.getOperationUserId()!=null)
			operationUserLLabel.setValue(contract.getOperationUserId().getLastname()+contract.getOperationUserId().getFirstname());
		if(contract.getBroker()!=null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		if(contract.getLoadLocation()!=null)
			loadLocationLLabel.setValue(contract.getLoadLocation().getName());
		if(contract.getUnloadLocation()!=null)
			unloadLocationLLabel.setValue(contract.getUnloadLocation().getName());
		if(contract.getLoadStartDate()!=null)
			loadStartDateLLabel.setValue(contract.getLoadStartDate().toString());
		if(contract.getLoadEndDate()!=null)
			loadEndDateLLabel.setValue(contract.getLoadEndDate().toString());
		if(contract.getLatestUnloadDate()!=null)
			unloadEndDateLLabel.setValue(contract.getLatestUnloadDate().toString());
		if(contract.getContractTypeId()!=null)
			contractTypeLLabel.setValue(contract.getContractTypeId().getName());
		if(contract.getStatusId()!=null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());
		if(contract.getCostCenter()!=null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		if(contract.getRegardCounterpartyId()!=null){
			regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyCode());
		}
		if(contract.getPaymentDueDate()!=null){
			paymentDueDate.setValue(contract.getPaymentDueDate());
		}

	}

	public void initDate(Contract contract){
		this.contract=contract;

		//意向信息
		buildInfo();

		//buildBtn();
		//Label初始化数据
		intentionRefLabel.setValue(contract.getContractId());
		if(contract.getRoleId()!=null)
			roleLLabel.setValue(contract.getRoleId().getName());
		if(contract.getCounterpartyId()!=null)
			counterpartyLLabel.setValue(contract.getCounterpartyId().getCompanyName());
		if(contract.getIncorterms()!=null)
			incotermsLLabel.setValue(contract.getIncorterms().getName());
		if(contract.getTraderId()!=null)
			traderLLabel.setValue(contract.getTraderId().getLastname()+contract.getTraderId().getFirstname());
		if(contract.getOperationUserId()!=null)
			operationUserLLabel.setValue(contract.getOperationUserId().getLastname()+contract.getOperationUserId().getFirstname());
		if(contract.getBroker()!=null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		if(contract.getLoadLocation()!=null)
			loadLocationLLabel.setValue(contract.getLoadLocation().getName());
		if(contract.getUnloadLocation()!=null)
			unloadLocationLLabel.setValue(contract.getUnloadLocation().getName());
		if(contract.getLoadStartDate()!=null)
			loadStartDateLLabel.setValue(contract.getLoadStartDate().toString());
		if(contract.getLoadEndDate()!=null)
			loadEndDateLLabel.setValue(contract.getLoadEndDate().toString());
		if(contract.getLatestUnloadDate()!=null)
			unloadEndDateLLabel.setValue(contract.getLatestUnloadDate().toString());
		if(contract.getContractTypeId()!=null)
			contractTypeLLabel.setValue(contract.getContractTypeId().getName());
		if(contract.getStatusId()!=null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());
		if(contract.getCostCenter()!=null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		if(contract.getRegardCounterpartyId()!=null){
			regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyCode());

		}
		if(contract.getPaymentDueDate()!=null){
			paymentDueDate.setValue(contract.getPaymentDueDate());
		}
		commodityLayout.removeAllComponents();

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if(resourceList.size() > 0){
			int i = 1;
			
			for(Contractresource resourceItem:resourceList){
				//容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityPanel.addStyleName("erp-mr-10");
				commodityPanel.setHeader("Resource"+i+": "+resourceItem.getResourceRef());
				commodityPanel.setWidth("");
				commodityLayout.addComponent(commodityPanel);
				
				//gridview
				GridLayout commodityInfo = new GridLayout(4, 4);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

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
				commodityInfo.addComponent(Tolerance, 2,1,3,1);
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
				Label cuurencyValue = new Label(resourceItem.getCurrency()==null?"":resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2,3);
				commodityInfo.addComponent(cuurencyValue, 3,3);

				//commodityLayout.addComponent(commodityInfo);
				
				//HorizontalLayout commoperation = new HorizontalLayout();
				//commodityLayout.addComponent(commoperation);
				//commoperation.setWidth("100%");

				//按钮
				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-dark");
				//commEdit.addStyleName(ValoTheme.BUTTON_PRIMARY);
				commodityPanel.addHeaderBtns(commEdit);

				commEdit.addClickListener(e -> {
					addIntentionCommodityWindow = new AddIntentionCommodityWindow(context);
					addIntentionCommodityWindow.setWidth("1000");
					addIntentionCommodityWindow.initData(resourceItem);
					UI.getCurrent().addWindow(addIntentionCommodityWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-secondary");
				//commDel.addStyleName(ValoTheme.BUTTON_PRIMARY);
				commodityPanel.addHeaderBtns(commDel);

				if (contract.getStatusId() != null  && (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft||contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {

					//commoperation.addComponent(commEdit);
					//commoperation.setComponentAlignment(commEdit, Alignment.MIDDLE_LEFT);
					//commoperation.addComponent(commDel);
					//commoperation.setComponentAlignment(commDel, Alignment.MIDDLE_RIGHT);
					commodityPanel.addHeaderBtns(commEdit);
					commodityPanel.addHeaderBtns(commDel);
				}


				commDel.addClickListener(e -> {
					resourceComponentService.deleteByContractresource(resourceItem);
					contractresourceService.delete(resourceItem);
					Double useAmount = contractresourceService.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
					if(useAmount !=null){
						resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity() - useAmount);
					}else{
						resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity());
					}
					contractresourceService.save(resourceItem.getCounterpartyResource());
					refreshCommodity();
				});

				i++;
			}
		}


		if (contract.getStatusId() != null  && (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft||contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			commAdd.setVisible(true);
			infoPanel.removeStyleName("erp-card-footer-hidden");
		}else{
			commAdd.setVisible(false);
			infoPanel.addStyleName("erp-card-footer-hidden");
		}

	}

	//编辑后信息的更新
	public void updateData(){
		intentionRef.setValue(contract.getContractId());
		roleValue.setValue(contract.getRoleId());
		counterpartyBox.setValue(contract.getCounterpartyId());
		incotermsBox.setValue(contract.getIncorterms());
		traderBox.setValue(contract.getTraderId());
		operationUserBox.setValue(contract.getOperationUserId());
		brokerBox.setValue(contract.getBroker());
		loadLocationBox.setValue(contract.getLoadLocation());
		unloadLocationBox.setValue(contract.getUnloadLocation());
		loadStartDateValue.setValue(contract.getLoadStartDate());
		loadEndDateValue.setValue(contract.getLoadEndDate());
		unloadEndDateValue.setValue(contract.getLatestUnloadDate());
		contractTypeValue.setValue(contract.getContractTypeId());
		costCenterBox.setValue(contract.getCostCenter());
		regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());
		String name=contract.getPaymentDueDate();
		if(name!=null){
		String preName = name.substring(0, 2);
		if(preName.equals("LD")){
			paymentDueDatePre.select("LD");
		}else if(preName.equals("CD")){
			paymentDueDatePre.select("CD");
		}else if(preName.equals("DD")){
			paymentDueDatePre.select("DD");
		}
		String lastName = name.substring(2, name.length());
		paymentDueDateTxt.setValue(lastName);
		}
	}


	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	// 点击提交的方法
	public void submit(){
		contract=getContract();
		contract.setContractId(intentionRef.getValue());
		contract.setRoleId((Item) roleValue.getValue());
		contract.setCounterpartyId((Company) counterpartyBox.getValue());
		contract.setTraderId((User) traderBox.getValue());
		contract.setOperationUserId((User) operationUserBox.getValue());
		contract.setBroker((Company) brokerBox.getValue());
		contract.setLoadLocation((Port) loadLocationBox.getValue());
		contract.setUnloadLocation((Port) unloadLocationBox.getValue());
		contract.setIncorterms((Item) incotermsBox.getValue());
		contract.setLoadStartDate(loadStartDateValue.getValue());
		contract.setLoadEndDate(loadEndDateValue.getValue());
		contract.setLatestUnloadDate(unloadEndDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCostCenter((CompanyTeam) costCenterBox.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setPaymentDueDate(paymentDueDatePre.getValue()+paymentDueDateTxt.getValue());
		contractService.save(contract);
	}

	public void refreshCommodity(){		
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents(); 
		if(resourceList.size() > 0){
			int i = 1;
			for(Contractresource resourceItem:resourceList){
				//容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityPanel.addStyleName("erp-mr-10");
				commodityPanel.setHeader("Resource"+i+": "+resourceItem.getResourceRef());
				commodityPanel.setWidth("");
				commodityLayout.addComponent(commodityPanel);
				
				//gridview
				GridLayout commodityInfo = new GridLayout(4, 4);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityInfo.setSpacing(true);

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
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0,2);
				commodityInfo.addComponent(priceshortformValue, 1,2,3,2);

				Label priceformula = new Label("Price Formula:");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceformula, 0,3);
				commodityInfo.addComponent(priceformulaValue, 1,3);
				
				Label currency = new Label("Currency:");
				Label cuurencyValue = new Label(resourceItem.getCurrency()==null?"":resourceItem.getCurrency().getName());
				commodityInfo.addComponent(currency, 2,3);
				commodityInfo.addComponent(cuurencyValue, 3,3);

				commodityLayout.addComponent(commodityInfo);
				
				
				//HorizontalLayout commoperation = new HorizontalLayout();
				//commodityLayout.addComponent(commoperation);
				//commoperation.setWidth("100%");
				
				//按钮
				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-dark");
				commodityPanel.addHeaderBtns(commEdit);
				//commEdit.addStyleName(ValoTheme.BUTTON_PRIMARY);
				//commoperation.addComponent(commEdit);
				//commoperation.setComponentAlignment(commEdit, Alignment.MIDDLE_LEFT);

				commEdit.addClickListener(e -> {
					addIntentionCommodityWindow = new AddIntentionCommodityWindow(context);
					addIntentionCommodityWindow.setWidth("1000");
					addIntentionCommodityWindow.initData(resourceItem);
					UI.getCurrent().addWindow(addIntentionCommodityWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-dark");
				commodityPanel.addHeaderBtns(commEdit);
				//commDel.addStyleName(ValoTheme.BUTTON_PRIMARY);
				//commoperation.addComponent(commDel);
				//commoperation.setComponentAlignment(commDel, Alignment.MIDDLE_LEFT);

				commDel.addClickListener(e -> {
					contractresourcePriceService.deleteByContractResource(resourceItem);
					resourceComponentService.deleteByContractresource(resourceItem);
					contractresourceService.delete(resourceItem);
					refreshCommodity();
				});

				i++;
			}

		}
	}

	// 2017-02-15 BE-40
	private Contract UpdateMainInfo() {

		ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractDraft);
		contract.setStatusId(status);

		contract.setCreateBy(getCurrentUser());
		contract.setCreateTime(new Date());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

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
		if (contract.getLoadEndDate() != null) {
			ContractShipmentEvent loadEvent = new ContractShipmentEvent();
			loadEvent.setContract(contract);
			Item loadItem = new Item();
			loadItem.setId(ItemConstants.ITEM_LOAD);
			loadEvent.setEventId(loadItem);
			loadEvent.setEventName("Load");
			loadEvent.setEventTime(contract.getLoadEndDate());
			loadEvent.setParamenterUpdateNeed(1);
			loadEvent.setLocation(contract.getLoadLocation().getPlace());

			contractShipmentEventService.save(loadEvent,null);
		}

		if (contract.getLatestUnloadDate() != null) {
			ContractShipmentEvent unloadEvent = new ContractShipmentEvent();
			unloadEvent.setContract(contract);
			Item unloadItem = new Item();
			unloadItem.setId(ItemConstants.ITEM_UNLOAD);
			unloadEvent.setEventId(unloadItem);
			unloadEvent.setEventName("Unload");
			unloadEvent.setEventTime(contract.getLatestUnloadDate());
			unloadEvent.setParamenterUpdateNeed(1);
			unloadEvent.setLocation(contract.getUnloadLocation().getPlace());

			contractShipmentEventService.save(unloadEvent,null);
		}
		*/
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);

		if (!ObjectUtils.isEmpty(resourceList)) {
			for (Contractresource resourceItem : resourceList) {
				
				List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService.findByCommodity(resourceItem.getCommodity());
				
				boolean water = false;
				Double waterValue = 0.0;
				
				for(CommodityTypicalValue typicalValue:typicalValueList){
					ResourceComponent resourcecomponent = new ResourceComponent();
					resourcecomponent.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT); 
					ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
					resourcecomponent.setEvent(contractShipEvent);
					resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
					resourcecomponent.setValue(new Double(typicalValue.getStandardValue()));
					resourceComponentService.save(resourcecomponent);
					if(typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture){
						water = true;
						waterValue = new Double(typicalValue.getStandardValue());
					}
				}
				

				if(resourceItem.getUint()!=null&&resourceItem.getUint().getName().equals("DMT")){
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					Double DMTValue = resourceItem.getQuantity();
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentDMT);
					
					Double WMTValue = DMTValue * 100/(100 - waterValue);
					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentWMT);
					
				}else if(resourceItem.getUint()!=null&&resourceItem.getUint().getName().equals("WMT")){
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent  = contractShipmentEventService.findByContractAndEventId(resourceItem.getContract(),contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					Double WMTValue = resourceItem.getQuantity();
					Double DMTValue = WMTValue * (100 - waterValue)/100;
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentDMT);
					
					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus())/100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus())/100);
					resourceComponentService.save(resourcecomponentWMT);
				}
			}
		}
		return contract;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
