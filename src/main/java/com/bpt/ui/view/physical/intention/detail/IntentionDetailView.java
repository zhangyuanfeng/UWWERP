package com.bpt.ui.view.physical.intention.detail;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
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
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@Component
@UIScope
@SuppressWarnings("serial")
public class IntentionDetailView extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private UserService userService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;

	private Contract contract;
	private TextField intentionRef;
	private ComboBox roleValueBox;
	private ComboBox counterpartyBox;
	private ComboBox traderBox;
	private ComboBox operationUserBox;
	private ComboBox brokerBox;
	private VerticalLayout mainLayout;
	private Button editBtn;
	private ComboBox costCenterBox;
	private Label intentionRefLabel;
	private Label roleLLabel;
	private Label counterpartyLLabel;
	private Label traderLLabel;
	private Label operationUserLLabel;
	private Label brokerLLabel;
	private Label statusValueLabel;
	private Label costCenterLabel;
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

	// 意向容器
	private ERPPanel infoPanel;

	private ComboBox offerTypeBox;
	private DateField offerDateDateField;

	private Label paymentTermLLabel;
	private Label offerDateLLabel;
	private Label offerTypeLLabel;
	private ComboBox paymentTermBox;
	private TextField statusValue;

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		// 修改意向主项信息
		editBtn.addClickListener(e -> {
			editInfo();
			buildEditBtn();
			updateData();
		});
		// 修改意向主项信息
		submitBtn.addClickListener(e -> {
			submit();
			buildInfo();
			buildBtn();
			refreshDate();
		});

		cancelBtn.addClickListener(e -> {
			buildInfo();
			buildBtn();
			refreshDate();
		});

		// 审批
		postBtn.addClickListener(e -> {
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("IntentionConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contract.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

		deleteBtn.addClickListener(e -> {
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("IntentionConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", "R");
			variables.put("eventType", "Contract");
			variables.put("eventAction", "Cancel");
			variables.put("eventId", new Integer(contract.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);

			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

		// 2017-02-15 BE-40
		generateBtn.addClickListener(e -> {
			Contract newContract = UpdateMainInfo();
			UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.initData(newContract);
		});

		commAdd.addClickListener(e -> {
			addIntentionCommodityWindow = context.getBean(AddIntentionCommodityWindow.class);
			Contractresource resourceItem = new Contractresource();
			// addIntentionCommodityWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity((double) 0);
			resourceItem.setTolerancePlus(10.0);
			resourceItem.setToleranceMinus(10.0);
			addIntentionCommodityWindow.initNewData(resourceItem);
			UI.getCurrent().addWindow(addIntentionCommodityWindow);
			// 刷新
			refreshCommodity();
		});
	}

	public void initUI() {
		setSizeFull();

		// 水平主布局
		mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
// 
		/*----------------------------意向详情----------------------------------------*/
		// 容器
		infoPanel = new ERPPanel();
		infoPanel.setWidth("");
		infoPanel.setHeader("Intention Detail");
		mainLayout.addComponent(infoPanel);

		// gridview
		infoGrid = new GridLayout(6, 4);
		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSizeUndefined();
		// infoGrid.setSpacing(true);
		infoPanel.addBodyContent(infoGrid);

		/*----------------------------商品详情----------------------------------------*/
		// 容器
		// ERPPanel commodityPanel = new ERPPanel();
		// commodityPanel.setWidth("");
		// commodityPanel.setHeader("Commodity");
		// mainLayout.addComponent(commodityPanel);

		// 布局
		commodityLayout = new HorizontalLayout();
		commodityLayout.setSizeFull();
		commodityLayout.addStyleName("erp-scrollable-x");
		//commodityLayout.setWidth("100%");
		// commodityLayout.setCaption("Commodity");
		mainLayout.addComponent(commodityLayout);
		// commodityPanel.addBodyContent(commodityLayout);

		/*--------------------------------------------------------------------*/
		actionLayout = new HorizontalLayout();
		// actionLayout.setWidth("30%");
		// mainLayout.addComponent(actionLayout);

		// actionLayout.removeAllComponents();
		editBtn = new Button("Edit");
		editBtn.addStyleName("erp-btn erp-primary");
		infoPanel.addHeaderBtns(editBtn);

		// 审批
		postBtn = new Button("Post");
		postBtn.addStyleName("erp-btn erp-primary");
		infoPanel.addHeaderBtns(postBtn);

		generateBtn = new Button("Generate Contract");
		generateBtn.addStyleName("erp-btn erp-dark");

		deleteBtn = new Button("Delete");
		deleteBtn.addStyleName("erp-btn erp-secondary");

		// actionLayout.removeAllComponents();
		// infoPanel.removeAllHeaderComponents();
		// 提交
		submitBtn = new Button("Submit");
		submitBtn.addStyleName("erp-btn erp-dark");

		// 取消
		cancelBtn = new Button("Cancel");
		cancelBtn.addStyleName("erp-btn erp-secondary");

		// 新增资源
		commAdd = new Button("Add Commodity");
		commAdd.addStyleName("erp-btn erp-primary");
		infoPanel.addFooterCompents(commAdd, "left");

	}

	// 编辑意向主项界面的创建
	public void editInfo() {
		infoGrid.removeAllComponents();

		// 意向号
		Label ContractReference = new Label("Intention Reference:");
		ContractReference.addStyleName("erp-form-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRef = new TextField();
		intentionRef.setEnabled(false);
		// intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);

		// 合同角色
		Label roleLabel = new Label("Role:");
		roleLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleValueBox = new ComboBox();
		// roleValueBox.addStyleName("erp-form-control");
		roleValueBox.setRequired(true);
		roleValueBox.setRequiredError("Role can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValueBox.setContainerDataSource(roleValueContainer);
		roleValueBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValueBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(roleValueBox, 3, 0);

		// Status
		Label status = new Label("Status:");
		status.addStyleName("erp-form-label");
		infoGrid.addComponent(status, 4, 0);
		statusValue = new TextField();
		statusValue.setEnabled(false);
		infoGrid.addComponent(statusValueLabel, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label("Counterparty:");
		counterpartyLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ComboBox();
		// counterpartyBox.addStyleName("erp-form-control");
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
		Label costCenter = new Label("Cost Center:");
		costCenter.addStyleName("erp-form-label");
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
		traderLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(traderLabel, 4, 1);
		// infoGrid.addStyleName("erp-form-control");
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
		offerTypeLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(offerTypeLabel, 0, 2);
		// infoGrid.addStyleName("erp-form-control");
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
		offerDateLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(offerDateLabel, 2, 2);
		// infoGrid.addStyleName("erp-form-control");
		offerDateDateField = new DateField();
		offerDateDateField.setRequired(true);
		offerDateDateField.setRequiredError("Offer Date can not be null.");
		infoGrid.addComponent(offerDateDateField, 3, 2);

		// Operation User
		Label operationUserLabel = new Label("Operation User:");
		operationUserLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(operationUserLabel, 4, 2);
		operationUserBox = new ComboBox();
		// operationUserBox.addStyleName("erp-form-control");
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
		brokerLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(brokerLabel, 2, 3);
		brokerBox = new ComboBox();
		// brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		brokerBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(brokerBox, 3, 3);

	}

	// 显示信息界面对应编辑按钮的创建
	public void buildBtn() {

		// actionLayout.removeAllComponents();
		infoPanel.removeAllHeaderComponents();

		if (contract.getStatusId() != null
				&& contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionConfirm) {
			// actionLayout.setVisible(true);
			// actionLayout.addComponent(generateBtn);
			infoPanel.addHeaderBtns(generateBtn);
		} else if (contract.getStatusId() != null
				&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			// actionLayout.setVisible(true);
			// actionLayout.addComponent(editBtn);
			infoPanel.addHeaderBtns(editBtn);
			// actionLayout.addComponent(postBtn);
			infoPanel.addHeaderBtns(postBtn);
			// actionLayout.addComponent(editBtn);
			infoPanel.addHeaderBtns(editBtn);
		} else {
			// actionLayout.setVisible(false);
		}
	}

	// 编辑界面对应的按钮的创建
	public void buildEditBtn() {
		// actionLayout.removeAllComponents();
		infoPanel.removeAllHeaderComponents();
		// actionLayout.addComponent(submitBtn);
		infoPanel.addHeaderBtns(submitBtn);
		// actionLayout.addComponent(cancelBtn);
		infoPanel.addHeaderBtns(cancelBtn);
	}

	// 显示信息Label界面的创建
	public void buildInfo() {
		infoGrid.removeAllComponents();

		// 意向号
		Label ContractReference = new Label("Intention Reference:");
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRefLabel = new Label();
		intentionRefLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRefLabel, 1, 0);

		// 合同角色
		Label roleLabel = new Label("Role:");
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleLLabel = new Label();
		roleLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(roleLLabel, 3, 0);

		// Status
		Label status = new Label("Status:");
		status.addStyleName("erp-control-label");
		infoGrid.addComponent(status, 4, 0);
		statusValueLabel = new Label();
		statusValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(statusValueLabel, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label("Counterparty:");
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyLLabel = new Label();
		counterpartyLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(counterpartyLLabel, 1, 1);

		// Cost Center
		Label costCenter = new Label("Cost Center:");
		costCenter.addStyleName("erp-control-label");
		costCenterLabel = new Label();
		costCenterLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(costCenter, 2, 1);
		infoGrid.addComponent(costCenterLabel, 3, 1);
		// Trader
		Label traderLabel = new Label("Trader:");
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 4, 1);
		traderLLabel = new Label();
		traderLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(traderLLabel, 5, 1);

		// Offer Type
		Label offerTypeLabel = new Label("Offer Type:");
		offerTypeLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerTypeLabel, 0, 2);
		offerTypeLLabel = new Label();
		offerTypeLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(offerTypeLLabel, 1, 2);

		// Offer Date
		Label offerDateLabel = new Label("Offer Date:");
		offerDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerDateLabel, 2, 2);
		offerDateLLabel = new Label();
		offerDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(offerDateLLabel, 3, 2);

		// Operation User
		Label operationUserLabel = new Label("Operation User:");
		operationUserLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(operationUserLabel, 4, 2);
		operationUserLLabel = new Label();
		operationUserLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(operationUserLLabel, 5, 2);

		// Payment Type
		Label paymentTermLabel = new Label("Payment Type:");
		paymentTermLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(paymentTermLabel, 0, 3);
		paymentTermLLabel = new Label();
		paymentTermLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(paymentTermLLabel, 1, 3);

		// Broker
		Label brokerLabel = new Label("Broker:");
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 2, 3);
		brokerLLabel = new Label();
		brokerLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(brokerLLabel, 3, 3);

	}

	public void refreshDate() {
		intentionRefLabel.setValue(contract.getContractId());
		if (contract.getRoleId() != null)
			roleLLabel.setValue(contract.getRoleId().getName());
		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());

		if (contract.getCounterpartyId() != null)
			counterpartyLLabel.setValue(contract.getCounterpartyId().getCompanyName());
		if (contract.getCostCenter() != null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());

		if (contract.getOfferType() != null)
			offerTypeLLabel.setValue(contract.getOfferType().getName());
		if (contract.getOfferDate() != null) {
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
			offerDateLLabel.setValue(formater.format(contract.getOfferDate()));
		}
		if (contract.getOperationUserId() != null)
			operationUserLLabel.setValue(
					contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());

		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());

	}

	public void initDate(Contract contract) {
		this.contract = contract;

		// 意向信息
		buildInfo();

		// buildBtn();
		// Label初始化数据
		intentionRefLabel.setValue(contract.getContractId());
		if (contract.getRoleId() != null)
			roleLLabel.setValue(contract.getRoleId().getName());
		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());

		if (contract.getCounterpartyId() != null)
			counterpartyLLabel.setValue(contract.getCounterpartyId().getCompanyName());
		if (contract.getCostCenter() != null)
			costCenterLabel.setValue(contract.getCostCenter().getName());
		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());
		if (contract.getOfferType() != null)
			offerTypeLLabel.setValue(contract.getOfferType().getName());
		if (contract.getOfferDate() != null) {
			SimpleDateFormat formate = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
			offerDateLLabel.setValue(formate.format(contract.getOfferDate()));
		}
		if (contract.getOperationUserId() != null)
			operationUserLLabel.setValue(
					contract.getOperationUserId().getLastname() + contract.getOperationUserId().getFirstname());
		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());

		commodityLayout.removeAllComponents();

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		if (resourceList.size() > 0) {
			int i = 1;

			for (Contractresource resourceItem : resourceList) {
				// 容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityPanel.addStyleName("erp-mr-10");
				commodityPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				commodityPanel.setWidth("");
				commodityLayout.addComponent(commodityPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 10);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************

				Label Commodity = new Label("Commodity:");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(resourceItem.getCommodity().getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);

				Label Brand = new Label("Brand:");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(resourceItem.getCommodity().getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);

				// ************* Line 2 *****************
				Label Quantity = new Label("Quantity:");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(new Double(resourceItem.getQuantity()).toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + new Double(resourceItem.getTolerancePlus()).toString() + "%/-"
						+ new Double(resourceItem.getToleranceMinus()).toString() + "%");
				Tolerance.addStyleName("erp-form-control");
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);

				// ************* Line 3 *****************
				Label unitform = new Label("Unit:");
				unitform.addStyleName("erp-control-label");
				commodityInfo.addComponent(unitform, 0, 2);
				Label unitValue = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unitValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(unitValue, 1, 2);

				Label currency = new Label("Currency:");
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);

				// ************* Line 4 *****************
				Label priceshortform = new Label("Price Short Form:");
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);

				// ************* Line 5 *****************

				Label priceformula = new Label("Price Detail:");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				priceformulaValue.setWidth("100%");
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);

				// ************* Line 6 *****************
				// Load Port
				Label loadPortLabel = new Label("Load Port:");
				loadPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(loadPortLabel, 0, 5);
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(loadPortValue, 1, 5);

				// Discharging Port
				Label dischargingPortLabel = new Label("Discharging Port:");
				dischargingPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(dischargingPortLabel, 2, 5);
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(dischargingPortValue, 3, 5);

				// ************* Line 7 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label("Laycan Start Date:");
				laycanStartDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanStartDateLabel, 0, 6);

				SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(fomater.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanStartDateValue, 1, 6);

				// Load Port
				Label laycanEndDateLabel = new Label("Laycan End Date:");
				laycanEndDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanEndDateLabel, 2, 6);
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(fomater.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanEndDateValue, 3, 6);

				// ************* Line 8 *****************
				// Latest shipment Date
				Label latestShipmentDateLabel = new Label("Latest shipment Date:");
				latestShipmentDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestShipmentDateLabel, 0, 7);
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(fomater.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestShipmentDateValue, 1, 7);

				// Latest Arrival Period
				Label latestArrivalPeriodDateLabel = new Label("Latest Arrival Period:");
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(fomater.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);

				// ************* Line 9 *****************
				// Incoterms
				Label incotermsLabel = new Label("Incoterms:");
				incotermsLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");
				commodityInfo.addComponent(incotermsValue, 1, 8, 3, 8);

				// ************* Line 10 *****************
				// Notes
				Label memoLabel = new Label("Notes:");
				memoLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(memoLabel, 0, 9);
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");
				commodityInfo.addComponent(memoValue, 1, 9, 3, 9);

				// commodityLayout.addComponent(commodityInfo);

				// HorizontalLayout commoperation = new HorizontalLayout();
				// commodityLayout.addComponent(commoperation);
				// commoperation.setWidth("100%");

				// 按钮
				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-dark");
				// commEdit.addStyleName(ValoTheme.BUTTON_PRIMARY);
				commodityPanel.addHeaderBtns(commEdit);

				commEdit.addClickListener(e -> {
					addIntentionCommodityWindow = context.getBean(AddIntentionCommodityWindow.class);
					// addIntentionCommodityWindow.setWidth("1000");
					addIntentionCommodityWindow.initData(resourceItem);
					UI.getCurrent().addWindow(addIntentionCommodityWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-secondary");
				// commDel.addStyleName(ValoTheme.BUTTON_PRIMARY);
				commodityPanel.addHeaderBtns(commDel);

				if (contract.getStatusId() != null
						&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
								|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {

					// commoperation.addComponent(commEdit);
					// commoperation.setComponentAlignment(commEdit,
					// Alignment.MIDDLE_LEFT);
					// commoperation.addComponent(commDel);
					// commoperation.setComponentAlignment(commDel,
					// Alignment.MIDDLE_RIGHT);
					commodityPanel.addHeaderBtns(commEdit);
					commodityPanel.addHeaderBtns(commDel);
				}

				// 资源删除
				commDel.addClickListener(e -> {
					// 删除资源的价格组成
					resourceComponentService.deleteByContractresource(resourceItem);
					// 删除当前资源
					contractresourceService.delete(resourceItem);
					// 宋永：因为空指针，此处调整过，但不保证正确。
					// 揣测大概的逻辑是：如果当前资源依赖与其他资源，那么当删除当前资源后同步调整其他资源的（可供）量
					if (!resourceItem.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_BUYER)) {

						Double useAmount = contractresourceService
								.findCounterPartyAmnout(resourceItem.getCounterpartyResource());

						if (useAmount != null) {
							resourceItem.getCounterpartyResource()
									.setBalQty(resourceItem.getCounterpartyResource().getQuantity() - useAmount);
						} else {
							resourceItem.getCounterpartyResource()
									.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
						}
						contractresourceService.save(resourceItem.getCounterpartyResource());
					}
					refreshCommodity();
				});

				i++;
			}
		}

		if (contract.getStatusId() != null
				&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			commAdd.setVisible(true);
			infoPanel.removeStyleName("erp-card-footer-hidden");
		} else {
			commAdd.setVisible(false);
			infoPanel.addStyleName("erp-card-footer-hidden");
		}

	}

	// 编辑后信息的更新
	public void updateData() {
		intentionRef.setValue(contract.getContractId());
		roleValueBox.setValue(contract.getRoleId());
		statusValue.setValue(contract.getStatusId().getStatusName());

		counterpartyBox.setValue(contract.getCounterpartyId());
		costCenterBox.setValue(contract.getCostCenter());
		traderBox.setValue(contract.getTraderId());

		offerTypeBox.setValue(contract.getOfferType());
		offerDateDateField.setValue(contract.getOfferDate());
		operationUserBox.setValue(contract.getOperationUserId());

		paymentTermBox.setValue(contract.getPaymentTermId());
		brokerBox.setValue(contract.getBroker());
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	// 主项中点击提交的方法
	public void submit() {
		contract = getContract();
		contract.setContractId(intentionRef.getValue());
		contract.setRoleId((Item) roleValueBox.getValue());
		// 状态不修改

		contract.setCounterpartyId((Company) counterpartyBox.getValue());
		contract.setCostCenter((CompanyTeam) costCenterBox.getValue());
		contract.setTraderId((User) traderBox.getValue());

		contract.setOfferType((Item) offerTypeBox.getValue());
		contract.setOfferDate(offerDateDateField.getValue());
		contract.setOperationUserId((User) operationUserBox.getValue());

		contract.setPaymentTermId((Item) paymentTermBox.getValue());
		contract.setBroker((Company) brokerBox.getValue());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		contractService.save(contract);
	}

	public void refreshCommodity() {
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				// 容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityPanel.addStyleName("erp-mr-10");
				commodityPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				commodityPanel.setWidth("");
				commodityLayout.addComponent(commodityPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 10);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

				// ************ Line 1 ******************
				Label Commodity = new Label("Commodity:");
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue = new Label(resourceItem.getCommodity().getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);

				Label Brand = new Label("Brand:");
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(resourceItem.getCommodity().getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);

				// ************ Line 2 ******************
				Label Quantity = new Label("Quantity:");
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(new Double(resourceItem.getQuantity()).toString());
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + new Double(resourceItem.getTolerancePlus()).toString() + "%/-"
						+ new Double(resourceItem.getToleranceMinus()).toString() + "%");
				Tolerance.addStyleName("erp-form-control");
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);

				// ************ Line 3 ******************
				Label unitLabel = new Label("Unit:");
				unitLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(unitLabel, 0, 2);
				Label unitValue = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unitValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(unitValue, 1, 2);

				Label currency = new Label("Currency:");
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);

				// ************ Line 4 ******************
				Label priceshortform = new Label("Price Short Form:");
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);

				// ************ Line 5 ******************
				Label priceformula = new Label("Price Detail:");
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				priceformulaValue.setWidth("100%");
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);

				// ************ Line 6 ******************
				// Load Port
				Label loadPortLabel = new Label("Load Port:");
				loadPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(loadPortLabel, 0, 5);
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(loadPortValue, 1, 5);

				// Load Port
				Label dischargingPortLabel = new Label("Discharging Port:");
				dischargingPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(dischargingPortLabel, 2, 5);
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(dischargingPortValue, 3, 5);

				// ************ Line 7 ******************
				// Load Port
				Label laycanStartDateLabel = new Label("Laycan Start Date:");
				laycanStartDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanStartDateLabel, 0, 6);

				SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(fomater.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanStartDateValue, 1, 6);

				// Load Port
				Label laycanEndDateLabel = new Label("Laycan End Date:");
				laycanEndDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanEndDateLabel, 2, 6);
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(fomater.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanEndDateValue, 3, 6);

				// ************ Line 8 ******************
				// Latest shipment Date
				Label latestShipmentDateLabel = new Label("Latest shipment Date:");
				latestShipmentDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestShipmentDateLabel, 0, 7);
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(fomater.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestShipmentDateValue, 1, 7);

				// Latest Arrival Period
				Label latestArrivalPeriodDateLabel = new Label("Latest Arrival Period:");
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 7);
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(fomater.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 7);

				// ************ Line 9 ******************
				// Incoterms
				Label incotermsLabel = new Label("Incoterms:");
				incotermsLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(incotermsLabel, 0, 8);
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");
				commodityInfo.addComponent(incotermsValue, 1, 8, 3, 8);

				// ************ Line 10 ******************
				// Notes
				Label memoLabel = new Label("Notes:");
				memoLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(memoLabel, 0, 9);
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");
				commodityInfo.addComponent(memoValue, 1, 9, 3, 9);
				// HorizontalLayout commoperation = new HorizontalLayout();
				// commodityLayout.addComponent(commoperation);
				// commoperation.setWidth("100%");

				// 按钮
				Button commEdit = new Button("Edit");
				commEdit.addStyleName("erp-btn erp-dark");
				commodityPanel.addHeaderBtns(commEdit);
				// commEdit.addStyleName(ValoTheme.BUTTON_PRIMARY);
				// commoperation.addComponent(commEdit);
				// commoperation.setComponentAlignment(commEdit,
				// Alignment.MIDDLE_LEFT);

				commEdit.addClickListener(e -> {
					addIntentionCommodityWindow = context.getBean(AddIntentionCommodityWindow.class);
					addIntentionCommodityWindow.initData(resourceItem);
					UI.getCurrent().addWindow(addIntentionCommodityWindow);
				});

				Button commDel = new Button("Delete");
				commDel.addStyleName("erp-btn erp-dark");
				commodityPanel.addHeaderBtns(commEdit);
				// commDel.addStyleName(ValoTheme.BUTTON_PRIMARY);
				// commoperation.addComponent(commDel);
				// commoperation.setComponentAlignment(commDel,
				// Alignment.MIDDLE_LEFT);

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
		contractShipmentEventService.save(createEvent, null);

		/*
		 * if (contract.getLoadEndDate() != null) { ContractShipmentEvent
		 * loadEvent = new ContractShipmentEvent();
		 * loadEvent.setContract(contract); Item loadItem = new Item();
		 * loadItem.setId(ItemConstants.ITEM_LOAD);
		 * loadEvent.setEventId(loadItem); loadEvent.setEventName("Load");
		 * loadEvent.setEventTime(contract.getLoadEndDate());
		 * loadEvent.setParamenterUpdateNeed(1);
		 * loadEvent.setLocation(contract.getLoadLocation().getPlace());
		 * 
		 * contractShipmentEventService.save(loadEvent,null); }
		 * 
		 * if (contract.getLatestUnloadDate() != null) { ContractShipmentEvent
		 * unloadEvent = new ContractShipmentEvent();
		 * unloadEvent.setContract(contract); Item unloadItem = new Item();
		 * unloadItem.setId(ItemConstants.ITEM_UNLOAD);
		 * unloadEvent.setEventId(unloadItem);
		 * unloadEvent.setEventName("Unload");
		 * unloadEvent.setEventTime(contract.getLatestUnloadDate());
		 * unloadEvent.setParamenterUpdateNeed(1);
		 * unloadEvent.setLocation(contract.getUnloadLocation().getPlace());
		 * 
		 * contractShipmentEventService.save(unloadEvent,null); }
		 */
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);

		if (!ObjectUtils.isEmpty(resourceList)) {
			for (Contractresource resourceItem : resourceList) {

				List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
						.findByCommodity(resourceItem.getCommodity());

				Double waterValue = 0.0;

				for (CommodityTypicalValue typicalValue : typicalValueList) {
					ResourceComponent resourcecomponent = new ResourceComponent();
					resourcecomponent.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					resourcecomponent.setEvent(contractShipEvent);
					resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
					resourcecomponent.setValue(new Double(typicalValue.getStandardValue()));
					resourceComponentService.save(resourcecomponent);
					if (typicalValue.getPriceComponent().getId() == ItemConstants.PRICE_INDEX_Moisture) {
						waterValue = new Double(typicalValue.getStandardValue());
					}
				}

				if (resourceItem.getUint() != null && resourceItem.getUint().getName().equals("DMT")) {
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					Double DMTValue = resourceItem.getQuantity();
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentDMT);

					Double WMTValue = DMTValue * 100 / (100 - waterValue);
					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentWMT);

				} else if (resourceItem.getUint() != null && resourceItem.getUint().getName().equals("WMT")) {
					ResourceComponent resourcecomponentDMT = new ResourceComponent();
					resourcecomponentDMT.setContractresource(resourceItem);
					Item contractEvent = new Item();
					contractEvent.setId(ItemConstants.ITEM_CONTRACT);
					ContractShipmentEvent contractShipEvent = contractShipmentEventService
							.findByContractAndEventId(resourceItem.getContract(), contractEvent);
					PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
					PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
					resourcecomponentDMT.setEvent(contractShipEvent);
					resourcecomponentDMT.setPriceComponent(DMT);
					Double WMTValue = resourceItem.getQuantity();
					Double DMTValue = WMTValue * (100 - waterValue) / 100;
					resourcecomponentDMT.setValue(DMTValue);
					resourcecomponentDMT.setMaxValue(DMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentDMT.setMinValue(DMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
					resourceComponentService.save(resourcecomponentDMT);

					ResourceComponent resourcecomponentWMT = new ResourceComponent();
					resourcecomponentWMT.setContractresource(resourceItem);
					resourcecomponentWMT.setEvent(contractShipEvent);
					resourcecomponentWMT.setPriceComponent(WMT);
					resourcecomponentWMT.setValue(WMTValue);
					resourcecomponentWMT.setMaxValue(WMTValue * (100 + resourceItem.getTolerancePlus()) / 100);
					resourcecomponentWMT.setMinValue(WMTValue * (100 - resourceItem.getToleranceMinus()) / 100);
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
