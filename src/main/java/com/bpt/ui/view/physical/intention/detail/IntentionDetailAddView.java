package com.bpt.ui.view.physical.intention.detail;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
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
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@SpringView(name = IntentionDetailAddView.INTENTION_ADD)
public class IntentionDetailAddView extends CustomComponent implements BaseView {

	public final static String INTENTION_ADD = "intentionAdd";

	private Contract contract;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private LongTermContractService longTermContractService;

	private TextField intentionRef = new TextField();
	private OptionGroup roleValue = new OptionGroup();
	private ErpComboBox counterpartyBox = new ErpComboBox();
	private ComboBox traderBox = new ComboBox();
	private ErpComboBox brokerBox = new ErpComboBox();
	private ComboBox regardCounterpartyValue;
	private Label resourceMonthLabel;
	private DateField resourceMonthDateField = new DateField();
	private ComboBox paymentTermBox = new ComboBox();
	private DateField offerDateDateField = new DateField();
	private TextField statusValue = new TextField();
	private TextField commissionRateValue = new TextField();
	private Button submitBtn;
	private ConfirmButton cancelBtn = new ConfirmButton();
	private ComboBox profitCenterBox = new ComboBox();
	private Label contractDeadLineLabel;
	private DateField contractDeadLine = new DateField();
	
	private ComboBox contractTypeValue = new ComboBox();;
	private ComboBox longTermContractValue = new ComboBox();
	
	private Label longTermContractLabel;
	private BeanItemContainer<LongTermContract> longTermContractContainer;; 
	
	// 自定义容器
	// private ERPPanel infoPanel;

	public IntentionDetailAddView() {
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
		infoPanel.setHeader(StringConstants.New_Offer);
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

		// 意向号
		Label ContractReference = new Label(StringConstants.OFFER_REF);
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRef = new TextField();
		intentionRef.setEnabled(false);
		ContractReference.addStyleName("erp-form-label");
		intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);

		// 合同角色
		Label roleLabel = new Label(StringConstants.BUY_SELL);
		ContractReference.addStyleName("erp-form-label");
		infoGrid.addComponent(roleLabel, 2, 0);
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
		infoGrid.addComponent(roleValue, 3, 0);

		roleValue.addValueChangeListener((e) -> {
			Item it = (Item) roleValue.getValue();
			if (it.getName().equals("Buy")) {
				infoGrid.removeComponent(4, 3);
				infoGrid.removeComponent(5, 3);
				contractDeadLineLabel.setVisible(false);
				contractDeadLine.setVisible(false);
				
				resourceMonthLabel.setVisible(true);
				resourceMonthDateField.setVisible(true);
				infoGrid.addComponent(resourceMonthLabel, 4, 3);
				infoGrid.addComponent(resourceMonthDateField, 5, 3);
				
			} else {
				infoGrid.removeComponent(4, 3);
				infoGrid.removeComponent(5, 3);
				resourceMonthLabel.setVisible(false);
				resourceMonthDateField.setVisible(false);
				resourceMonthDateField.setValue(new Date());
				
				contractDeadLineLabel.setVisible(true);
				contractDeadLine.setVisible(true);
				infoGrid.addComponent(contractDeadLineLabel, 4, 3);
				infoGrid.addComponent(contractDeadLine, 5, 3);
			}

		});

		// Status
		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-form-label");
		infoGrid.addComponent(status, 4, 0);
		statusValue = new TextField();
		statusValue.addStyleName("erp-form-control");
		statusValue.setEnabled(false);
		infoGrid.addComponent(statusValue, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label(StringConstants.Offer_Counterparty);
		counterpartyLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ErpComboBox();
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Offer Counterparty can not be null.");
		counterpartyBox.addStyleName("erp-form-control");
		List<Company> CounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		infoGrid.addComponent(counterpartyBox, 1, 1);

		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		infoGrid.addComponent(traderLabel, 2, 1);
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
		infoGrid.addComponent(traderBox, 3, 1);

		// Counterparty
		Label priceCenterLabel = new Label(StringConstants.ProfitCenter);
		priceCenterLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(priceCenterLabel, 4, 1);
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
		infoGrid.addComponent(profitCenterBox, 5, 1);

		// Offer Date
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE);
		offerDateLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(offerDateLabel, 2, 2);
		offerDateDateField = new DateField();
		offerDateDateField.setValue(new Date());
		offerDateDateField.addStyleName("erp-form-control");
		offerDateDateField.setRequired(true);
		offerDateDateField.setRequiredError("Offer Date can not be null.");
		infoGrid.addComponent(offerDateDateField, 3, 2);

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(paymentTermLabel, 4, 2);
		paymentTermBox = new ComboBox();
		paymentTermBox.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(PaymentTermsValueList);
		paymentTermBox.setRequired(true);
		paymentTermBox.setRequiredError("Payment Type can not be null.");
		paymentTermBox.setContainerDataSource(paymentTermContainer);
		paymentTermBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(paymentTermBox, 5, 2);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		infoGrid.addComponent(brokerLabel, 0, 2);
		brokerLabel.addStyleName("erp-form-label");
		brokerBox = new ErpComboBox();
		brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		infoGrid.addComponent(brokerBox, 1, 2);
		
