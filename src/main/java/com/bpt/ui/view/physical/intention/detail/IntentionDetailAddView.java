package com.bpt.ui.view.physical.intention.detail;

import java.util.Calendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.DateRangeValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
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
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = IntentionDetailAddView.INTENTION_ADD)
public class IntentionDetailAddView extends CustomComponent implements BaseView{
	
	public final static String INTENTION_ADD = "intentionAdd";
	private Contract contract;
	private ContractService contractService;	
	private ItemService itemService;	
	private CompanyService companyService;	
	private UserService userService;	
	private PortService portService;	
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
    private Button submitBtn;   
    private Button cancelBtn;
    private ComboBox contractTypeValue;  
    private VerticalLayout mainLayout;
    private ComboBox costCenterBox;
    private ComboBox regardCounterpartyValue;
    private ComboBox paymentDueDatePre;
    private TextField paymentDueDateTxt;
    
    
	private ContractStatusService contractStatusService;
	
	private UserMemeberService userMemberService;
	
	//自定义容器
	private ERPPanel infoPanel;
	
    public IntentionDetailAddView(@Autowired ApplicationContext context){
		contract = new Contract();
		
		contractService = context.getBean(ContractService.class);
		
		itemService = context.getBean(ItemService.class);
				
		companyService = context.getBean(CompanyService.class);
		
		userService = context.getBean(UserService.class);
		
		portService = context.getBean(PortService.class);
		
		contractStatusService=context.getBean(ContractStatusService.class);
		
		userMemberService = context.getBean(UserMemeberService.class);
			
		initUI();	
	}
	
	public void initUI(){
		setCaption("New Intention");
		setSizeFull();
		Panel panel=new Panel();
		panel.setSizeFull();
		setCompositionRoot(panel);
		
		mainLayout =new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);			
		
