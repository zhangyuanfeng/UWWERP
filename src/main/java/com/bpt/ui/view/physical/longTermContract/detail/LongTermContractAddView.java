package com.bpt.ui.view.physical.longTermContract.detail;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractStatus;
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
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.longTermContract.LongTermContractDetail;
import com.bpt.ui.view.physical.longTermContract.LongTermContractView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = LongTermContractAddView.LONGTERMCONTRACT_ADD)
public class LongTermContractAddView extends CustomComponent implements BaseView {

	public final static String LONGTERMCONTRACT_ADD = "longTermContractAdd";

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
	@Autowired
	private ApplicationContext context;

	private TextField ltContractRefTxt;
	private ComboBox intBuBox;
	private BeanItemContainer<CompanyTeam> intBuContainer;
	private ErpComboBox counterpartyBox;
	private TextField statusTxt;
	private ComboBox traderBox;
	private TextField operatorTxt;
	private ErpComboBox brokerBox;
	private DateField contractDateField;
	private DateField contractExpiredDateField;
	private TextField quantityTxt;
	private ComboBox quantityUnitBox;
	private ErpComboBox regardAsBox;
	private TextField counterpartyRefTxt;
	private TextArea additionalRemarksTxt;
	private ComboBox roleBox;

	private Button submitBtn;
	private ConfirmButton cancelBtn = new ConfirmButton();

	public LongTermContractAddView() {
	}

	// 初始化
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 自定义容器
		ERPPanel infoPanel = new ERPPanel();
		infoPanel.setHeader(StringConstants.New_LongTermContract);
		mainLayout.addComponent(infoPanel);

		GridLayout infoGrid = buildGridLayout();
		infoPanel.addBodyContent(infoGrid);