		brokerBox.addValueChangeListener(e->{
			Company broker = (Company) brokerBox.getValue();
			if(broker!=null && broker.getCommissionRate()!= null){
				commissionRateValue.setValue(broker.getCommissionRate());
			}else{
				commissionRateValue.setValue("");
			}
		});
		
		//commissionRate
		Label commissionRateLabel = new Label(StringConstants.commission_rate);
		commissionRateLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(commissionRateLabel, 0, 3);	
		
		commissionRateValue= new TextField();
		commissionRateValue.addStyleName("erp-form-control");
		infoGrid.addComponent(commissionRateValue, 1, 3);	
				
		// Regard As ，Required
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		regardCounterparty.addStyleName("erp-form-label");
		infoGrid.addComponent(regardCounterparty, 2, 3);

		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		infoGrid.addComponent(regardCounterpartyValue, 3, 3);
		regardCounterpartyValue.setRequired(true);
		regardCounterpartyValue.setRequiredError("Regard Counterparty can not be null.");
		List<Company> regardCounterpartyValueList = companyService.findActiveByCompanyTypeId(334);
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置模式
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = StringUtils.isTrimEmpty(company.getCompanyNameCn()) ? company.getCompanyName()
					: company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}

		// Resource Month
		resourceMonthLabel = new Label(StringConstants.Resource_Month);
		infoGrid.addComponent(resourceMonthLabel, 4, 3);
		resourceMonthLabel.addStyleName("erp-form-label");
		resourceMonthLabel.setVisible(false);
		resourceMonthDateField = new DateField();
		resourceMonthDateField.setResolution(Resolution.MONTH);
		resourceMonthDateField.addStyleName("erp-form-control");
		resourceMonthDateField.setVisible(false);
		resourceMonthDateField.setRequired(true);
		resourceMonthDateField.setRequiredError("Resource Month can not be null.");
		resourceMonthDateField.setValue(new Date());
		infoGrid.addComponent(resourceMonthDateField, 5, 3);
		
		contractDeadLineLabel = new Label(StringConstants.CONTRACT_DEADLINE);
		contractDeadLineLabel.addStyleName("erp-form-label");
		contractDeadLineLabel.setVisible(false);
		contractDeadLine = new DateField();
		contractDeadLine.addStyleName("erp-form-control");
		contractDeadLine.setVisible(false);
		contractDeadLine.setRequired(true);
		contractDeadLine.setRequiredError("Contract Sign Deadline can not be null.");
		
		Label contractTypeLabel = new Label(StringConstants.Offer_Type);
		infoGrid.addComponent(contractTypeLabel, 0, 4);
		contractTypeLabel.addStyleName("erp-form-label");
		
		contractTypeValue = new ComboBox();
		contractTypeValue.addStyleName("erp-form-control");
		infoGrid.addComponent(contractTypeValue, 1, 4);
		contractTypeValue.setRequired(true);
		contractTypeValue.setRequiredError("Offer Type can not be null.");
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_CONTRACT_TYPE);
		List<Item> contractTypeList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> contractTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");
