package com.bpt.ui.view.physical.Contract.MainDetail;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.util.NotificationUtil;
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
import com.vaadin.v7.shared.ui.datefield.Resolution;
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
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = ContractDetailAddView.CONTRACT_ADD)
public class ContractDetailAddView extends CustomComponent implements BaseView {

	public final static String CONTRACT_ADD = "contractAdd";

	private Contract contract;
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
	@Autowired
	private LongTermContractService longTermContractService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	ApplicationContext context;
	@Autowired
	private ApplicationConfiguration appConfig ;
	
	
	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;
	private Button Edit;
	private Label ContractRefValue;
	private Label statusValue;
	private Label resourceMonthLabel;
	private OptionGroup roleValue;
	private DateField contractDateValue;
	private DateField offerConfirmationDateValue;
	private DateField paymentDueDateDte;
	private DateField resourceMonthDateField;
	private ComboBox contractTypeValue;
	private ErpComboBox CounterpartyValue;
	private ErpComboBox offerCounterpartyValue;
	private ComboBox regardCounterpartyValue;
	private ErpComboBox ICounterpartyValue;
	private ErpComboBox SCounterpartyValue;
	private ComboBox TraderValue;
	private ErpComboBox BrokerValue;
	private TextField CounterpartyRefValue;
	private ComboBox OperationUserValue;
	private Label LongTermContract;
	private ComboBox longTermContractValue;
	// private TextField demurrageRateValue;
	private TextField ciqDueDateValue;
	// private TextField turntimeValue;
	private TextArea paymentTermsRemarksValue;
	private TextArea additionalRemarksValue;
	private ComboBox PaymentTermsValue;
	private AddCommodityWindow addShipPartyWindow;
	private ComboBox profitCenterBox;
	private BeanItemContainer<CompanyTeam> TeamContainer;
	private BeanItemContainer<LongTermContract> longTermContractContainer;
	private Label paymentDueDate;
	private Label signer;
	private TextField signerValue;
	private Label contractLanguage;
	private TextField contractLanguageValue;
	private Label applicableLaw;
	private TextField applicableLawValue;
	private Label arbitrationPlace;
	private TextField arbitrationPlaceValue;
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 主信息布局
		ERPPanel panel = buildEditMainInfo();
		mainLayout.addComponent(panel);

		// 保存按钮
		Edit = new Button(StringConstants.SAVE_CONTRACT);
		Edit.setEnabled(true);
		Edit.setIcon(FontAwesome.SAVE);
		Edit.addStyleName("erp-btn erp-primary");
		panel.addHeaderComponents(Edit);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private boolean check() {
		if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (CounterpartyValue.getValue() == null || CounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Contract Counterparyt can not be null");
			return false;
		}
		if (regardCounterpartyValue.getValue() == null || regardCounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Regards Counterparyt can not be null");
			return false;
		}
		if (contractTypeValue.getValue() == null || contractTypeValue.getValue().equals("")) {
			NotificationUtil.error("Contract Type can not be null");
			return false;
		}

		Item type = (Item) contractTypeValue.getValue();
		if (type.getName().startsWith("LTC")) {
			if (longTermContractValue.getValue() == null) {
				NotificationUtil.error("Long Term Contract can not be null");
				return false;
			}
		}

		if (TraderValue.getValue() == null || TraderValue.getValue().equals("")) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}
		
		if (OperationUserValue.getValue() == null || OperationUserValue.getValue().equals("")) {
			NotificationUtil.error("Operation User can not be null");
			return false;
		}
		if (PaymentTermsValue.getValue() == null || PaymentTermsValue.getValue().equals("")) {
			NotificationUtil.error("PaymentTermsValue can not be null");
			return false;
		}

		//
		if ((paymentDueDatePre.getValue().equals("DD") && paymentDueDateDte.getValue() == null)
				|| (!paymentDueDatePre.getValue().equals("DD") && paymentDueDateTxt.getValue().equals(""))) {
			NotificationUtil.error(paymentDueDate.getValue() + " can not be null.");
			return false;
		}

		Item role = (Item) roleValue.getValue();
		if (role.getName().equals("Buy")) {
			if (resourceMonthDateField.getValue() == null) {
				NotificationUtil.error("Resource Month can not be null");
				return false;
			}
		}

