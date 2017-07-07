package com.bpt.ui.view.physical.intention.detail;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.datefield.Resolution;
import com.vaadin.spring.annotation.SpringView;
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
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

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
	private UserMemeberService userMemberService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CompanyTeamService companyTeamService;

	private TextField intentionRef = new TextField();
	private OptionGroup roleValue = new OptionGroup();
	private ComboBox counterpartyBox = new ComboBox();
	private ComboBox traderBox = new ComboBox();
	private ComboBox operationUserBox = new ComboBox();
	private TextField operationUserValue = new TextField();
	private ComboBox brokerBox = new ComboBox();
	private Label resourceMonthLabel;
	private DateField resourceMonthDateField = new DateField();
	private ComboBox paymentTermBox = new ComboBox();
	private ComboBox costCenterBox = new ComboBox();
	private BeanItemContainer<CompanyTeam> TeamContainer;
	private DateField offerDateDateField = new DateField();
	private TextField statusValue = new TextField();
	private Button submitBtn ;
	private Button cancelBtn = new Button();
	private ComboBox profitCenterBox = new ComboBox();

	// 自定义容器
	//private ERPPanel infoPanel;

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
		
		//主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		//自定义容器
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
		
		roleValue.addValueChangeListener((e)->{
			Item it = (Item)roleValue.getValue();
			if(it.getName().equals("Buy")){
				resourceMonthLabel.setVisible(true);
				resourceMonthDateField.setVisible(true);
			}else{
				resourceMonthLabel.setVisible(false);
				resourceMonthDateField.setVisible(false);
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
		counterpartyBox = new ComboBox();
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Offer Counterparty can not be null.");
		counterpartyBox.addStyleName("erp-form-control");
		List<Company> CounterpartyValueList = companyService.findActiveByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		counterpartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(counterpartyBox, 1, 1);

		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		infoGrid.addComponent(traderLabel, 2, 1);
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
		infoGrid.addComponent(traderBox, 3, 1);
		
		// Cost Center
		Label costCenter = new Label(StringConstants.Int_BU);
		infoGrid.addComponent(costCenter, 0, 2);
		costCenter.addStyleName("erp-form-label");
		costCenterBox = new ComboBox();
		costCenterBox.setRequired(true);
		costCenterBox.setRequiredError("Operation Team can not be null.");
		costCenterBox.addStyleName("erp-form-control");
		TeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		costCenterBox.setContainerDataSource(TeamContainer);
		costCenterBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		infoGrid.addComponent(costCenterBox, 1, 2);
		
		if (!ObjectUtils.isEmpty(TraderValueList)) {
			traderBox.select(TraderValueList.get(0));
			
			TeamContainer.removeAllItems();
			List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(TraderValueList.get(0), "Operation Department");
			
			if (!ObjectUtils.isEmpty(teamList)) {
				TeamContainer.addAll(teamList);
				
				// 设置标题
				for (CompanyTeam team : teamList) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());
					
					costCenterBox.setItemCaption(team, teamNmae + "("+ companyCode +")");
				}
				
				
				costCenterBox.select(teamList.get(0));
			}
		}
		
		traderBox.addValueChangeListener(e -> {
			TeamContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {
//				costCenterBox.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(user, "Operation Department");

				TeamContainer.removeAllItems();
				TeamContainer.addAll(teamList);
				
				// trader所在的组是否为空，为空TeamContainer制空，不为空则判断
				if (teamList.size() <= 0) {
					costCenterBox.setValue(null);
					TeamContainer.removeAllItems();
				} else {
					int i=0;
					int j=0;
					//遍历trader所在的组，如果Int. BU的当前值包含在组中，则不作修改，否则制空，同时重新添加traderlist到Int. BU的container中
					for (CompanyTeam companyTeam : teamList) {
						if (costCenterBox.getValue() != null) {
							CompanyTeam ccompanyTeam = (com.bpt.entity.CompanyTeam) costCenterBox.getValue();
							if (!companyTeam.getName().equals(ccompanyTeam.getName())) {
								j++;
								continue;
							}else
								i++;
						}
					}
					//j大于零且i等于零，说名当前Int. BU值没有包含在trader所在的组中，需重新添加
					if(j>0 && i==0){
						costCenterBox.setValue(null);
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
					
					costCenterBox.setItemCaption(team, teamNmae + "("+ companyCode +")");
				}
				
				if (!ObjectUtils.isEmpty(teamList)) {
					costCenterBox.setValue(teamList.get(0));
				}
			}
		});
		
		// Counterparty
		Label priceCenterLabel = new Label(StringConstants.ProfitCenter);
		priceCenterLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(priceCenterLabel, 4, 1);
		profitCenterBox = new ComboBox();
		profitCenterBox.setRequired(true);
		profitCenterBox.setRequiredError("Offer Counterparty can not be null.");
		profitCenterBox.addStyleName("erp-form-control");
		CompanyDepartment psu = new CompanyDepartment();
		psu.setId(ItemConstants.Business_Department);
		List<CompanyTeam> priceCenterValueList = companyTeamService.findByDepartment(psu);
		BeanItemContainer<CompanyTeam> priceCenterValueContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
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

		// Operation User
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		infoGrid.addComponent(operationUserLabel, 4, 2);
		operationUserLabel.addStyleName("erp-form-label");
		operationUserValue = new TextField();
		operationUserValue.setValue(getCurrentUser().getUserid());
		operationUserValue.setEnabled(false);
		infoGrid.addComponent(operationUserValue, 5, 2);
		

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-form-label");
		infoGrid.addComponent(paymentTermLabel, 0, 3);
		paymentTermBox = new ComboBox();
		paymentTermBox.addStyleName("erp-form-control");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(PaymentTermsValueList);
		paymentTermBox.setContainerDataSource(paymentTermContainer);
		paymentTermBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermBox.setItemCaptionPropertyId("name");
		infoGrid.addComponent(paymentTermBox, 1, 3);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		infoGrid.addComponent(brokerLabel, 2, 3);
		brokerLabel.addStyleName("erp-form-label");
		brokerBox = new ComboBox();
		brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService.findActiveByCompanyTypeId(19);
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		brokerBox.setItemCaptionPropertyId("companyCode");
		infoGrid.addComponent(brokerBox, 3, 3);
		
		
		//Resource Month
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
		infoGrid.addComponent(resourceMonthDateField, 5, 3);
		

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

		cancelBtn = new Button(StringConstants.Cancel);
		cancelBtn.addStyleName("erp-btn erp-secondary");
		btnLayout.addComponent(cancelBtn);
		btnLayout.setComponentAlignment(cancelBtn, Alignment.MIDDLE_LEFT);
		
		return btnLayout;
	}

	private void initEvent() {
		traderBox.addValueChangeListener(e -> {
			if (operationUserBox.getValue() == null && traderBox.getValue() != null) {
				operationUserBox.setValue((User) traderBox.getValue());
			}
		});
		
		// 提交按钮的点击事件
		submitBtn.addClickListener(e -> {
			if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
				NotificationUtil.show("Role can not be null");
				return;
			}
			if (counterpartyBox.getValue() == null) {
				NotificationUtil.show("Offer Counterparty can not be null");
				return;
			}

			if (costCenterBox.getValue() == null) {
				NotificationUtil.show("Int. BU can not be null");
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
			
			/*if (operationUserBox.getValue() == null) {
				NotificationUtil.show("Operation User can not be null");
				return;
			}*/
			
			if (operationUserValue.getValue() == null) {
				NotificationUtil.show("Operation User can not be null");
				return;
			}
			
			contract = new Contract();
			contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));
			contract.setRoleId((Item) roleValue.getValue());
			if(contract.getRoleId().getName().equals("Buy")){
				if (resourceMonthDateField.getValue() == null) {
					NotificationUtil.show("Resource Month can not be null");
					return;
				}
			}
			Date rsMonth = resourceMonthDateField.getValue();
			contract.setContractId(contractService.findOfferSequeue(contract.getRoleId(),rsMonth));

			contract.setStatusId(contractStatusService.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft));
			contract.setOfferCounterparty((Company) counterpartyBox.getValue());
			contract.setCostCenter((CompanyTeam) costCenterBox.getValue());
			contract.setTraderId((User) traderBox.getValue());
			contract.setOfferDate(offerDateDateField.getValue());
			/*contract.setOperationUserId((User) operationUserBox.getValue());*/
			User us = userService.findByUserid(operationUserValue.getValue());
			contract.setOperationUserId(us);
			contract.setProfitCenter((CompanyTeam) profitCenterBox.getValue());
			contract.setPaymentTermId((Item) paymentTermBox.getValue());
			contract.setBroker((Company) brokerBox.getValue());
			contract.setCreateBy(getCurrentUser());
			contract.setCreateTime(new Date());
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
		//table刷新
		IntentionView intentionView=context.getBean(IntentionView.class);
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