//		contractTypeValue.setValue(contract.getContractTypeId());

		contractTypeValue.addValueChangeListener(e -> {
			boolean visible = false;
			if (contractTypeValue.getValue() != null) {
				Item type = (Item) contractTypeValue.getValue();

				if (type.getName().startsWith("LTC")) {
					visible = true;
				}
			}

			longTermContractLabel.setVisible(visible);
			longTermContractValue.setVisible(visible);
			longTermContractValue.setRequired(visible);

			Contract tmp = new Contract();

			if (counterpartyBox.getValue() != null)
				tmp.setCounterpartyId((Company) counterpartyBox.getValue());

			List<LongTermContract> longTermContractList = longTermContractService.findByContractAndConfirmStatus(tmp);
			longTermContractContainer.removeAllItems();
			longTermContractContainer.addAll(longTermContractList);
		});
		
		longTermContractLabel = new Label("Long Term Contract:");
		longTermContractLabel.addStyleName("erp-form-label");
		longTermContractValue = new ComboBox();
		longTermContractValue.addStyleName("erp-form-control");
		longTermContractValue.setRequiredError("Long Term Contract can not be null.");

		longTermContractContainer = new BeanItemContainer<LongTermContract>(LongTermContract.class);
		longTermContractValue.setContainerDataSource(longTermContractContainer);
		longTermContractValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		longTermContractValue.setItemCaptionPropertyId("counterpartyRef");
		longTermContractValue.setNullSelectionAllowed(false);
		
		infoGrid.addComponent(longTermContractLabel, 2, 4);
		infoGrid.addComponent(longTermContractValue, 3, 4);
		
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
			if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
				NotificationUtil.show("Role can not be null");
				return;
			}
			
			if (((Item)roleValue.getValue()).getName().equals("Buy")) {
				resourceMonthDateField.validate();
			}else{
				contractDeadLine.validate();
			}
			
			if (counterpartyBox.getValue() == null) {
				NotificationUtil.show("Offer Counterparty can not be null");
				return;
			}

			if (traderBox.getValue() == null) {
				NotificationUtil.show("Trader can not be null");
				return;
			}

			if (offerDateDateField.getValue() == null) {
				NotificationUtil.show("OfferDate can not be null");
				return;
			}

			if (profitCenterBox.getValue() == null) {
				NotificationUtil.show("Profit Center can not be null");
				return;
			}

			if (regardCounterpartyValue.getValue() == null) {
				NotificationUtil.show("Regard Counterparty can not be null");
				return;
			}
			
			if(contractTypeValue.getValue() == null) {
				NotificationUtil.show("Offer Type can not be null");
				return;
			}
			
			if(paymentTermBox.getValue() == null) {
				NotificationUtil.show("Payment Type can not be null");
				return;
			}
			
			longTermContractValue.validate();

			contract = new Contract();
			contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));
			contract.setRoleId((Item) roleValue.getValue());
			if (contract.getRoleId().getName().equals("Buy") && resourceMonthDateField.getValue() == null) {
				NotificationUtil.show("Resource Month can not be null");
				return;
			}
			Date rsMonth = resourceMonthDateField.getValue();
			contract.setContractId(contractService.findOfferSequeue(contract.getRoleId(), rsMonth));
			
			contract.setContractSignDeadline(contractDeadLine.getValue());

			contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));
			contract.setOfferCounterparty((Company) counterpartyBox.getValue());
			CompanyTeam team = new CompanyTeam();
			team.setId(24);
			contract.setCostCenter(team);
			contract.setTraderId((User) traderBox.getValue());
			contract.setOfferDate(offerDateDateField.getValue());
			contract.setProfitCenter((CompanyTeam) profitCenterBox.getValue());
			contract.setPaymentTermId((Item) paymentTermBox.getValue());
			contract.setBroker((Company) brokerBox.getValue());
			contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
			contract.setCreateBy(getCurrentUser());
			contract.setCreateTime(new Date());
			contract.setOperationUserId(getCurrentUser());
			contract.setCommissionRate(commissionRateValue.getValue());
			
			contract.setContractTypeId((Item) contractTypeValue.getValue());
			Item type = (Item) contractTypeValue.getValue();

			if (type.getName().startsWith("LTC")) {
				contract.setLongTermContract((LongTermContract) longTermContractValue.getValue());
			} else {
				contract.setLongTermContract(null);
			}
			
			contract = contractService.save(contract);
			submitAfter();
		});

		cancelBtn.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
		});

	}

	private User getCurrentUser() {

		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	public void submitAfter() {
		UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
		IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.initData(contract);
		// table刷新
		IntentionView intentionView = context.getBean(IntentionView.class);
		intentionView.refresh();
	}

	@Override
	public String getPathName() {
		return "New Offer";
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