		buildInfo();
		buildBtn();				
	}
	
	public void buildInfo(){
		mainLayout.removeAllComponents();
		//自定义容器
		infoPanel = new ERPPanel();
		infoPanel.setHeader("Intention Detail");
		mainLayout.addComponent(infoPanel);
		
		//gridview
		GridLayout infoGrid=new GridLayout(6,8);
		infoGrid.setSizeFull();
		infoGrid.setSpacing(true);
		infoGrid.addStyleName("erp-form");
		infoPanel.addBodyContent(infoGrid);
		
		//意向号
		Label ContractReference = new Label("Intention Reference:");
		ContractReference.addStyleName("erp-form-label");
		infoGrid.addComponent(ContractReference, 0,0);		
		intentionRef=new TextField();
		intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);
		
		if(contract.getContractId()!=null){
			intentionRef.setValue(contract.getContractId());
		}
		intentionRef.setEnabled(false);
		
		//合同角色
		Label roleLabel = new Label("Role:");
		ContractReference.addStyleName("erp-form-label");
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
		roleValue.setValue(contract.getRoleId());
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
		traderBox = new ComboBox();
		traderBox.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer  = new BeanItemContainer<User>(User.class);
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
		BeanItemContainer<User> OperationUserValueContainer  = new BeanItemContainer<User>(User.class);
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
		loadLocationLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(loadLocationLabel, 0, 3);
		loadLocationBox = new ComboBox();
		loadLocationBox.addStyleName("erp-form-control");
		List<Port> LoadLocationValueList = portService.findAll();
		BeanItemContainer<Port> LoadLocationValueContainer = new BeanItemContainer<Port>(Port.class);
		LoadLocationValueContainer.addAll(LoadLocationValueList);
		loadLocationBox.setContainerDataSource(LoadLocationValueContainer);
		loadLocationBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		loadLocationBox.setItemCaptionPropertyId("name");	
		infoGrid.addComponent(loadLocationBox, 1, 3);
		
		Label unloadLocationLabel = new Label("Unload Location:");
		unloadLocationLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(unloadLocationLabel, 2, 3);
		unloadLocationBox = new ComboBox();
		unloadLocationBox.addStyleName("erp-form-control");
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
		loadDateStartLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(loadDateStartLabel, 0, 4);
		loadStartDateValue = new DateField();
		loadStartDateValue.addStyleName("erp-form-control");
		loadStartDateValue.addValidator(startValidator);
		loadStartDateValue.setDateFormat("yyyy-MM-dd");
		infoGrid.addComponent(loadStartDateValue, 1, 4);
		
		Label loadDateEndLabel = new Label("Load Date End:");
		loadDateEndLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(loadDateEndLabel, 2, 4);
		loadEndDateValue = new DateField();
		loadEndDateValue.addStyleName("erp-form-control");
		loadEndDateValue.addValidator(endValidator);
		loadEndDateValue.setDateFormat("yyyy-MM-dd");
		infoGrid.addComponent(loadEndDateValue, 3, 4);
		
		Label unloadDateEndLabel = new Label("Unload Date End:");
		unloadDateEndLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(unloadDateEndLabel, 4, 4);
		unloadEndDateValue = new DateField();
		unloadEndDateValue.addStyleName("erp-form-control");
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
		BeanItemContainer<Item> contractTypeValueContainer= new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");	
		infoGrid.addComponent(ContractType, 4, 3);
		infoGrid.addComponent(contractTypeValue, 5, 3);		
		
		Label status=new Label("Status");
		status.addStyleName("erp-form-label");
		infoGrid.addComponent(status, 4, 1);
		ContractStatus intentionStatus = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft);
		Label statusValue = new Label(intentionStatus.getStatusName());
		statusValue.addStyleName("erp-form-label");
		contract.setStatusId(intentionStatus);
		infoGrid.addComponent(statusValue, 5, 1);
		
		Label costCenter=new Label("Cost Center");
		costCenter.addStyleName("erp-form-label");
		infoGrid.addComponent(costCenter, 4, 0);
		costCenterBox = new ComboBox();
		costCenterBox.addStyleName("erp-form-control");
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
		infoGrid.addComponent(regardCounterparty, 0,5);
		infoGrid.addComponent(regardCounterpartyValue, 1,5);
		
		// 最后付款日期
		Label paymentDueDate = new Label("paymentDueDate:");
		paymentDueDate.addStyleName("erp-form-label");
		infoGrid.addComponent(paymentDueDate, 2,5);
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("200px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addStyleName("erp-form-control");
		paymentDueDatePre.setWidth("80px");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDatePre.addItems("LD","CD","DD");
		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("90px");
		paymentDueDateLayout.addComponents(paymentDueDatePre,paymentDueDateTxt);
		infoGrid.addComponent(paymentDueDateLayout, 3,5);
	}
	
	public void buildBtn(){
		//HorizontalLayout btnLayout=new HorizontalLayout();
		//btnLayout.setWidth("100%");
		submitBtn =new Button("Submit");
		submitBtn.addStyleName("erp-btn erp-dark erp-mr-5");
		//btnLayout.addComponent(submitBtn);
		//btnLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_RIGHT);
		infoPanel.addHeaderComponents(submitBtn);
		
		cancelBtn=new Button("Cancel");
		cancelBtn.addStyleName("erp-btn erp-secondary");
		//btnLayout.addComponent(cancelBtn);
		//btnLayout.setComponentAlignment(cancelBtn, Alignment.MIDDLE_LEFT);
		infoPanel.addHeaderComponents(cancelBtn);
		
		//mainLayout.addComponent(btnLayout);
		
		initEvent();	
	}
	
	public void initEvent(){
		// 提交按钮的点击事件
		submitBtn.addClickListener(e->{
		contract.setContractId(contractService.findContractSequeue());
		if(roleValue.getValue()==null||roleValue.getValue().equals("")){
			com.vaadin.ui.Notification.show("role can not be null");
			return;
		}else
		contract.setRoleId((Item) roleValue.getValue());
		contract.setCounterpartyId((Company) counterpartyBox.getValue());
		contract.setTraderId((User) traderBox.getValue());
		contract.setOperationUserId((User) operationUserBox.getValue());
		contract.setBroker((Company) brokerBox.getValue());
		contract.setLoadLocation((Port) loadLocationBox.getValue());
		contract.setUnloadLocation((Port) unloadLocationBox.getValue());
		contract.setLoadStartDate(loadStartDateValue.getValue());
		contract.setLoadEndDate(loadEndDateValue.getValue());
		contract.setLatestUnloadDate(unloadEndDateValue.getValue());
		contract.setCostCenter((CompanyTeam) costCenterBox.getValue());
		if(contractTypeValue.getValue()==null || contractTypeValue.getValue().equals("")){
			com.vaadin.ui.Notification.show("Contract Type can not be null");
			return;
		}else
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setPaymentDueDate(paymentDueDatePre.getValue()+paymentDueDateTxt.getValue());
		contract = contractService.save(contract);
		submitAfter();
		});

		cancelBtn.addClickListener(e->{
			buildInfo();
			buildBtn();
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
		});
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
        		
	}
	
	public void submitAfter(){
		UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
		IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.initData(contract);
	}

	@Override
	public String getPathName() {
		return "New Intention";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.PLUS;
	}

	@Override
	public String getViewName() {
		return INTENTION_ADD;
	}

	@Override
	public String getParentViewName() {
		return IntentionView.INTENTION_VIEW;
	}

}