		HorizontalLayout btnLayout = buildBtnLayout();
		infoPanel.addHeaderComponents(btnLayout);
	}

	public GridLayout buildGridLayout() {
		// gridview
		GridLayout infoGrid = new GridLayout(6, 8);
		infoGrid.setSizeFull();
		infoGrid.setSpacing(true);
		infoGrid.addStyleName("erp-form");

		// 长协合同号
		Label ltContractRefLabel = new Label(StringConstants.LongTermContract_ref);
		ltContractRefLabel.addStyleName("erp-form-label");
		ltContractRefTxt = new TextField();
		ltContractRefTxt.addStyleName("erp-form-control");
		ltContractRefTxt.setEnabled(false);

		// 状态
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-form-label");
		statusTxt = new TextField();
		statusTxt.addStyleName("erp-form-control");
		statusTxt.setEnabled(false);

		// 对手方
		Label counterpartyLabel = new Label(StringConstants.LongTermContract_Counterparty);
		counterpartyLabel.addStyleName("erp-form-label");
		counterpartyBox = new ErpComboBox();
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Long Term Contract Counterparty can not be null.");
		counterpartyBox.addStyleName("erp-form-control");
		List<Company> counterpartyList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> counterpartyContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyContainer.addAll(counterpartyList);
		counterpartyBox.setContainerDataSource(counterpartyContainer);

		counterpartyBox.addValueChangeListener(e -> {
			try {
				counterpartyBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				counterpartyBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// 中介方
		Label brokerLabel = new Label(StringConstants.LongTermContract_broker);
		brokerLabel.addStyleName("erp-form-label");
		brokerBox = new ErpComboBox();
		brokerBox.setRequired(true);
		brokerBox.setRequiredError("Long Term Contract Broker can not be null.");
		brokerBox.addStyleName("erp-form-control");
		List<Company> brokerList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> brokerContainer = new BeanItemContainer<Company>(Company.class);
		brokerContainer.addAll(brokerList);
		brokerBox.setContainerDataSource(brokerContainer);

		brokerBox.addValueChangeListener(e -> {
			try {
				brokerBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				brokerBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// 实际买家/等同效力方
		Label regardAsLabel = new Label(StringConstants.LongTermContract_regardAs);
		regardAsLabel.addStyleName("erp-form-label");
		regardAsBox = new ErpComboBox();
		regardAsBox.setRequired(true);
		regardAsBox.setRequiredError("Long Term Contract Regard As can not be null.");
		regardAsBox.addStyleName("erp-form-control");
		List<Company> regardAsList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId());
		BeanItemContainer<Company> regardAsContainer = new BeanItemContainer<Company>(Company.class);
		regardAsContainer.addAll(regardAsList);
		regardAsBox.setContainerDataSource(regardAsContainer);

		regardAsBox.addValueChangeListener(e -> {
			try {
				regardAsBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				regardAsBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// Counterparty Ref.
		Label counterpartyRefLabel = new Label(StringConstants.COUNTERPARY_REF);
		counterpartyRefLabel.addStyleName("erp-form-label");
		counterpartyRefTxt = new TextField();
		counterpartyRefTxt.setRequired(true);
		counterpartyRefTxt.setRequiredError("CounterParty Ref can not be null");
		counterpartyRefTxt.addStyleName("erp-form-control");

		// 交易员
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-form-label");
		traderBox = new ComboBox();
		traderBox.setRequired(true);
		traderBox.setRequiredError("Trader can not be null.");
		traderBox.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		traderBox.setContainerDataSource(TraderValueContainer);
		traderBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderBox.setItemCaptionPropertyId("userid");

		// 业务部门
		Label intBuLabel = new Label(StringConstants.ProfitCenter);
		intBuLabel.addStyleName("erp-form-label");
		intBuBox = new ComboBox();
		intBuBox.setRequired(true);
		intBuBox.setRequiredError("Profit center can not be null.");
		intBuBox.addStyleName("erp-form-control");
		intBuContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		intBuBox.setContainerDataSource(intBuContainer);
		intBuBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		if (!ObjectUtils.isEmpty(TraderValueList)) {
			traderBox.select(TraderValueList.get(0));

			intBuContainer.removeAllItems();
			List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(TraderValueList.get(0),
					"Business Department");

			if (!ObjectUtils.isEmpty(teamList)) {
				intBuContainer.addAll(teamList);

				// 设置标题
				for (CompanyTeam team : teamList) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

					intBuBox.setItemCaption(team, teamNmae + "(" + companyCode + ")");
				}

				intBuBox.select(teamList.get(0));
			}
		}

		traderBox.addValueChangeListener(e -> {
			try {
				traderBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				traderBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}

			intBuContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {
				// costCenterBox.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(user,
						"Business Department");

				intBuContainer.removeAllItems();
				intBuContainer.addAll(teamList);

				// trader所在的组是否为空，为空TeamContainer制空，不为空则判断
				if (teamList.size() <= 0) {
					intBuBox.setValue(null);
					intBuContainer.removeAllItems();
				} else {
					int i = 0;
					int j = 0;
					// 遍历trader所在的组，如果Int.
					// BU的当前值包含在组中，则不作修改，否则制空，同时重新添加traderlist到Int.
					// BU的container中
					for (CompanyTeam companyTeam : teamList) {
						if (intBuBox.getValue() != null) {
							CompanyTeam ccompanyTeam = (com.bpt.entity.CompanyTeam) intBuBox.getValue();
							if (!companyTeam.getName().equals(ccompanyTeam.getName())) {
								j++;
								continue;
							} else
								i++;
						}
					}
					// j大于零且i等于零，说名当前Int. BU值没有包含在trader所在的组中，需重新添加
					if (j > 0 && i == 0) {
						intBuBox.setValue(null);
						intBuContainer.removeAllItems();
						intBuContainer.addAll(teamList);
					}

				}

				// 设置标题
				for (CompanyTeam team : teamList) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

					intBuBox.setItemCaption(team, teamNmae + "(" + companyCode + ")");
				}

				if (!ObjectUtils.isEmpty(teamList)) {
					intBuBox.setValue(teamList.get(0));
				}
			}
		});

		intBuBox.addValueChangeListener(e -> {
			try {
				intBuBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				intBuBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// 合同签署日
		Label contractDateLabel = new Label(StringConstants.LongTermContract_Date);
		contractDateLabel.addStyleName("erp-form-label");
		contractDateField = new DateField();
		contractDateField.setDateFormat("yyyy-MM-dd");
		contractDateField.setValue(new Date());
		contractDateField.addStyleName("erp-form-control");
		contractDateField.setRequired(true);
		contractDateField.setRequiredError("Long Term Contract Date can not be null.");

		contractDateField.addValueChangeListener(e -> {
			try {
				contractDateField.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractDateField.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// 合同有效期
		Label contractExpiredDateLabel = new Label(StringConstants.LongTermContractExpired_Date);
		contractExpiredDateLabel.addStyleName("erp-form-label");
		contractExpiredDateField = new DateField();
		contractExpiredDateField.setDateFormat("yyyy-MM-dd");
		contractExpiredDateField.setValue(new Date());
		contractExpiredDateField.addStyleName("erp-form-control");
		contractExpiredDateField.setRequired(true);
		contractExpiredDateField.setRequiredError("Long Term Contract Expired Date can not be null.");

		contractExpiredDateField.addValueChangeListener(e -> {
			try {
				contractExpiredDateField.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractExpiredDateField.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		// 操作员
		Label operatorLabel = new Label(StringConstants.OPERATION_USER);
		operatorLabel.addStyleName("erp-form-label");
		operatorTxt = new TextField();
		operatorTxt.setValue(getCurrentUser().getUserid());
		operatorTxt.setEnabled(false);

		// 长协重量
		Label quantityLabel = new Label(StringConstants.QUANTITY);
		operatorLabel.addStyleName("erp-form-label");
		quantityTxt = new TextField();
		quantityTxt.addStyleName("erp-form-control");
		quantityTxt.setRequired(true);
		quantityTxt.setRequiredError("Quantity can not be null.");
		quantityTxt.addValidator(new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$",
				"The Quantity is a BigDecimal and has 1-2 decimal places."));
		quantityTxt.addValueChangeListener(e -> {
			try {
				quantityTxt.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityTxt.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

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

		Item WMT = itemService.findByItemGroupAndName(unitValueGroup, "WMT");
		quantityUnitBox.select(WMT);

		quantityUnitBox.addValueChangeListener(e -> {
			try {
				quantityUnitBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityUnitBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});
		
		Label roleLabel = new Label(StringConstants.Contract_Role);
		roleLabel.addStyleName("erp-control-label");
		roleBox = new ComboBox();
		roleBox.addStyleName("erp-form-control");
		roleBox.setRequired(true);
		roleBox.setRequiredError("Contract Role can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleBox.setContainerDataSource(roleValueContainer);
		roleBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleBox.setItemCaptionPropertyId("name");
		roleBox.setNullSelectionAllowed(false);

		Label additionalRemarksLabel = new Label("Additional Remarks");
		additionalRemarksLabel.addStyleName("erp-form-label");
		additionalRemarksTxt = new TextArea();
		additionalRemarksTxt.addStyleName("erp-form-control");
		additionalRemarksTxt.setWidth("100%");
		additionalRemarksTxt.setHeight("60px");
		additionalRemarksTxt.addValidator(
				new StringLengthValidator("The Additional Remarksmust be 0-255 characters.", 0, 255, true));
		additionalRemarksTxt.addValueChangeListener(e -> {
			try {
				additionalRemarksTxt.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				additionalRemarksTxt.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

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
		infoGrid.addComponent(roleLabel, 4, 4);
		infoGrid.addComponent(roleBox, 5, 4);
		
		infoGrid.addComponent(additionalRemarksLabel, 0, 5);
		infoGrid.addComponent(additionalRemarksTxt, 1, 5, 5, 5);

		return infoGrid;
	}

	// 操作按钮
	private HorizontalLayout buildBtnLayout() {
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-dark erp-mr-5");
		btnLayout.addComponent(submitBtn);
		btnLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_RIGHT);

		cancelBtn = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
		cancelBtn.addStyleName("erp-btn erp-secondary");
		btnLayout.addComponent(cancelBtn);
		btnLayout.setComponentAlignment(cancelBtn, Alignment.MIDDLE_LEFT);
		return btnLayout;
	}

	private void initEvent() {
		// 提交按钮的点击事件
		submitBtn.addClickListener(e -> {

			submitBtn.setEnabled(false);

			try {
				intBuBox.validate();
				counterpartyBox.validate();
				traderBox.validate();
				brokerBox.validate();
				contractDateField.validate();
				contractExpiredDateField.validate();
				quantityTxt.validate();
				regardAsBox.validate();
				counterpartyRefTxt.validate();
				additionalRemarksTxt.validate();
				roleBox.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				intBuBox.setValidationVisible(true);
				counterpartyBox.setValidationVisible(true);
				traderBox.setValidationVisible(true);
				brokerBox.setValidationVisible(true);
				contractDateField.setValidationVisible(true);
				contractExpiredDateField.setValidationVisible(true);
				quantityTxt.setValidationVisible(true);
				regardAsBox.setValidationVisible(true);
				counterpartyRefTxt.setValidationVisible(true);
				additionalRemarksTxt.setValidationVisible(true);
				roleBox.setValidationVisible(true);
				submitBtn.setEnabled(true);
				return;
			}

			if (roleBox.getValue() == null) {
				NotificationUtil.error("Contract Role can not be null");
				return;
			}
			
			longTermContract = new LongTermContract();

			longTermContract.setLtContractRef(longTermContractService.findLongTermContractSequeue());

			longTermContract.setStatus(contractStatusService.findById(ItemConstants.LONG_TERM_CONTRACT_STATUS_DRAFT));

			User operator = userService.findByUserid(operatorTxt.getValue());
			longTermContract.setOperator(operator);

			longTermContract.setContractCreateDate(new Date());

			if (counterpartyBox.getValue() != null)
				longTermContract.setCounterparty((Company) counterpartyBox.getValue());

			if (intBuBox.getValue() != null)
				longTermContract.setIntBu((CompanyTeam) intBuBox.getValue());

			if (traderBox.getValue() != null)
				longTermContract.setTrader((User) traderBox.getValue());

			if (brokerBox.getValue() != null)
				longTermContract.setBroker((Company) brokerBox.getValue());

			if (contractDateField.getValue() != null)
				longTermContract.setContractDate(contractDateField.getValue());

			if (contractExpiredDateField.getValue() != null)
				longTermContract.setContractExpiredDate(contractExpiredDateField.getValue());

			if (!quantityTxt.getValue().equals(""))
				longTermContract.setQuantity(new BigDecimal(quantityTxt.getValue()));

			if (quantityUnitBox.getValue() != null)
				longTermContract.setQuantityUnit((Item) quantityUnitBox.getValue());

			if (regardAsBox.getValue() != null)
				longTermContract.setRegardAs((Company) regardAsBox.getValue());
			
			if(roleBox.getValue()!=null) {
				longTermContract.setRole((Item) roleBox.getValue());
			}

			longTermContract.setCounterpartyRef(counterpartyRefTxt.getValue());

			longTermContract.setAdditionalRemarks(additionalRemarksTxt.getValue());

			ContractStatus status = new ContractStatus();
			status.setId(ItemConstants.LONG_TERM_CONTRACT_STATUS_DRAFT);

			longTermContract.setStatus(status);

			longTermContractService.save(longTermContract);

			submitAfter();
		});

		cancelBtn.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
		});
	}

	private User getCurrentUser() {

		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	public void submitAfter() {
		UI.getCurrent().getNavigator().navigateTo(LongTermContractDetail.LONGTERMCONTRACT_DETAIL);
		LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.initData(longTermContract);

		// table刷新
		LongTermContractView longTermContractView = context.getBean(LongTermContractView.class);
		longTermContractView.refresh();
	}

	@Override
	public String getPathName() {
		return "New Long Term Contract";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.PLUS;
	}

	@Override
	public String getViewName() {
		return LONGTERMCONTRACT_ADD;
	}

	@Override
	public String getParentViewName() {
		return LongTermContractView.LONGTERMCONTRACT_VIEW;
	}

}