		if(ciqDueDateValue.getValue()==null){
			NotificationUtil.error("CIQ Due Date can not be null");
			return false;
		}
		
		if(profitCenterBox.getValue()==null){
			NotificationUtil.error("Profit Center can not be null");
			return false;
		}
		
		return true;
	}

	private void initEvent() {
		Edit.addClickListener(e -> {
			// 验证
			if (!check())
				return;
			// 保存
			UpdateMainInfo();
			// 跳转
			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(contract);
			// 保存之后刷新contract主界面的数据
			ContractView contractView = context.getBean(ContractView.class);
			contractView.refresh();
		});

		roleValue.addValueChangeListener(e -> {
			try {
				roleValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				roleValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});

		contractTypeValue.addValueChangeListener(e -> {
			try {
				contractTypeValue.validate();
				Edit.setEnabled(true);
				Company company = (Company) CounterpartyValue.getValue();
				if (company != null) {
					SCounterpartyValue.setValue(company);
				}
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractTypeValue.setValidationVisible(true);
				Edit.setEnabled(false);
			}
		});

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
				Edit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
				Edit.setEnabled(false);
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
			}
		});

		SCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) SCounterpartyValue.getValue();
			if (company != null) {
				ICounterpartyValue.setValue(company);
			}
		});

	}

	private void initData() {
		contract = new Contract();
		contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractDraft));

		ContractRefValue.setValue(StringConstants.AUTO_GENERATION);
		if (contract.getContractId() != null)
			ContractRefValue.setValue(contract.getContractId());

		//roleValue.clear();
		roleValue.setValue(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem());

		statusValue.setValue("");
		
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

		paymentTermsRemarksValue.clear();
		if (contract.getPaymentTermsRemarks() != null)
			paymentTermsRemarksValue.setValue(contract.getPaymentTermsRemarks());

		signerValue.clear();
		if(contract.getSigner()!=null) {
			signerValue.setValue(contract.getSigner());
		}
		
		contractLanguageValue.clear();
		if(contract.getContractLanguage()!=null) {
			contractLanguageValue.setValue(contract.getContractLanguage());
		}
		
		applicableLawValue.clear();
		if(contract.getApplicableLaw()!=null) {
			applicableLawValue.setValue(contract.getApplicableLaw());
		}
		
		arbitrationPlaceValue.clear();
		if(contract.getArbitrationPlace()!=null) {
			arbitrationPlaceValue.setValue(contract.getArbitrationPlace());
		}
		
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

	private ERPPanel buildEditMainInfo() {

		List<Company> companyList = new ArrayList<>();
		for(String c:appConfig.getEquivalentIntLe()){
			companyList.add(companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));

		}
		// 自定义面板
		ERPPanel panel = new ERPPanel();
		panel.setHeader(StringConstants.Main_Detail);

		GridLayout mainInfo = new GridLayout(6, 11);
		mainInfo.addStyleName("erp-form");
		panel.addBodyContent(mainInfo);
		mainInfo.setSpacing(true);
		mainInfo.setWidth("100%");

		// ****************************** Line 1 *****************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE + ":");
		ContractReference.addStyleName("erp-form-label");
		ContractRefValue = new Label();
		ContractRefValue.setEnabled(false);
		ContractRefValue.addStyleName("erp-form-label");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_BUY_SELL + ":");
		Role.addStyleName("erp-form-label");
		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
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
		roleValue.addStyleName("horizontal");

		// Status
		Label statusLabel = new Label(StringConstants.CONTRACT_STATUS + ":");
		statusLabel.addStyleName("erp-form-label");
		statusValue = new Label();
		statusValue.setEnabled(false);
		statusValue.addStyleName("erp-form-label");

		// ****************************** Line 2 *****************************
		// Offer Counterparty
		Label offerCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY + ":");
		offerCounterparty.addStyleName("erp-form-label");
		offerCounterpartyValue = new ErpComboBox();
		offerCounterpartyValue.addStyleName("erp-form-control");
		BeanItemContainer<Company> offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(companyList);
		offerCounterpartyValue.setContainerDataSource(offerCounterpartyValueContainer);


		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY + ":");
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ErpComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		CounterpartyValue.setRequired(true);
		CounterpartyValue.setRequiredError("Contract Counterparty can not be null.");
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(companyList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);

		
		CounterpartyValue.addValueChangeListener(e -> {
			Contract tmp = new Contract();
			
			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());
			
			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());
			
			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		// LC issuer
		Label Scounterparty = new Label(StringConstants.LC_BENEFICIARY + ":");
		Scounterparty.addStyleName("erp-form-label");
		roleValue.addValueChangeListener((e) -> {
			if (roleValue.getValue() == null)
				return;
			Item role = (Item) roleValue.getValue();
			if (role.getId() == ItemConstants.ITEM_ROLE_SELLER) {
				Scounterparty.setValue(StringConstants.LC_ISSUER + ":");
			} else {
				Scounterparty.setValue(StringConstants.LC_BENEFICIARY + ":");
			}

			Item it = (Item) roleValue.getValue();
			if (roleValue.getValue() == null)
				return;
			if (it.getName().equals("Buy")) {
				resourceMonthLabel.setVisible(true);
				resourceMonthDateField.setVisible(true);
			} else {
				resourceMonthLabel.setVisible(false);
				resourceMonthDateField.setVisible(false);
				resourceMonthDateField.setValue(new Date());
			}

		});

		SCounterpartyValue = new ErpComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(companyList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);


		// ****************************** Line 3 *****************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY + ":");
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ErpComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(companyList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);

		
		ICounterpartyValue.addValueChangeListener(e -> {
			Contract tmp = new Contract();
			
			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());
			
			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());
			
			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		// Regard as Counterparty
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY + ":");
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		regardCounterpartyValue.setRequired(true);
		regardCounterpartyValue.setRequiredError("Regard Counterparty can not be null.");
		List<Company> regardCompanys = new ArrayList<>();
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RYL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RGL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_SC,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_BP,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_BPT,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_PSU,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_EMTAL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RGL_FUJIAN,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_XDL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_DIANGANG,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_WUBO,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCompanys);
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
		Label Broker = new Label(StringConstants.BROKER + ":");
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ErpComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);

		// ****************************** Line 4 *****************************
		// Contract Date:
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE + ":");
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");
		contractDateValue.setValue(new Date());

		// Offer Confirmation Date
		Label offerConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE + ":");
		offerConfirmationDate.addStyleName("erp-form-label");
		offerConfirmationDateValue = new DateField();
		offerConfirmationDateValue.addStyleName("erp-form-control");
		offerConfirmationDateValue.setDateFormat("yyyy-MM-dd");
		
		//PorfitCenter
		Label profitCenterLabel = new Label(StringConstants.ProfitCenter);
		profitCenterLabel.addStyleName("erp-form-label");
		profitCenterBox = new ComboBox();
		profitCenterBox.setRequired(true);
		profitCenterBox.setRequiredError("Offer Counterparty can not be null.");
		profitCenterBox.addStyleName("erp-form-control");
		CompanyDepartment department = new CompanyDepartment();
		department.setId(ItemConstants.Business_Department);
		List<CompanyTeam> priceCenterValueList = companyTeamService.findByDepartment(department);
		BeanItemContainer<CompanyTeam> priceCenterValueContainer = new BeanItemContainer<CompanyTeam>(
				CompanyTeam.class);
		priceCenterValueContainer.addAll(priceCenterValueList);
		profitCenterBox.setContainerDataSource(priceCenterValueContainer);
		profitCenterBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		profitCenterBox.setItemCaptionPropertyId("name");
		
		roleValue.addValueChangeListener((e) -> {
			Item it = (Item) roleValue.getValue();
			if (roleValue.getValue() == null)
				return;
			if (it.getName().equals("Buy")) {
				resourceMonthLabel.setVisible(true);
				resourceMonthDateField.setVisible(true);
				
				companyList.clear();
				companyList.addAll(companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId()));
				
				regardCompanys.clear();
				regardCompanys.addAll(companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId()));
				
				offerCounterpartyValueContainer.removeAllItems();
				offerCounterpartyValueContainer.addAll(companyList);
				CounterpartyValueContainer.removeAllItems();
				CounterpartyValueContainer.addAll(companyList);
				SCounterpartyValueContainer.removeAllItems();
				SCounterpartyValueContainer.addAll(companyList);
				ICounterpartyValueContainer.removeAllItems();
				ICounterpartyValueContainer.addAll(companyList);
				regardCounterpartyValueContainer.removeAllItems();
				regardCounterpartyValueContainer.addAll(regardCompanys);
				
				// 设置标题
				List<Company> companyLists = regardCounterpartyValueContainer.getItemIds();
				for (Company company : companyLists) {
					String caption = company.getCompanyNameCn() == null || company.getCompanyNameCn().equals("")
							? company.getCompanyName() : company.getCompanyNameCn();
					regardCounterpartyValue.setItemCaption(company, caption);
				}
				
			} else {
				resourceMonthLabel.setVisible(false);
				resourceMonthDateField.setVisible(false);
				resourceMonthDateField.setValue(new Date());
				
				companyList.clear();
				for(String c:appConfig.getEquivalentIntLe()){
					companyList.add(companyService.findByCodeAndCompanyType(c, ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
				}
				
				regardCompanys.clear();
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RYL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RGL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_SC,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_BP,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_BPT,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_PSU,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_EMTAL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_RGL_FUJIAN,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_XDL,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_DIANGANG,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));

				regardCompanys.add(companyService.findByCodeAndCompanyType(StringConstants.CHINESE_WUBO,ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getItem()));
				
				offerCounterpartyValueContainer.removeAllItems();
				offerCounterpartyValueContainer.addAll(companyList);
				CounterpartyValueContainer.removeAllItems();
				CounterpartyValueContainer.addAll(companyList);
				SCounterpartyValueContainer.removeAllItems();
				SCounterpartyValueContainer.addAll(companyList);
				ICounterpartyValueContainer.removeAllItems();
				ICounterpartyValueContainer.addAll(companyList);
				regardCounterpartyValueContainer.removeAllItems();
				regardCounterpartyValueContainer.addAll(regardCompanys);
			}

		});
		
		profitCenterBox.addValueChangeListener((e)->{
			if(profitCenterBox.getValue()!=null) {
				CompanyTeam companyTeam = (CompanyTeam) profitCenterBox.getValue();
				if(companyTeam.getCostCenterCode().equals("1010406")) {
					signer.setVisible(true);
					signerValue.setVisible(true);
					contractLanguage.setVisible(true);
					contractLanguageValue.setVisible(true);
					applicableLaw.setVisible(true);
					applicableLawValue.setVisible(true);
					arbitrationPlace.setVisible(true);
					arbitrationPlaceValue.setVisible(true);
				}else {
					signer.setVisible(false);
					signerValue.setVisible(false);
					signerValue.clear();
					contractLanguage.setVisible(false);
					contractLanguageValue.setVisible(false);
					contractLanguageValue.clear();
					applicableLaw.setVisible(false);
					applicableLawValue.setVisible(false);
					applicableLawValue.clear();
					arbitrationPlace.setVisible(false);
					arbitrationPlaceValue.setVisible(false);
					arbitrationPlaceValue.clear();
				}
			}
			
			if(((CompanyTeam)profitCenterBox.getValue()).getId().intValue() != 26 && appConfig.getDefaultIntLE().getCompanyCode().equalsIgnoreCase("BP")) {
				companyList.clear();
				companyList.addAll(companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId()));
				
				roleValue.setEnabled(true);
				
				regardCompanys.clear();
				regardCompanys.addAll(companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId()));
				
				offerCounterpartyValueContainer.removeAllItems();
				offerCounterpartyValueContainer.addAll(companyList);
				CounterpartyValueContainer.removeAllItems();
				CounterpartyValueContainer.addAll(companyList);
				SCounterpartyValueContainer.removeAllItems();
				SCounterpartyValueContainer.addAll(companyList);
				ICounterpartyValueContainer.removeAllItems();
				ICounterpartyValueContainer.addAll(companyList);
				regardCounterpartyValueContainer.removeAllItems();
				regardCounterpartyValueContainer.addAll(regardCompanys);
				
				// 设置标题
				List<Company> companyLists = regardCounterpartyValueContainer.getItemIds();
				for (Company company : companyLists) {
					String caption = company.getCompanyNameCn() == null || company.getCompanyNameCn().equals("")
							? company.getCompanyName() : company.getCompanyNameCn();
					regardCounterpartyValue.setItemCaption(company, caption);
				}
			}else {
				companyList.clear();
				for(String c:appConfig.getEquivalentIntLe()){
					companyList.add(companyService.findByCode(c));
				}
				
				roleValue.setValue(ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getItem());
				roleValue.setEnabled(false);
				
				regardCompanys.clear();
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_RYL));
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_RGL));
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_SC));
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_JINGDIAN));
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_BPT));
				regardCompanys.add(companyService.findByCode(StringConstants.CHINESE_BP));
				
				offerCounterpartyValueContainer.removeAllItems();
				offerCounterpartyValueContainer.addAll(companyList);
				CounterpartyValueContainer.removeAllItems();
				CounterpartyValueContainer.addAll(companyList);
				SCounterpartyValueContainer.removeAllItems();
				SCounterpartyValueContainer.addAll(companyList);
				ICounterpartyValueContainer.removeAllItems();
				ICounterpartyValueContainer.addAll(companyList);
				regardCounterpartyValueContainer.removeAllItems();
				regardCounterpartyValueContainer.addAll(regardCompanys);
			}
			
		});

		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE + ":");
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
		contractTypeValue.addValueChangeListener(e -> {
			boolean visible = false;
			if (contractTypeValue.getValue() != null) {
				Item type = (Item) contractTypeValue.getValue();

				if (type.getName().startsWith("LTC")) {
					visible = true;
				}
			}

			LongTermContract.setVisible(visible);
			longTermContractValue.setVisible(visible);
			longTermContractValue.setRequired(visible);

			Contract tmp = new Contract();
			
			if (CounterpartyValue.getValue() != null)
				tmp.setCounterpartyId((Company) CounterpartyValue.getValue());
			
			if (ICounterpartyValue.getValue() != null)
				tmp.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());
			
			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});

		String typeValue = "";
		LongTermContract = new Label("Long Term Contract:");
		LongTermContract.addStyleName("erp-form-label");
		LongTermContract.setVisible(typeValue.startsWith("LTC"));
		longTermContractValue = new ComboBox();
		longTermContractValue.addStyleName("erp-form-control");
		longTermContractValue.setVisible(typeValue.startsWith("LTC"));
		longTermContractValue.setRequired(typeValue.startsWith("LTC"));
		longTermContractValue.setRequiredError("Long Term Contract can not be null.");

		longTermContractContainer = new BeanItemContainer<LongTermContract>(LongTermContract.class);
		longTermContractValue.setContainerDataSource(longTermContractContainer);
		longTermContractValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		longTermContractValue.setItemCaptionPropertyId("ltContractRef");
		longTermContractValue.setNullSelectionAllowed(false);

		longTermContractValue.addValueChangeListener(e -> {
			try {
				longTermContractValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				longTermContractValue.setValidationVisible(true);
			}
		});

		// ****************************** Line 5 *****************************
		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF + ":");
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");
		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));

		// CIQ Due Date
		Label ciqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR + ":");
		ciqDueDateLabel.addStyleName("erp-form-label");

		HorizontalLayout ciqLayout = new HorizontalLayout();
		ciqDueDateValue = new TextField();
		ciqDueDateValue.addStyleName("erp-form-control");
		ciqDueDateValue.setRequired(true);
		Label daysLabel = new Label("days");
		daysLabel.addStyleName("erp-form-label");
		ciqLayout.addComponents(ciqDueDateValue, daysLabel);
		// ****************************** Line 6 *****************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER + ":");
		Trader.addStyleName("erp-form-label");

		TraderValue = new ComboBox();
		TraderValue.addStyleName("erp-form-control");
		TraderValue.setRequired(true);
		TraderValue.setRequiredError("Trader can not be null.");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");


		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER + ":");
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.setEnabled(false);
		OperationUserValue.addStyleName("erp-form-control");
		OperationUserValue.setRequired(true);
		OperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		OperationUserValue.setValue(getCurrentUser());

		// ****************************** Line 7 *****************************

		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS + ":");
		PaymentTerms.addStyleName("erp-form-label");
		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Terms can not be null.");
		PaymentTermsValue.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");

		// PaymentDueDate
		paymentDueDate = new Label(StringConstants.Payment_Due_Date);
		paymentDueDate.addStyleName("erp-form-label");

		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("250px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.addStyleName("erp-form-control");
		paymentDueDatePre.setNullSelectionItemId("");
		paymentDueDatePre.setWidth("80px");
		// 设置模式
		paymentDueDatePre.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		paymentDueDatePre.addItem("DC");
		paymentDueDatePre.setItemCaption("DC", "after Custom Declaration");
		paymentDueDatePre.addItem("SD");
		paymentDueDatePre.setItemCaption("SD", "after Vessel Pass SG");
		paymentDueDatePre.addItem("LD");
		paymentDueDatePre.setItemCaption("LD", "after B/L Issue");
		paymentDueDatePre.addItem("CD");
		paymentDueDatePre.setItemCaption("CD", "after Contract");
		paymentDueDatePre.addItem("DD");
		paymentDueDatePre.setItemCaption("DD", "determine the date");
		paymentDueDatePre.select("DD");
		Item its = (Item) PaymentTermsValue.getValue();
		if (its != null) {
			if (its.getName().equals("L/C")) {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
				paymentDueDatePre.addItem("BD");
				paymentDueDatePre.setItemCaption("BD", "before Laycan Start");
				paymentDueDatePre.addItem("LP");
				paymentDueDatePre.setItemCaption("LP", "after load port documents");
			}
		} else {
			paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
		}

		PaymentTermsValue.addValueChangeListener(e -> {
			Item it = (Item) PaymentTermsValue.getValue();
			if (it != null) {
				if (it.getName().equals("L/C")) {
					paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
					if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
						paymentDueDatePre.removeItem("BD");
					}
					if (!paymentDueDatePre.getItemCaption("LP").equals("")) {
						paymentDueDatePre.removeItem("LP");
					}
				} else {
					paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE + ":");
					paymentDueDatePre.addItem("BD");
					paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
					paymentDueDatePre.addItem("LP");
					paymentDueDatePre.setItemCaption("LP", "after load port documents");
				}
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE + ":");
				if (!paymentDueDatePre.getItemCaption("BD").equals("")) {
					paymentDueDatePre.removeItem("BD");
				}
				if (!paymentDueDatePre.getItemCaption("LP").equals("")) {
					paymentDueDatePre.removeItem("LP");
				}
			}
		});

		VerticalLayout varyLayout = new VerticalLayout();
		Label dayLabel = new Label("days");
		if (paymentDueDatePre.getValue().equals("DD")) {
			dayLabel.setVisible(false);
		}
		paymentDueDateLayout.addComponents(paymentDueDatePre, varyLayout, dayLabel);

		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setVisible(false);
		paymentDueDateTxt.setWidth("80px");
		paymentDueDateTxt.setRequired(true);
		paymentDueDateTxt.addValidator(new RegexpValidator("^\\d{1,10}$", "The Days is a positive Integer."));

		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);

		paymentDueDateDte = new DateField();
		varyLayout.addComponent(paymentDueDateDte);
		varyLayout.setComponentAlignment(paymentDueDateDte, Alignment.MIDDLE_LEFT);
		paymentDueDateDte.setVisible(true);
		paymentDueDateDte.setRequired(true);
		paymentDueDateDte.setWidth("120px");
		paymentDueDateDte.setDateFormat("yyyy-MM-dd");
		paymentDueDateDte.setRequiredError("Date can not be null.");

		paymentDueDatePre.addValueChangeListener(e -> {
			if (paymentDueDatePre.getValue() != null) {
				if (paymentDueDatePre.getValue().equals("DD")) {
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					dayLabel.setVisible(false);
					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);
				} else if (paymentDueDatePre.getValue().equals("LD") || paymentDueDatePre.getValue().equals("CD")
						|| paymentDueDatePre.getValue().equals("BD") || paymentDueDatePre.getValue().equals("SD")
						|| paymentDueDatePre.getValue().equals("DC") || paymentDueDatePre.getValue().equals("LA")
						|| paymentDueDatePre.getValue().equals("LP")) {
					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);

					paymentDueDateTxt.setValue("");
					dayLabel.setVisible(true);
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}

		});
		// ****************************** Line 8 *****************************
		// Payment Terms Remarks
		Label paymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS + ":");
		paymentTermsRemarksLabel.addStyleName("erp-form-label");
		paymentTermsRemarksValue = new TextArea();
		paymentTermsRemarksValue.setHeight("60px");
		paymentTermsRemarksValue.setWidth("100%");
		// paymentTermsRemarksValue.addStyleName("erp-form-control");

		// ****************************** Line 9 *****************************

		// ****************************** Line 10 *****************************
		// Additional Remarks
		Label additionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS + ":");
		additionalRemarksLabel.addStyleName("erp-form-label");
		additionalRemarksValue = new TextArea();
		additionalRemarksValue.setHeight("60px");
		additionalRemarksValue.setWidth("100%");
		// additionalRemarksValue.addStyleName("erp-form-control");

		// Resource Month
		resourceMonthLabel = new Label(StringConstants.Resource_Month);
		resourceMonthLabel.addStyleName("erp-form-label");
		resourceMonthLabel.setVisible(false);
		resourceMonthDateField = new DateField();
		resourceMonthDateField.setResolution(Resolution.MONTH);
		resourceMonthDateField.addStyleName("erp-form-control");
		resourceMonthDateField.setVisible(false);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setValue(new Date());
		resourceMonthDateField.setRequiredError("Resource Month can not be null.");
		//
		signer = new Label(StringConstants.SIGNER + ":");
		signer.setVisible(false);
		signer.addStyleName("erp-form-label");
		signerValue = new TextField();
		signerValue.setVisible(false);
		
		//
		contractLanguage = new Label(StringConstants.CONTRACT_LANGUAGE + ":");
		contractLanguage.setVisible(false);
		contractLanguage.addStyleName("erp-form-label");
		contractLanguageValue = new TextField();
		contractLanguageValue.setVisible(false);
		
		//
		applicableLaw = new Label(StringConstants.APPLICABLE_LAW + ":");
		applicableLaw.setVisible(false);
		applicableLaw.addStyleName("erp-form-label");
		applicableLawValue = new TextField();
		applicableLawValue.setVisible(false);
		//
		arbitrationPlace = new Label(StringConstants.ARBITRATION_PLACE + ":");
		arbitrationPlace.setVisible(false);
		arbitrationPlace.addStyleName("erp-form-label");
		arbitrationPlaceValue = new TextField();
		arbitrationPlaceValue.setVisible(false);
		
		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(ContractRefValue, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(roleValue, 3, 0);
		mainInfo.addComponent(statusLabel, 4, 0);
		mainInfo.addComponent(statusValue, 5, 0);

		mainInfo.addComponent(offerCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterpartyValue, 1, 1);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDateValue, 3, 1);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractTypeValue, 5, 1);

		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(ICounterpartyValue, 1, 2);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(TraderValue, 3, 2);
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(BrokerValue, 5, 2);

		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(CounterpartyValue, 1, 3);
		mainInfo.addComponent(offerConfirmationDate, 2, 3);
		mainInfo.addComponent(offerConfirmationDateValue, 3, 3);
		mainInfo.addComponent(profitCenterLabel, 4, 3);
		mainInfo.addComponent(profitCenterBox, 5, 3);

		mainInfo.addComponent(regardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterpartyValue, 1, 4);
		mainInfo.addComponent(LongTermContract, 2, 4);
		mainInfo.addComponent(longTermContractValue, 3, 4);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(CounterpartyRefValue, 5, 4);

		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(SCounterpartyValue, 1, 5);
		mainInfo.addComponent(resourceMonthLabel, 2, 5);
		mainInfo.addComponent(resourceMonthDateField, 3, 5);
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(OperationUserValue, 5, 5);

		mainInfo.addComponent(PaymentTerms, 0, 6);
		mainInfo.addComponent(PaymentTermsValue, 1, 6);
		mainInfo.addComponent(paymentDueDate, 2, 6);
		mainInfo.addComponent(paymentDueDateLayout, 3, 6);
		mainInfo.addComponent(ciqDueDateLabel, 4, 6);
		mainInfo.addComponent(ciqLayout, 5, 6);

		mainInfo.addComponent(paymentTermsRemarksLabel, 0, 7);
		mainInfo.addComponent(paymentTermsRemarksValue, 1, 7, 5, 7);

		mainInfo.addComponent(additionalRemarksLabel, 0, 8);
		mainInfo.addComponent(additionalRemarksValue, 1, 8, 5, 8);

		mainInfo.addComponent(signer, 0, 9);
		mainInfo.addComponent(signerValue, 1, 9);		
		mainInfo.addComponent(contractLanguage, 2, 9);
		mainInfo.addComponent(contractLanguageValue, 3, 9);
		mainInfo.addComponent(applicableLaw, 4, 9);
		mainInfo.addComponent(applicableLawValue, 5, 9);
		
		mainInfo.addComponent(arbitrationPlace, 0, 10);
		mainInfo.addComponent(arbitrationPlaceValue, 1, 10);
		
		return panel;
	}

	// 保存主项信息
	private void UpdateMainInfo() {

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setTraderId((User) TraderValue.getValue());
		contract.setOperationUserId((User) OperationUserValue.getValue());
		contract.setPaymentTermId((Item) PaymentTermsValue.getValue());
		contract.setCreateBy(getCurrentUser());
		contract.setCreateTime(new Date());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		contract.setProfitCenter((CompanyTeam) profitCenterBox.getValue());

		Item type = (Item) contractTypeValue.getValue();

		if (type.getName().startsWith("LTC")) {
			contract.setLongTermContract((LongTermContract) longTermContractValue.getValue());
		} else {
			contract.setLongTermContract(null);
		}
		
		contract.setOfferCounterparty((Company) CounterpartyValue.getValue());
		contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue());
		contract.setSignedDate(offerConfirmationDateValue.getValue());
		//
		if (SCounterpartyValue.getValue() != null)
			contract.setShipCounterpartyId((Company) SCounterpartyValue.getValue());

		//
		if (ICounterpartyValue.getValue() != null)
			contract.setInvoiceCounterpartyId((Company) ICounterpartyValue.getValue());

		//
		if (BrokerValue.getValue() != null)
			contract.setBroker((Company) BrokerValue.getValue());

		//
		if (CounterpartyRefValue.getValue().equals(""))
			contract.setCounterpartyRef(null);
		else
			contract.setCounterpartyRef(CounterpartyRefValue.getValue());

		if (paymentDueDatePre.getValue().equals("DD")) {
			contract.setPaymentDueDate(paymentDueDatePre.getValue() + sdf.format(paymentDueDateDte.getValue()));
		} else {
			contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());
		}

		//
		if (PaymentTermsValue.getValue() != null)
			contract.setPaymentTermId((Item) PaymentTermsValue.getValue());

		//
		if (additionalRemarksValue.getValue() == null || additionalRemarksValue.getValue().equals(""))
			contract.setAdditionalRemarks(null);
		else
			contract.setAdditionalRemarks(additionalRemarksValue.getValue());

		// Offer Counterparty
		if (offerCounterpartyValue.getValue() != null)
			contract.setOfferCounterparty((Company) offerCounterpartyValue.getValue());

		//
		if (ciqDueDateValue.getValue() == null || ciqDueDateValue.getValue().equals(""))
			contract.setCiqDueDate(null);
		else
			contract.setCiqDueDate(Integer.parseInt(ciqDueDateValue.getValue()));

		//
		if (paymentTermsRemarksValue.getValue() == null || paymentTermsRemarksValue.getValue().equals(""))
			contract.setPaymentTermsRemarks(null);
		else
			contract.setPaymentTermsRemarks(paymentTermsRemarksValue.getValue());
		
		if(signerValue.getValue()==null|| signerValue.getValue().equals("")) {
			contract.setSigner(null);
		}else {
			contract.setSigner(signerValue.getValue());
		}
		
		if(contractLanguageValue.isEmpty()) {
			contract.setContractLanguage(null);
		}else {
			contract.setContractLanguage(contractLanguageValue.getValue());
		}
		
		if(applicableLawValue.isEmpty()) {
			contract.setApplicableLaw(null);
		}else {
			contract.setApplicableLaw(applicableLawValue.getValue());
		}
		
		if(arbitrationPlaceValue.isEmpty()) {
			contract.setArbitrationPlace(null);
		}else {
			contract.setArbitrationPlace(arbitrationPlaceValue.getValue());
		}

		CompanyTeam team = companyTeamService.findOne(24);
		contract.setCostCenter(team);

		Date rsMonth = resourceMonthDateField.getValue();
		contract.setContractId(contractService.findOfferSequeue(contract.getRoleId(), rsMonth));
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
		initData();
		// buildEditMainInfo();
		// Edit.addClickListener(e -> {
		// Edit.setEnabled(false);
		//
		// UpdateMainInfo();
		// UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
		// ContractDetail view = (ContractDetail)
		// UI.getCurrent().getNavigator().getCurrentView();
		// view.initData(contract);
		// });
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
