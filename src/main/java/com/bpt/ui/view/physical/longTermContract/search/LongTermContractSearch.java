package com.bpt.ui.view.physical.longTermContract.search;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.longTermContract.LongTermContractView;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextArea;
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
	private TextField statusTxt;
	private ComboBox traderBox;
	private TextField operatorTxt;
	private ComboBox brokerBox;
	private DateField contractDateField;
	private DateField contractExpiredDateField;
	private TextField quantityTxt;
	private ComboBox quantityUnitBox;
	private ComboBox regardAsBox;
	private TextField counterpartyRefTxt;
	
	private Button ensurebtn;

	private LongTermContract longTermContract;
	@Autowired
	private LongTermContractService longTermContractService;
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
		infoGrid.addComponent(ltContractRefLabel, 0, 0);
		infoGrid.addComponent(ltContractRefTxt, 1, 0);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-form-label");
		statusTxt = new TextField();
		statusTxt.addStyleName("erp-form-control");
		statusTxt.setEnabled(false);

		// 对手方
		Label counterpartyLabel = new Label(StringConstants.LongTermContract_Counterparty);
		counterpartyLabel.addStyleName("erp-form-label");
		counterpartyBox = new ComboBox();
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Long Term Contract Counterparty can not be null.");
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
		regardAsBox.setRequired(true);
		regardAsBox.setRequiredError("Long Term Contract Regard As can not be null.");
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
		traderBox.setRequired(true);
		traderBox.setRequiredError("Trader can not be null.");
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
		intBuBox.setRequired(true);
		intBuBox.setRequiredError("Int. BU can not be null.");
		intBuBox.addStyleName("erp-form-control");
		List<CompanyTeam> teamList = userMemberService.findTeamByDepartmentName("Business Department");
		BeanItemContainer<CompanyTeam> intBuContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		intBuContainer.addAll(teamList);
		intBuBox.setContainerDataSource(intBuContainer);
		intBuBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		// 合同签署日
		Label contractDateLabel = new Label(StringConstants.LongTermContract_Date);
		contractDateLabel.addStyleName("erp-form-label");
		contractDateField = new DateField();
		contractDateField.setValue(new Date());
		contractDateField.addStyleName("erp-form-control");
		contractDateField.setRequired(true);
		contractDateField.setRequiredError("Long Term Contract Date can not be null.");

		// 合同有效期
		Label contractExpiredDateLabel = new Label(StringConstants.LongTermContractExpired_Date);
		contractExpiredDateLabel.addStyleName("erp-form-label");
		contractExpiredDateField = new DateField();
		contractExpiredDateField.setValue(new Date());
		contractExpiredDateField.addStyleName("erp-form-control");
		contractExpiredDateField.setRequired(true);
		contractExpiredDateField.setRequiredError("Long Term Contract Expired Date can not be null.");

		// 操作员
		Label operatorLabel = new Label(StringConstants.OPERATION_USER);
		operatorLabel.addStyleName("erp-form-label");
		operatorTxt = new TextField();
		operatorTxt.addStyleName("erp-form-control");

		// 长协重量
		Label quantityLabel = new Label(StringConstants.QUANTITY);
		operatorLabel.addStyleName("erp-form-label");
		quantityTxt = new TextField();
		quantityTxt.addStyleName("erp-form-control");

		// 重量单位
		Label quantityUnitLabel = new Label(StringConstants.Unit);
		quantityUnitLabel.addStyleName("erp-control-label");
		quantityUnitBox = new ComboBox();
		quantityUnitBox.addStyleName("erp-form-control");
		quantityUnitBox.setRequired(true);
		quantityUnitBox.setRequiredError("Unit can not be null.");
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

		Item WMT = itemService.findByItemGroupAndName(unitValueGroup, "WMT");
		quantityUnitBox.select(WMT);

		infoGrid.addComponent(ltContractRefLabel, 0, 0);
		infoGrid.addComponent(ltContractRefTxt, 1, 0);
		infoGrid.addComponent(statusLabel, 4, 0);
		infoGrid.addComponent(statusTxt, 5, 0);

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
		infoGrid.addComponent(contractDateField, 1, 3);
		infoGrid.addComponent(contractExpiredDateLabel, 2, 3);
		infoGrid.addComponent(contractExpiredDateField, 3, 3);
		infoGrid.addComponent(operatorLabel, 4, 3);
		infoGrid.addComponent(operatorTxt, 5, 3);

		infoGrid.addComponent(quantityLabel, 0, 4);
		infoGrid.addComponent(quantityTxt, 1, 4);
		infoGrid.addComponent(quantityUnitLabel, 2, 4);
		infoGrid.addComponent(quantityUnitBox, 3, 4);

		return infoGrid;
	}

	public void initData(LongTermContractRequest longTermContractRequest) {
		this.longTermContractRequest = longTermContractRequest;
	}

}
