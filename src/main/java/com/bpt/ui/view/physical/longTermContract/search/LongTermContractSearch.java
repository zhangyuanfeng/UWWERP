package com.bpt.ui.view.physical.longTermContract.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.longTermContract.LongTermContractView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LongTermContractSearch extends Window {
	
	private LongTermContractRequest longTermContractRequest;

	private TextField ltContractRefTxt;
	private ComboBox intBuBox;
	private ComboBox counterpartyBox;
	private ComboBox statusBox;
	private ComboBox traderBox;
	private TextField operatorTxt;
	private ComboBox brokerBox;
	private DateField contractDateFromField;
	private DateField contractDateToField;
	private DateField contractExpiredDateFromField;
	private DateField contractExpiredDateToField;
	private TextField quantityFromTxt;
	private TextField quantityToTxt;
	private ComboBox quantityUnitBox;
	private ComboBox regardAsBox;
	private TextField counterpartyRefTxt;
	
	private Button ensurebtn;

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private UserMemeberService userMemberService;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption(StringConstants.Search);
		setWidth("750px");
		center();
		setModal(true);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		GridLayout grid = buildGrid();
		mainLayout.addComponent(grid);

		ensurebtn = new Button(StringConstants.SUBMIT);
		ensurebtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(ensurebtn);
		mainLayout.setComponentAlignment(ensurebtn, Alignment.MIDDLE_CENTER);
	}

	public void initEvent() {
		ensurebtn.addClickListener(e -> {
			longTermContractRequest = new LongTermContractRequest();
			
			if (intBuBox.getValue() != null)
				longTermContractRequest.setIntBu((CompanyTeam) intBuBox.getValue());
			
			if (traderBox.getValue() != null)
				longTermContractRequest.setTrader((User) traderBox.getValue());
			
			if (brokerBox.getValue() != null)
				longTermContractRequest.setBroker((Company) brokerBox.getValue());
			
			if (contractDateFromField.getValue() != null)
				longTermContractRequest.setContractDateFrom(contractDateFromField.getValue());
			
			if (contractDateToField.getValue() != null)
				longTermContractRequest.setContractDateTo(contractDateToField.getValue());
			
			if (contractExpiredDateFromField.getValue() != null)
				longTermContractRequest.setContractExpiredDateFrom(contractExpiredDateFromField.getValue());
			
			if (contractExpiredDateToField.getValue() != null)
				longTermContractRequest.setContractExpiredDateTo(contractExpiredDateToField.getValue());
			
			longTermContractRequest.setQuantityFrom(NumberUtils.parseDouble(quantityFromTxt.getValue()));
			
			longTermContractRequest.setQuantityTo(NumberUtils.parseDouble(quantityToTxt.getValue()));
			
			if (quantityUnitBox.getValue() != null)
				longTermContractRequest.setQuantityUnit((Item) quantityUnitBox.getValue());
			
			if (regardAsBox.getValue() != null)
				longTermContractRequest.setRegardAs((Company) regardAsBox.getValue());
			
			longTermContractRequest.setCounterpartyRef(counterpartyRefTxt.getValue());
			
			sureAfter();
		});
	}

	public void sureAfter() {
		close();
		LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
		view.search(longTermContractRequest);
	}

	public GridLayout buildGrid() {
		GridLayout infoGrid = new GridLayout(4, 5);
		infoGrid.setWidth("100%");
		infoGrid.addStyleName("erp-form");
		infoGrid.setSpacing(true);

		// 长协合同号
		Label ltContractRefLabel = new Label(StringConstants.LongTermContract_ref);
		ltContractRefLabel.addStyleName("erp-form-label");
		ltContractRefTxt = new TextField();
		ltContractRefTxt.addStyleName("erp-form-control");

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-form-label");
		statusBox = new ComboBox();
		statusBox.addStyleName("erp-form-control");
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Long Term");
		BeanItemContainer<ContractStatus> contractStatusContainer = new BeanItemContainer<ContractStatus>(ContractStatus.class);
		contractStatusContainer.addAll(contractStatusList);
		statusBox.setContainerDataSource(contractStatusContainer);
		statusBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		statusBox.setItemCaptionPropertyId("statusName");
		
		// 对手方
		Label counterpartyLabel = new Label(StringConstants.LongTermContract_Counterparty);
		counterpartyLabel.addStyleName("erp-form-label");
		counterpartyBox = new ComboBox();
		counterpartyBox.addStyleName("erp-form-control");
		List<Company> counterpartyList = companyService.findByCompanyTypeId(ItemConstants.ITEM_TRADER);
		BeanItemContainer<Company> counterpartyContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyContainer.addAll(counterpartyList);
		counterpartyBox.setContainerDataSource(counterpartyContainer);
		counterpartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBox.setItemCaptionPropertyId("companyCode");

		// 中介方
		Label brokerLabel = new Label(StringConstants.LongTermContract_broker);
		brokerLabel.addStyleName("erp-form-label");
		brokerBox = new ComboBox();
		brokerBox.setRequired(true);
		brokerBox.setRequiredError("Long Term Contract Broker can not be null.");
		brokerBox.addStyleName("erp-form-control");
		List<Company> brokerList = companyService.findByCompanyTypeId(ItemConstants.ITEM_BROKER);
		BeanItemContainer<Company> brokerContainer = new BeanItemContainer<Company>(Company.class);
		brokerContainer.addAll(brokerList);
		brokerBox.setContainerDataSource(brokerContainer);
		brokerBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		brokerBox.setItemCaptionPropertyId("companyCode");

		// 实际买家/等同效力方
		Label regardAsLabel = new Label(StringConstants.LongTermContract_regardAs);
		regardAsLabel.addStyleName("erp-form-label");
		regardAsBox = new ComboBox();
		regardAsBox.addStyleName("erp-form-control");
		List<Company> regardAsList = companyService.findByCompanyTypeId(ItemConstants.ITEM_CHINESE_COMPANY);
		BeanItemContainer<Company> regardAsContainer = new BeanItemContainer<Company>(Company.class);
		regardAsContainer.addAll(regardAsList);
		regardAsBox.setContainerDataSource(regardAsContainer);
		regardAsBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		regardAsBox.setItemCaptionPropertyId("companyCode");

		// Counterparty Ref.
		Label counterpartyRefLabel = new Label(StringConstants.COUNTERPARY_REF);
		counterpartyRefLabel.addStyleName("erp-form-label");
		counterpartyRefTxt = new TextField();
		counterpartyRefTxt.addStyleName("erp-form-control");

		// 交易员
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-form-label");
		traderBox = new ComboBox();
		traderBox.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findTraderAndOperationUser();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		traderBox.setContainerDataSource(TraderValueContainer);
		traderBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderBox.setItemCaptionPropertyId("userid");

		// 业务部门
		Label intBuLabel = new Label(StringConstants.Int_BU);
		intBuLabel.addStyleName("erp-form-label");
		intBuBox = new ComboBox();
		intBuBox.addStyleName("erp-form-control");
		List<CompanyTeam> teamList = userMemberService.findTeamByDepartmentName("Business Department");
		BeanItemContainer<CompanyTeam> intBuContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		intBuContainer.addAll(teamList);
		intBuBox.setContainerDataSource(intBuContainer);
		intBuBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		Label contractDateLabel = new Label(StringConstants.LongTermContract_Date);
		contractDateLabel.addStyleName("erp-form-label");
		
		contractDateFromField = new DateField();
		contractDateFromField.addStyleName("erp-form-control");
		contractDateFromField.setWidth("100px");
		contractDateToField = new DateField();
		contractDateToField.addStyleName("erp-form-control");
		contractDateToField.setWidth("100px");
		
		HorizontalLayout contractDateLayout = new HorizontalLayout();
		contractDateLayout.addComponent(contractDateFromField);
		contractDateLayout.addComponent(new Label("-"));
		contractDateLayout.addComponent(contractDateToField);

		// 合同有效期
		Label contractExpiredDateLabel = new Label(StringConstants.LongTermContractExpired_Date);
		contractExpiredDateLabel.addStyleName("erp-form-label");
		
		contractExpiredDateFromField = new DateField();
		contractExpiredDateFromField.addStyleName("erp-form-control");
		contractExpiredDateFromField.setWidth("100px");
		contractExpiredDateToField = new DateField();
		contractExpiredDateToField.addStyleName("erp-form-control");
		contractExpiredDateToField.setWidth("100px");
		
		HorizontalLayout contractExpiredDateLayout = new HorizontalLayout();
		contractDateLayout.addComponent(contractExpiredDateFromField);
		contractDateLayout.addComponent(new Label("-"));
		contractDateLayout.addComponent(contractExpiredDateToField);

		// 操作员
		Label operatorLabel = new Label(StringConstants.OPERATION_USER);
		operatorLabel.addStyleName("erp-form-label");
		operatorTxt = new TextField();
		operatorTxt.addStyleName("erp-form-control");

		// 长协重量
		Label quantityLabel = new Label(StringConstants.QUANTITY);
		operatorLabel.addStyleName("erp-form-label");
		
		quantityFromTxt = new TextField();
		quantityFromTxt.addStyleName("erp-form-control");
		quantityFromTxt.setWidth("100px");
		
		quantityFromTxt.addValidator(new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$",
				"The Quantity is a Double and has 1-2 decimal places."));
		quantityFromTxt.addValueChangeListener(e -> {
			try {
				quantityFromTxt.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityFromTxt.setValidationVisible(true);
			}
		});
		
		quantityToTxt = new TextField();
		quantityToTxt.addStyleName("erp-form-control");
		quantityToTxt.setWidth("100px");
		
		quantityToTxt.addValidator(new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$",
				"The Quantity is a Double and has 1-2 decimal places."));
		quantityToTxt.addValueChangeListener(e -> {
			try {
				quantityToTxt.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityToTxt.setValidationVisible(true);
			}
		});
		
		HorizontalLayout quantityLayout = new HorizontalLayout();
		contractDateLayout.addComponent(quantityFromTxt);
		contractDateLayout.addComponent(new Label("-"));
		contractDateLayout.addComponent(quantityToTxt);

		// 重量单位
		Label quantityUnitLabel = new Label(StringConstants.Unit);
		quantityUnitLabel.addStyleName("erp-control-label");
		quantityUnitBox = new ComboBox();
		quantityUnitBox.addStyleName("erp-form-control");
		ItemGroup unitValueGroup = new ItemGroup();
		unitValueGroup.setId(ItemConstants.GROUP_QUANTITY_TYPE);
		List<Item> unitValueList = itemService.findByItemGroup(unitValueGroup);
		BeanItemContainer<Item> unitValueContainer = new BeanItemContainer<Item>(Item.class);
		unitValueContainer.addAll(unitValueList);
		quantityUnitBox.setContainerDataSource(unitValueContainer);
		quantityUnitBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		quantityUnitBox.setItemCaptionPropertyId("name");
		quantityUnitBox.setNullSelectionAllowed(false);
		quantityUnitBox.setValue(itemService.findById(ItemConstants.ITEM_WMT));

		infoGrid.addComponent(ltContractRefLabel, 0, 0);
		infoGrid.addComponent(ltContractRefTxt, 1, 0);
		infoGrid.addComponent(statusLabel, 4, 0);
		infoGrid.addComponent(statusBox, 5, 0);

		infoGrid.addComponent(counterpartyLabel, 0, 1);
		infoGrid.addComponent(counterpartyBox, 1, 1);
		infoGrid.addComponent(brokerLabel, 2, 1);
		infoGrid.addComponent(brokerBox, 3, 1);
		infoGrid.addComponent(regardAsLabel, 4, 1);
		infoGrid.addComponent(regardAsBox, 5, 1);

		infoGrid.addComponent(counterpartyRefLabel, 0, 2);
		infoGrid.addComponent(counterpartyRefTxt, 1, 2);
		infoGrid.addComponent(traderLabel, 2, 2);
		infoGrid.addComponent(traderBox, 3, 2);
		infoGrid.addComponent(intBuLabel, 4, 2);
		infoGrid.addComponent(intBuBox, 5, 2);

		infoGrid.addComponent(contractDateLabel, 0, 3);
		infoGrid.addComponent(contractDateLayout, 1, 3);
		infoGrid.addComponent(contractExpiredDateLabel, 2, 3);
		infoGrid.addComponent(contractExpiredDateLayout, 3, 3);
		infoGrid.addComponent(operatorLabel, 4, 3);
		infoGrid.addComponent(operatorTxt, 5, 3);

		infoGrid.addComponent(quantityLabel, 0, 4);
		infoGrid.addComponent(quantityLayout, 1, 4);
		infoGrid.addComponent(quantityUnitLabel, 2, 4);
		infoGrid.addComponent(quantityUnitBox, 3, 4);

		return infoGrid;
	}

	public void initData(LongTermContractRequest longTermContractRequest) {
		this.longTermContractRequest = longTermContractRequest;
		
		ltContractRefTxt.setValue(StringUtils.ObjectToString(longTermContractRequest.getLtContractRef()));
		if (longTermContractRequest.getIntBu() != null)
			intBuBox.setValue(longTermContractRequest.getIntBu());
		if (longTermContractRequest.getCounterparty() != null)
			counterpartyBox.setValue(longTermContractRequest.getCounterparty());
		if (longTermContractRequest.getStatus() != null)
			statusBox.setValue(longTermContractRequest.getStatus());
		if (longTermContractRequest.getTrader() != null)
			traderBox.setValue(longTermContractRequest.getTrader());
		if (longTermContractRequest.getOperator() != null)
			operatorTxt.setValue(longTermContractRequest.getOperator().getUserid());
		if (longTermContractRequest.getBroker() != null)
			brokerBox.setValue(longTermContractRequest.getBroker());
		if (longTermContractRequest.getContractDateFrom() != null)
			contractDateFromField.setValue(longTermContractRequest.getContractDateFrom());
		if (longTermContractRequest.getContractDateTo() != null)
			contractDateToField.setValue(longTermContractRequest.getContractDateTo());
		if (longTermContractRequest.getContractExpiredDateFrom() != null)
			contractExpiredDateFromField.setValue(longTermContractRequest.getContractExpiredDateFrom());
		if (longTermContractRequest.getContractExpiredDateTo() != null)
			contractExpiredDateToField.setValue(longTermContractRequest.getContractExpiredDateTo());
		quantityFromTxt.setValue(NumberUtils.doubleToString(longTermContractRequest.getQuantityFrom()));
		quantityToTxt.setValue(NumberUtils.doubleToString(longTermContractRequest.getQuantityTo()));
		if (longTermContractRequest.getQuantityUnit() != null)
			quantityUnitBox.setValue(longTermContractRequest.getQuantityUnit());
		if (longTermContractRequest.getRegardAs() != null)
			regardAsBox.setValue(longTermContractRequest.getRegardAs());
		counterpartyRefTxt.setValue(StringUtils.ObjectToString(longTermContractRequest.getCounterpartyRef()));
	}

}
