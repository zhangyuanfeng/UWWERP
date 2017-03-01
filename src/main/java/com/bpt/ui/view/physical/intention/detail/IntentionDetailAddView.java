package com.bpt.ui.view.physical.intention.detail;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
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
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@UIScope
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
	private UserMemeberService userMemberService;

	private TextField intentionRef;
	private ComboBox roleValue;
	private ComboBox counterpartyBox;
	private ComboBox traderBox;
	private ComboBox operationUserBox;
	private ComboBox brokerBox;
	private ComboBox paymentTermBox;
	private ComboBox costCenterBox;
	private DateField offerDateDateField;
	private TextField statusValue;
	private ComboBox offerTypeBox;
	private Button submitBtn;
	private Button cancelBtn;

	// 初始化数据
	private void initData() {
		contract = new Contract();
		contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));

		intentionRef.clear();
		if (contract.getContractId() != null)
			intentionRef.setValue(contract.getContractId());

		roleValue.clear();
		if (contract.getRoleId() != null)
			roleValue.setValue(contract.getRoleId());

		counterpartyBox.clear();
		if (contract.getCounterpartyId() != null)
			counterpartyBox.setValue(contract.getCounterpartyId());

		traderBox.clear();
		if (contract.getTraderId() != null)
			traderBox.setValue(contract.getTraderId());

		operationUserBox.clear();
		if (contract.getOperationUserId() != null)
			operationUserBox.setValue(contract.getOperationUserId());

		brokerBox.clear();
		if (contract.getBroker() != null)
			brokerBox.setValue(contract.getBroker());

		paymentTermBox.clear();
		if (contract.getPaymentTermId() != null)
			paymentTermBox.setValue(contract.getPaymentTermId());

		costCenterBox.clear();
		if (contract.getCostCenter() != null)
			costCenterBox.setValue(contract.getCostCenter());

		offerDateDateField.clear();
		if (contract.getOfferDate() != null)
			offerDateDateField.setValue(contract.getOfferDate());

		offerTypeBox.clear();
		if (contract.getOfferType() != null)
			offerTypeBox.setValue(contract.getOfferType());

		statusValue.clear();
		if (contract.getStatusId() != null)
			statusValue.setValue(contract.getStatusId().getStatusName());
	}

	// 初始化
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption("New Intention");
		setSizeFull();
		Panel panel = new Panel();
		panel.setSizeFull();
		setCompositionRoot(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		GridLayout infoGrid = buildGridLayout();
		mainLayout.addComponent(infoGrid);

		HorizontalLayout btnLayout = buildBtnLayout();
		mainLayout.addComponent(btnLayout);
	}

	// 表单信息
	private GridLayout buildGridLayout() {

		GridLayout infoGrid = new GridLayout(6, 8);
		infoGrid.setCaption("Intention Detail");
		infoGrid.setWidth("100%");
		infoGrid.setSpacing(true);

		// 意向号
		Label ContractReference = new Label("Intention Reference:");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRef = new TextField();
		intentionRef.setEnabled(false);
		infoGrid.addComponent(intentionRef, 1, 0);

		// 合同角色
		Label roleLabel = new Label("Role:");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleValue = new ComboBox();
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
		infoGrid.addComponent(roleValue, 3, 0);

		// Status
		Label status = new Label("Status");
		infoGrid.addComponent(status, 4, 0);
		// ContractStatus intentionStatus =
		// contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft);
		statusValue = new TextField();
		statusValue.setEnabled(false);
		infoGrid.addComponent(statusValue, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label("Counterparty:");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ComboBox();
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		counterpartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(counterpartyBox, 1, 1);

		// Cost Center
		Label costCenter = new Label("Cost Center");
		infoGrid.addComponent(costCenter, 2, 1);
		costCenterBox = new ComboBox();
		costCenterBox.setRequired(true);
		costCenterBox.setRequiredError("Cost Center can not be null.");
		List<CompanyTeam> costCenterList = userMemberService
				.findTeamByUser((User) VaadinSession.getCurrent().getAttribute(User.class.getName()));
		BeanItemContainer<CompanyTeam> costCenterContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		costCenterContainer.addAll(costCenterList);
		costCenterBox.setContainerDataSource(costCenterContainer);
		costCenterBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costCenterBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(costCenterBox, 3, 1);

		// Trader
		Label traderLabel = new Label("Trader:");
		infoGrid.addComponent(traderLabel, 4, 1);
		traderBox = new ComboBox();
		traderBox.setRequired(true);
		traderBox.setRequiredError("Trader can not be null.");
		List<User> TraderValueList = userService.findAll();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		traderBox.setContainerDataSource(TraderValueContainer);
		traderBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		traderBox.setItemCaptionPropertyId("userid");
		infoGrid.addComponent(traderBox, 5, 1);

		// Offer Type
		Label offerTypeLabel = new Label("Offer Type:");
		infoGrid.addComponent(offerTypeLabel, 0, 2);
		offerTypeBox = new ComboBox();
		offerTypeBox.setRequired(true);
		offerTypeBox.setRequiredError("Offer Type can not be null.");
		List<Item> OofferTypeList = itemService.findByGroup(ItemConstants.GROUP_OFFER_TYPE);
		BeanItemContainer<Item> offerTypeContainer = new BeanItemContainer<Item>(Item.class);
		offerTypeContainer.addAll(OofferTypeList);
		offerTypeBox.setContainerDataSource(offerTypeContainer);
		offerTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerTypeBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(offerTypeBox, 1, 2);

		// Offer Date
		Label offerDateLabel = new Label("Offer Date:");
		infoGrid.addComponent(offerDateLabel, 2, 2);
		offerDateDateField = new DateField();
		offerDateDateField.setRequired(true);
		offerDateDateField.setRequiredError("Offer Date can not be null.");
		infoGrid.addComponent(offerDateDateField, 3, 2);

		// Operation User
		Label operationUserLabel = new Label("Operation User:");
		infoGrid.addComponent(operationUserLabel, 4, 2);
		operationUserBox = new ComboBox();
		operationUserBox.setRequired(true);
		operationUserBox.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		operationUserBox.setContainerDataSource(OperationUserValueContainer);
		operationUserBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserBox.setItemCaptionPropertyId("userid");
		infoGrid.addComponent(operationUserBox, 5, 2);

		// Payment Type
		Label paymentTermLabel = new Label("Payment Type:");
		infoGrid.addComponent(paymentTermLabel, 0, 3);
		paymentTermBox = new ComboBox();
		List<Item> paymentTermList = itemService.findAll();
		BeanItemContainer<Item> paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(paymentTermList);
		paymentTermBox.setContainerDataSource(paymentTermContainer);
		paymentTermBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(paymentTermBox, 1, 3);

		// Broker
		Label brokerLabel = new Label("Broker:");
		infoGrid.addComponent(brokerLabel, 2, 3);
		brokerBox = new ComboBox();
		List<Company> BrokerValueList = companyService.findByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		brokerBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(brokerBox, 3, 3);

		return infoGrid;
	}

	// 操作按钮
	private HorizontalLayout buildBtnLayout() {
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		submitBtn = new Button("Submit");
		submitBtn.addStyleName("crm-btn crm-dark");
		submitBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);
		btnLayout.addComponent(submitBtn);

		cancelBtn = new Button("Cancel");
		cancelBtn.addStyleName("crm-btn crm-dark");
		cancelBtn.addStyleName(ValoTheme.BUTTON_PRIMARY);
		btnLayout.addComponent(cancelBtn);
		return btnLayout;
	}

	private void initEvent() {
		// 提交按钮的点击事件
		submitBtn.addClickListener(e -> {

			if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
				Notification.show("Role can not be null");
				return;
			}
			if (counterpartyBox.getValue() == null) {
				Notification.show("Counterparty can not be null");
				return;
			}

			if (costCenterBox.getValue() == null) {
				Notification.show("Cost Center can not be null");
				return;
			}

			if (traderBox.getValue() == null) {
				Notification.show("Trader can not be null");
				return;
			}
			if (offerTypeBox.getValue() == null) {
				Notification.show("Offer Type can not be null");
				return;
			}
			if (offerDateDateField.getValue() == null) {
				Notification.show("OfferDate can not be null");
				return;
			}
			if (operationUserBox.getValue() == null) {
				Notification.show("Operation User can not be null");
				return;
			}

			contract.setContractId(contractService.findContractSequeue());
			contract.setRoleId((Item) roleValue.getValue());
			contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));
			contract.setCounterpartyId((Company) counterpartyBox.getValue());
			contract.setCostCenter((CompanyTeam) costCenterBox.getValue());
			contract.setTraderId((User) traderBox.getValue());
			contract.setOfferType((Item) offerTypeBox.getValue());
			contract.setOfferDate(offerDateDateField.getValue());
			contract.setOperationUserId((User) operationUserBox.getValue());
			contract.setPaymentTermId((Item) paymentTermBox.getValue());
			contract.setBroker((Company) brokerBox.getValue());
			contract = contractService.save(contract);
			submitAfter();
		});

		cancelBtn.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			initData();
		});
	}

	@Override
	public void enter(ViewChangeEvent event) {
		initData();
	}

	public void submitAfter() {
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
