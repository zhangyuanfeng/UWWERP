package com.bpt.ui.view.physical.Contract.postcontract;

/*
 * 新增 old contract 类型的contract
 * 
 */
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddPostContractWindow extends Window {

	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;
	private TextField ContractRefValue;
	private TextField statusValue;
	private OptionGroup roleValue;
	private DateField contractDateValue;
	private DateField offerConfirmationDateValue;
	private ComboBox contractTypeValue;
	private ComboBox CounterpartyValue;
	private ComboBox offerCounterpartyValue;
	private ComboBox regardCounterpartyValue;
	private ComboBox ICounterpartyValue;
	private ComboBox SCounterpartyValue;
	private ComboBox TraderValue;
	private ComboBox BrokerValue;
	private TextField CounterpartyRefValue;
	private ComboBox OperationUserValue;
	private TextField ciqDueDateValue;
	private TextArea paymentTermsRemarksValue;
	private TextArea additionalRemarksValue;
	private TextArea strategyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox TeamValue;
	private BeanItemContainer<CompanyTeam> TeamContainer;
	private Button saveBtn;

	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private UserMemeberService userMemeberService;

	private Contract contract;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
		initData();
	}

	public void initUI() {
		setWidth("1300px");
		center();
		setModal(true);
		setCaption(StringConstants.ADD_POST_CONTRACT);
		Panel panel=new Panel();
		setContent(panel);
		// 主布局用来放置erppanel
		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		// 新增信息布局
		ERPPanel erpPanel = buildEditMainInfo();
		mainLayout.addComponent(erpPanel);
		// 保存按钮
		saveBtn = new Button(StringConstants.SAVE_CONTRACT);
		saveBtn.setIcon(FontAwesome.SAVE);
		saveBtn.addStyleName("erp-btn erp-primary");
		erpPanel.addHeaderComponents(saveBtn);
	}

	public void initEvent() {
		saveBtn.addClickListener(e -> {
			// 验证
			if (!check())
				return;
			// 保存
			save();
			// 保存后界面跳转,及刷新
			saveAfter();
		});
		// 输入项的类型判断
		valueChangeEvent();
	}

	// 必输项判断
	public Boolean check() {
		if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (CounterpartyValue.getValue() == null || CounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Contract Counterparyt can not be null");
			return false;
		}
		if (contractTypeValue.getValue() == null || contractTypeValue.getValue().equals("")) {
			NotificationUtil.error("Contract Type can not be null");
			return false;
		}
		if (TraderValue.getValue() == null || TraderValue.getValue().equals("")) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}
		if (TeamValue.getValue() == null) {
			NotificationUtil.error("Int. BU can not be null");
			return false;
		}
		if (PaymentTermsValue.getValue() == null || PaymentTermsValue.getValue().equals("")) {
			NotificationUtil.error("PaymentTermsValue can not be null");
			return false;
		}

		return true;
	}

	// 保存
	public void save() {
		contract.setContractId(ContractRefValue.getValue());
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setCreateBy(getCurrentUser());
		contract.setCreateTime(new Date());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

		if (ICounterpartyValue.getValue() != null)
			contract.setShipCounterpartyId((Company) ICounterpartyValue.getValue());

		if (SCounterpartyValue.getValue() != null)
			contract.setInvoiceCounterpartyId((Company) SCounterpartyValue.getValue());

		if (TraderValue.getValue() != null)
			contract.setTraderId((User) TraderValue.getValue());

		contract.setOperationUserId(getCurrentUser());

		if (BrokerValue.getValue() != null)
			contract.setBroker((Company) BrokerValue.getValue());

		if (PaymentTermsValue.getValue() != null)
			contract.setPaymentTermId((Item) PaymentTermsValue.getValue());

		if (additionalRemarksValue.getValue() == null || additionalRemarksValue.getValue().equals(""))
			contract.setAdditionalRemarks(null);
		else
			contract.setAdditionalRemarks(additionalRemarksValue.getValue());
		if (OperationUserValue.getValue() != null)
			contract.setOperationUserId((User) OperationUserValue.getValue());

		if (CounterpartyRefValue.getValue() != null)
			contract.setCounterpartyRef(CounterpartyRefValue.getValue());
		else
			contract.setCounterpartyRef(null);

		if (offerConfirmationDateValue.getValue() == null || offerConfirmationDateValue.equals(""))
			contract.setOfferConfirmationDate(null);
		else
			contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue());

		if (ciqDueDateValue.getValue() == null || ciqDueDateValue.getValue().equals(""))
			contract.setCiqDueDate(null);
		else
			contract.setCiqDueDate(Integer.parseInt(ciqDueDateValue.getValue()));

		if (paymentTermsRemarksValue.getValue() == null || paymentTermsRemarksValue.getValue().equals(""))
			contract.setPaymentTermsRemarks(null);
		else
			contract.setPaymentTermsRemarks(paymentTermsRemarksValue.getValue());

		// Strategy
		if (strategyValue.getValue() == null || strategyValue.getValue().equals(""))
			contract.setStrategy(null);
		else
			contract.setStrategy(strategyValue.getValue());
		// Offer Counterparty
		if (offerCounterpartyValue.getValue() != null)
			contract.setOfferCounterparty((Company) offerCounterpartyValue.getValue());

		if (paymentDueDatePre.getValue() == null && paymentDueDateTxt.getValue().equals(""))
			contract.setPaymentDueDate(null);
		else
			contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());

		// contract.setCostCenter((CompanyTeam) TeamValue.getValue());
		if (TeamValue.getValue() != null) {
			contract.setCostCenter((CompanyTeam) TeamValue.getValue());
		}
		
		Item Status = new Item();
		Status.setId(ItemConstants.CONTRACT_STATUS_OLDDRAFT);
		// 保存
		contract = contractService.save(contract);

		ContractShipmentEvent createEvent = new ContractShipmentEvent();
		createEvent.setContract(contract);
		Item createItem = new Item();
		createItem.setId(ItemConstants.ITEM_CONTRACT);
		createEvent.setEventId(createItem);
		createEvent.setEventName("Contract Create");
		createEvent.setEventTime(new Date());
		createEvent.setParamenterUpdateNeed(1);
		contractShipmentEventService.save(createEvent, null);
	}

	public void saveAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(PostContractDetailView.POSTCONTRACTDETAIL_VIEW);
		PostContractDetailView view = (PostContractDetailView) UI.getCurrent().getNavigator().getCurrentView();
		view.initData(contract);
	}

	private void initData() {
		contract = new Contract();
		contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_OLDDRAFT));

		ContractRefValue.clear();
		if (contract.getContractId() != null)
			ContractRefValue.setValue(contract.getContractId());

		roleValue.clear();
		if (contract.getRoleId() != null)
			roleValue.setValue(contract.getRoleId());

		statusValue.clear();
		if (contract.getStatusId() != null)
			statusValue.setValue(contract.getStatusId().getStatusName());

		offerCounterpartyValue.clear();
		if (contract.getOfferCounterparty() != null)
			offerCounterpartyValue.setValue(contract.getOfferCounterparty());

		contractTypeValue.clear();
		if (contract.getContractTypeId() != null)
			contractTypeValue.setValue(contract.getContractTypeId());

		offerConfirmationDateValue.clear();
		if (contract.getContractDate() != null)
			offerConfirmationDateValue.setValue(contract.getContractDate());

		BrokerValue.clear();
		if (contract.getBroker() != null)
			BrokerValue.setValue(contract.getBroker());

		regardCounterpartyValue.clear();
		if (contract.getRegardCounterpartyId() != null)
			regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());

		ICounterpartyValue.clear();
		if (contract.getInvoiceCounterpartyId() != null)
			ICounterpartyValue.setValue(contract.getInvoiceCounterpartyId());

		SCounterpartyValue.clear();
		if (contract.getShipCounterpartyId() != null)
			SCounterpartyValue.setValue(contract.getShipCounterpartyId());

		CounterpartyValue.clear();
		if (contract.getCounterpartyId() != null)
			CounterpartyValue.setValue(contract.getCounterpartyId());

		OperationUserValue.setValue(getCurrentUser());

		additionalRemarksValue.clear();
		if (contract.getAdditionalRemarks() != null)
			additionalRemarksValue.setValue(contract.getAdditionalRemarks());

		strategyValue.clear();
		if (contract.getStrategy() != null)
			strategyValue.setValue(contract.getStrategy());

		paymentTermsRemarksValue.clear();
		if (contract.getPaymentTermsRemarks() != null)
			paymentTermsRemarksValue.setValue(contract.getPaymentTermsRemarks());

		PaymentTermsValue.clear();
		if (contract.getPaymentTermId() != null)
			PaymentTermsValue.setValue(contract.getPaymentTermId().getName());

		TraderValue.clear();
		if (contract.getTraderId() != null)
			TraderValue.setValue(contract.getTraderId());
		else
			TraderValue.setValue(getCurrentUser());

		ciqDueDateValue.clear();
		if (contract.getCiqDueDate() != null)
			ciqDueDateValue.setValue(contract.getCiqDueDate().toString());

		CounterpartyRefValue.clear();
		if (contract.getCounterpartyRef() != null)
			CounterpartyRefValue.setValue(contract.getCounterpartyRef());
		// Edit.setEnabled(true);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void valueChangeEvent() {
		ContractRefValue.addValueChangeListener(e -> {
			try {
				ContractRefValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ContractRefValue.setValidationVisible(true);
			}
		});

		roleValue.addValueChangeListener(e -> {
			try {
				roleValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				roleValue.setValidationVisible(true);
			}
		});

		contractTypeValue.addValueChangeListener(e -> {
			try {
				contractTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractTypeValue.setValidationVisible(true);
			}
		});

		TeamValue.addValueChangeListener(e -> {
			try {
				if (TeamValue.isRequired()) {
					TeamValue.validate();
				}
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				TeamValue.setValidationVisible(true);
			}
		});

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
			}
		});

		TraderValue.addValueChangeListener(e -> {
			if (TraderValue.getValue() == null) {
				TeamContainer.removeAllItems();
				return;
			}

			// 由trader找到人员所在组
			List<CompanyTeam> teamList = userMemeberService
					.findTeamByUserAndDepartmentName((User) TraderValue.getValue(), "Business Department");
			TeamContainer.removeAllItems();
			TeamContainer.addAll(teamList);
			// trader所在的组是否为空，为空TeamContainer制空，不为空则判断
			if (teamList.size() <= 0) {
				TeamValue.setValue(null);
				TeamContainer.removeAllItems();
			} else {
				int i=0;
				int j=0;
				//遍历trader所在的组，如果Int. BU的当前值包含在组中，则不作修改，否则制空，同时重新添加traderlist到Int. BU的container中
				for (CompanyTeam companyTeam : teamList) {
					if (TeamValue.getValue() != null) {
						CompanyTeam ccompanyTeam = (com.bpt.entity.CompanyTeam) TeamValue.getValue();
						if (!companyTeam.getName().equals(ccompanyTeam.getName())) {
							j++;
							continue;
						}else
							i++;
					}
				}
				//j大于零且i等于零，说名当前Int. BU值没有包含在trader所在的组中，需重新添加
				if(j>0 && i==0){
					TeamValue.setValue(null);
					TeamContainer.removeAllItems();
					TeamContainer.addAll(teamList);
				}
				
			}

			// 设置标题
			for (CompanyTeam team : teamList) {
				String teamNmae = StringUtils.ObjectToString(team.getName());
				String companyCode = "";
				if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
					companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

				TeamValue.setItemCaption(team, teamNmae + "(" + companyCode + ")");
			}
		});

		offerCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) offerCounterpartyValue.getValue();
			if (company != null) {
				CounterpartyValue.setValue(company);
			}
		});

		CounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) CounterpartyValue.getValue();
			if (company != null) {
				SCounterpartyValue.setValue(company);
				ICounterpartyValue.setValue(company);
				regardCounterpartyValue.setValue(company);
			}
		});

		SCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) SCounterpartyValue.getValue();
			if (company != null) {
				ICounterpartyValue.setValue(company);
			}
		});
	}

	private ERPPanel buildEditMainInfo() {
		// 自定义面板
		ERPPanel panel = new ERPPanel();
		panel.setHeader("Main Detail");
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.addStyleName("erp-form");
		panel.addBodyContent(mainInfo); // 添加grid
		mainInfo.setSpacing(true);
		mainInfo.setSizeFull();

		// ****************************** Line 1 *****************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCE);
		ContractReference.addStyleName("erp-form-label");
		ContractRefValue = new TextField();
		ContractRefValue.setRequired(true);
		ContractRefValue.setRequiredError("Contract Reference can not be null");
		ContractRefValue.addStyleName("erp-form-control");

		// Role
		Label Role = new Label(StringConstants.BUY_SELL);
		Role.addStyleName("erp-form-label");
		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.addStyleName("horizontal");
		roleValue.setRequired(true);
		roleValue.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setItemCaptionPropertyId("name");

		// Status
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-form-label");
		statusValue = new TextField();
		statusValue.setEnabled(false);
		statusValue.addStyleName("erp-form-control");

		// ****************************** Line 2 *****************************
		// Offer Counterparty
		Label offerCounterparty = new Label(StringConstants.Offer_Counterparty);
		offerCounterparty.addStyleName("erp-form-label");
		offerCounterpartyValue = new ComboBox();
		offerCounterpartyValue.addStyleName("erp-form-control");
		List<Company> offerCounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(offerCounterpartyValueList);
		offerCounterpartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		offerCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerCounterpartyValue.setItemCaptionPropertyId("companyCode");

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.Contract_Counterparty);
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		CounterpartyValue.setRequired(true);
		CounterpartyValue.setRequiredError("Contract Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");

		// LC issuer
		Label Scounterparty = new Label(StringConstants.LC_Counterparty);
		Scounterparty.addStyleName("erp-form-label");
		SCounterpartyValue = new ComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		List<Company> SCounterpartyValueList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(SCounterpartyValueList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);
		SCounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		SCounterpartyValue.setItemCaptionPropertyId("companyCode");

		// ****************************** Line 3 *****************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.Settlement_Counterparty);
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		List<Company> ICounterpartyValueList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(ICounterpartyValueList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);
		ICounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ICounterpartyValue.setItemCaptionPropertyId("companyCode");

		// Regard as Counterparty
		Label regardCounterparty = new Label(StringConstants.Regard_as_Counterpart);
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置公司的显示的标题
		// 设置模式
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = company.getCompanyNameCn() == null || company.getCompanyNameCn().equals("")
					? company.getCompanyName() : company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}

		// Broker
		Label Broker = new Label(StringConstants.Broker);
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);
		BrokerValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BrokerValue.setItemCaptionPropertyId("companyCode");

		// ****************************** Line 4 *****************************
		// Contract Date:
		Label ContractDate = new Label(StringConstants.Contract_Date);
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		contractDateValue.setValue(new Date());

		// Offer Confirmation Date
		Label offerConfirmationDate = new Label(StringConstants.Offer_Confirmation_Date);
		offerConfirmationDate.addStyleName("erp-form-label");
		offerConfirmationDateValue = new DateField();
		offerConfirmationDateValue.addStyleName("erp-form-control");
		offerConfirmationDateValue.setDateFormat("yyyy-MM-dd");

		// Contract Type
		Label ContractType = new Label(StringConstants.Contract_Type);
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

		// ****************************** Line 5 *****************************
		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.Counterparty_Ref);
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");

		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));

		// CIQ Due Date
		Label ciqDueDateLabel = new Label(StringConstants.CIQ_Due_Date);
		ciqDueDateLabel.addStyleName("erp-form-label");
		ciqDueDateValue = new TextField();
		ciqDueDateValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The CIQ Due Date is a positive Integer."));
		ciqDueDateValue.addStyleName("erp-form-control");

		// ****************************** Line 6 *****************************
		// Trader
		Label Trader = new Label(StringConstants.Trader);
		Trader.addStyleName("erp-form-label");

		TraderValue = new ComboBox();
		TraderValue.setRequired(true);
		TraderValue.setRequiredError("Trader can not be null.");
		TraderValue.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");

		// Cost Center
		Label CostCenter = new Label(StringConstants.Int_BU);
		CostCenter.addStyleName("erp-form-label");
		TeamValue = new ComboBox();
		TeamValue.addStyleName("erp-form-control");
		TeamValue.setRequired(true);
		TeamValue.setRequiredError("Int. BU can not be null.");
		TeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		TeamValue.setContainerDataSource(TeamContainer);
		TeamValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER);
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.addStyleName("erp-form-control");
		OperationUserValue.setRequired(true);
		OperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findTraderAndOperationUser();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(OperationUserValue, 5, 5);

		// ****************************** Line 7 *****************************
		// PaymentDueDate
		Label paymentDueDate = new Label(StringConstants.Payment_Due_Date);
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("200px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.setWidth("80px");
		paymentDueDatePre.setNullSelectionItemId("");
		// 设置模式
		paymentDueDatePre.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		paymentDueDatePre.addItem("LD");
		paymentDueDatePre.setItemCaption("LD", StringConstants.LD);
		paymentDueDatePre.addItem("CD");
		paymentDueDatePre.setItemCaption("CD", StringConstants.CD);
		paymentDueDatePre.addItem("DD");
		paymentDueDatePre.setItemCaption("DD", StringConstants.DD);

		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("100px");
		paymentDueDateLayout.addComponents(paymentDueDatePre, paymentDueDateTxt);

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-form-label");

		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.addStyleName("erp-form-control");
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Terms can not be null.");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");

		// ****************************** Line 8 *****************************
		// Payment Terms Remarks
		Label paymentTermsRemarksLabel = new Label(StringConstants.Payment_Terms_Remarks);
		paymentTermsRemarksLabel.addStyleName("erp-form-label");
		paymentTermsRemarksValue = new TextArea();
		paymentTermsRemarksValue.setHeight("60px");
		paymentTermsRemarksValue.setWidth("100%");
		// paymentTermsRemarksValue.addStyleName("erp-form-control");

		// ****************************** Line 9 *****************************
		// Strategy
		Label strategyLabel = new Label(StringConstants.Strategy);
		strategyLabel.addStyleName("erp-form-label");
		strategyValue = new TextArea();
		strategyValue.setHeight("60px");
		strategyValue.setWidth("100%");
		// strategyValue.addStyleName("erp-form-control");

		// ****************************** Line 10 *****************************
		// Additional Remarks
		Label additionalRemarksLabel = new Label(StringConstants.Additional_Remarks);
		additionalRemarksLabel.addStyleName("erp-form-label");
		additionalRemarksValue = new TextArea();
		additionalRemarksValue.setHeight("60px");
		additionalRemarksValue.setWidth("100%");
		// additionalRemarksValue.addStyleName("erp-form-control");

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(ContractRefValue, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(roleValue, 3, 0);
		mainInfo.addComponent(statusLabel, 4, 0);
		mainInfo.addComponent(statusValue, 5, 0);
		mainInfo.addComponent(offerCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterpartyValue, 1, 1);
		mainInfo.addComponent(Counterparty, 2, 1);
		mainInfo.addComponent(CounterpartyValue, 3, 1);
		mainInfo.addComponent(Scounterparty, 4, 1);
		mainInfo.addComponent(SCounterpartyValue, 5, 1);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(ICounterpartyValue, 1, 2);
		mainInfo.addComponent(regardCounterparty, 2, 2);
		mainInfo.addComponent(regardCounterpartyValue, 3, 2);
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(BrokerValue, 5, 2);
		mainInfo.addComponent(ContractDate, 0, 3);
		mainInfo.addComponent(contractDateValue, 1, 3);
		mainInfo.addComponent(offerConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDateValue, 3, 3);
		mainInfo.addComponent(ContractType, 4, 3);
		mainInfo.addComponent(contractTypeValue, 5, 3);
		mainInfo.addComponent(CounterpartyRef, 0, 4);
		mainInfo.addComponent(CounterpartyRefValue, 1, 4);
		mainInfo.addComponent(ciqDueDateLabel, 2, 4);
		mainInfo.addComponent(ciqDueDateValue, 3, 4);
		mainInfo.addComponent(Trader, 0, 5);
		mainInfo.addComponent(TraderValue, 1, 5);
		mainInfo.addComponent(CostCenter, 2, 5);
		mainInfo.addComponent(TeamValue, 3, 5);
		mainInfo.addComponent(paymentDueDate, 0, 6);
		mainInfo.addComponent(paymentDueDateLayout, 1, 6);
		mainInfo.addComponent(PaymentTerms, 2, 6);
		mainInfo.addComponent(PaymentTermsValue, 3, 6);
		mainInfo.addComponent(paymentTermsRemarksLabel, 0, 7);
		mainInfo.addComponent(paymentTermsRemarksValue, 1, 7, 5, 7);
		mainInfo.addComponent(strategyLabel, 0, 8);
		mainInfo.addComponent(strategyValue, 1, 8, 5, 8);
		mainInfo.addComponent(additionalRemarksLabel, 0, 9);
		mainInfo.addComponent(additionalRemarksValue, 1, 9, 5, 9);
		return panel;
	}

}
