package com.bpt.ui.view.physical.longTermContract.detail;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpHelper;
import com.bpt.configure.FtpSource;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractAmend;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractAmendService;
import com.bpt.service.LongTermContractCommodityService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.longTermContract.LongTermContractView;
import com.bpt.util.ERPPanel;
import com.bpt.util.FormatUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;

@Component
@UIScope
@SuppressWarnings("serial")
public class LongTermContractDetailView extends CustomComponent {
	private LongTermContract longTermContract;
	private LongTermContractAmend amendContract;
	
	@Autowired
	private LongTermContractService longTermContractService;
	@Autowired
	private LongTermContractAmendService longTermContractAmendService;
	@Autowired
	private LongTermContractCommodityService longTermContractCommodityService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private UserService userService;
	@Autowired
	private UserMemeberService userMemberService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private RuntimeService runtimeService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractStatusService contractStatusService; 

	private VerticalLayout mainLayout;
	private GridLayout infoGrid;

	private TextField ltContractRefTxt;
	private ComboBox intBuBox;
	private BeanItemContainer<CompanyTeam> intBuContainer;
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
	private TextArea additionalRemarksTxt;

	private Label ltContractRefLabel;
	private Label intBuLabel;
	private Label counterpartyLabel;
	private Label statusLabel;
	private Label traderLabel;
	private Label operatorLabel;
	private Label brokerLabel;
	private Label contractDateLabel;
	private Label contractExpiredDateLabel;
	private Label quantityLabel;
	private Label quantityUnitLabel;
	private Label regardAsLabel;
	private Label counterpartyRefLabel;
	private Label additionalRemarksLabel;
	
	private Button submit = new Button();
	private Button cancel = new Button();

	private Button editBtn = new Button();
	private Button postBtn = new Button();
	private Button cancelBtn = new Button();
	private Button deleteBtn = new Button();
	private Button cancelPost = new Button();
	private Button amendBtn = new Button();
	private Button amendCancelBtn = new Button();
	private Button amendPostBtn = new Button();

	private VerticalLayout fileLayout;
	private HorizontalLayout commodityLayout;

	private AddLongTermContractCommodityWindow addLongTermContractCommodityWindow;

	private Set<Integer> selectCommodityIdSet = new HashSet<Integer>();
	private Button commAdd;

	// 意向容器
	private ERPPanel infoPanel;

	// ftp想关
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	// 配置文件列表
	private BeanItemContainer<ContractEventFile> contractEventFileContainer = new BeanItemContainer<ContractEventFile>(
			ContractEventFile.class);

	public LongTermContractDetailView(@Autowired ApplicationContext context) {
		longTermContractService = context.getBean(LongTermContractService.class);
		longTermContractCommodityService = context.getBean(LongTermContractCommodityService.class);
		itemService = context.getBean(ItemService.class);
		companyService = context.getBean(CompanyService.class);
		userService = context.getBean(UserService.class);
		userMemberService = context.getBean(UserMemeberService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);

		setCaption("Long Term Contract");
	}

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
		
		cancel.addClickListener(e -> {
			initDate(longTermContract);
		});
		
		// 保存意向主项信息
		submit.addClickListener(e -> {
			submit.setEnabled(false);

			try {
				intBuBox.validate();
				counterpartyBox.validate();
				traderBox.validate();
				brokerBox.validate();
				contractDateField.validate();
				contractExpiredDateField.validate();
				quantityTxt.validate();
				regardAsBox.validate();
				additionalRemarksTxt.validate();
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
				additionalRemarksTxt.setValidationVisible(true);

				submit.setEnabled(true);
			}

			submit();
			initDate(longTermContract);
		});

		cancelBtn.addClickListener(e -> {
			ContractCancelMessagBox();
		});

		postBtn.addClickListener(e -> {
			// 先判断是否有资源
			if (commodityLayout == null || commodityLayout.getComponentCount() == 0) {
				NotificationUtil.error("No commodity under current contract,not post");
				return;
			}
			
			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Rejected.getId()) {
				List<Task> taskList = taskService.createTaskQuery()
						.processVariableValueEquals("eventType", "LongTermContract")
						.processVariableValueEquals("eventId", new Integer(longTermContract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}
			}

			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Draft.getId()) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("LongTermContractConfirm").latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", longTermContract.getIntBu().getCostCenterCode());
				variables.put("eventType", "LongTermContract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(longTermContract.getId()).toString());
				formService.submitStartFormData(processDefintition.getId(), variables);
				
				longTermContract.setStatus(ContractStatusEnum.getInstance().Long_Term_Posted.getStatus());
				longTermContractService.save(longTermContract);
			}
			
			UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
			LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(longTermContract.getStatus());
		});

		cancelPost.addClickListener(e -> {
			ContractPostCancelMessagBox();
		});

		commAdd.addClickListener(e -> {
			addLongTermContractCommodityWindow = context.getBean(AddLongTermContractCommodityWindow.class);
			addLongTermContractCommodityWindow.initData(longTermContract, selectCommodityIdSet, this);
			UI.getCurrent().addWindow(addLongTermContractCommodityWindow);
			// 刷新
			refreshCommodity();
		});
		
		amendBtn.addClickListener(e -> {
			ContactAmendMessagBox();
		});
		
		amendCancelBtn.addClickListener(e -> {
			ContactAmendCancelMessagBox();
		});
		
		amendPostBtn.addClickListener(e -> {
			// 先判断是否有资源
			if (commodityLayout == null || commodityLayout.getComponentCount() == 0) {
				NotificationUtil.error("No commodity under current contract,not post");
				return;
			}
			
			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Amend.getId()) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("LongTermContractAmend").latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", longTermContract.getIntBu().getCostCenterCode());
				variables.put("eventType", "LongTermContract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(longTermContract.getId()).toString());
				formService.submitStartFormData(processDefintition.getId(), variables);
			
				longTermContract.setStatus(ContractStatusEnum.getInstance().Long_Term_Amend_Posted.getStatus());
				longTermContractService.save(longTermContract);
			}
			
			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Amend_Rejected.getId()) {
				List<Task> taskList = taskService.createTaskQuery()
						.processVariableValueEquals("eventType", "LongTermContract")
						.processVariableValueEquals("eventId", new Integer(longTermContract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}
			}

			UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
			LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(longTermContract.getStatus());
		});
	}
	
	private void ContractCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel this Long Term Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();
			
			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Rejected.getId()) {
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LongTermContract")
						.processVariableValueEquals("eventId", new Integer(longTermContract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "Delete");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}

				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("LongTermContract").latestVersion().singleResult();
				if (taskList.size() == 0) {
					Map<String, String> variables = new HashMap<String, String>();
					variables.put("costCenter", longTermContract.getIntBu().getCostCenterCode());
					variables.put("eventType", "LongTermContract");
					variables.put("eventAction", "Delete");
					variables.put("eventUser", getCurrentUser().getUserid());
					variables.put("eventId", new Integer(longTermContract.getId()).toString());

					ProcessInstance processInstance = 
							formService.submitStartFormData(processDefintition.getId(), variables);
				}
			}

			longTermContract.setStatus(ContractStatusEnum.getInstance().Long_Term_Cancel.getStatus());
			longTermContractService.save(longTermContract);
			
			UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
			LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(longTermContract.getStatus());
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}
	
	public void ContactAmendMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Amend this Long Term Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();
			ContractStatus status = ContractStatusEnum.getInstance().Long_Term_Amend.getStatus();
			LongTermContractAmend contractAmend = new LongTermContractAmend();
			BeanUtils.copyProperties(longTermContract, contractAmend, "id");
			contractAmend.setLongTermContract(longTermContract);
			Integer version = longTermContractAmendService.findMaxVersion(longTermContract);
			if (version == null) {
				version = new Integer(1);
			} else {
				version = new Integer(version.intValue() + 1);
			}
			contractAmend.setVersion(version);
			
			longTermContractAmendService.save(contractAmend);
			
			longTermContract.setStatus(status);
			
			longTermContractService.save(longTermContract);
			
			editInfo();
			buildEditBtn();
			updateData();
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}
	
	private void ContactAmendCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel Amend this Long Term Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();
			
			if (longTermContract.getStatus().getId() == ContractStatusEnum.getInstance().Long_Term_Amend_Rejected.getId()) {
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LongTermContract")
						.processVariableValueEquals("eventId", new Integer(longTermContract.getId()).toString()).list();
				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "Delete");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}

				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("LongTermContractAmend").latestVersion().singleResult();
				if (taskList.size() == 0) {
					Map<String, String> variables = new HashMap<String, String>();
					variables.put("costCenter", longTermContract.getIntBu().getCostCenterCode());
					variables.put("eventType", "LongTermContract");
					variables.put("eventAction", "Delete");
					variables.put("eventUser", getCurrentUser().getUserid());
					variables.put("eventId", new Integer(longTermContract.getId()).toString());

					ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
							variables);
				}
			}

			LongTermContractAmend contractAmend = longTermContractAmendService.findLatestAmend(longTermContract.getId());
			BeanUtils.copyProperties(contractAmend, longTermContract, "id", "longTermContract", "version");
			
			longTermContractService.save(longTermContract);
			
			UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
			LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
			view.updateData(longTermContract.getStatus());
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}

	private void ContractPostCancelMessagBox() {
		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Do You Want to Cancel the Apporval Loop of this Long Term Contract?");
		box.setYesBtnEvent(e -> {
			// 保存的提示确认框
			box.close();

			List<Task> taskList = taskService.createTaskQuery()
					.processVariableValueEquals("eventType", "LongTermContract")
					.processVariableValueEquals("eventId", new Integer(longTermContract.getId()).toString()).list();
			boolean cancelPostFlag = true;
			for (Task task : taskList) {
				if (task.getName().equalsIgnoreCase("Team Leader Appr")) {
					runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
				} else {
					cancelPostFlag = false;
				}
			}
			if (cancelPostFlag) {
				ContractStatus cs = new ContractStatus();
				cs.setId(ItemConstants.LONG_TERM_CONTRACT_STATUS_DRAFT);
				longTermContract.setStatus(cs);
				longTermContractService.save(longTermContract);

				UI.getCurrent().getNavigator().navigateTo(LongTermContractView.LONGTERMCONTRACT_VIEW);
				LongTermContractView view = (LongTermContractView) UI.getCurrent().getNavigator().getCurrentView();
				view.updateData(longTermContract.getStatus());
			} else {
				NotificationUtil.error("Team Leader has approval this contract. Can't cancel the approval loop.");
			}

		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		UI.getCurrent().addWindow(box);
	}

	public void initUI() {
		setSizeFull();
		// 水平主布局
		mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);

		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		//
		/*----------------------------意向详情----------------------------------------*/
		// 容器
		infoPanel = new ERPPanel();
		mainLayout.addComponent(infoPanel);

		infoPanel.setWidth("");
		infoPanel.setHeader("Long Term Contract Detail");

		// gridview
		infoGrid = new GridLayout(6, 6);
		infoPanel.addBodyContent(infoGrid);

		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSizeUndefined();

		// 附件
		fileLayout = new VerticalLayout();
		mainLayout.addComponent(fileLayout);

		// 布局
		commodityLayout = new HorizontalLayout();
		mainLayout.addComponent(commodityLayout);
		commodityLayout.setSizeFull();
		commodityLayout.addStyleName("erp-scrollable-x");

		editBtn = new Button(StringConstants.EDIT);
		editBtn.addStyleName("erp-btn erp-primary");

		postBtn = new Button(StringConstants.Post);
		postBtn.addStyleName("erp-btn erp-primary");

		deleteBtn = new Button(StringConstants.DELETE);
		deleteBtn.addStyleName("erp-btn erp-primary");

		// 提交编辑
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");

		// 取消编辑
		cancel = new Button(StringConstants.CANCEL);
		cancel.addStyleName("erp-btn erp-secondary");

		// 取消
		cancelBtn = new Button(StringConstants.Cancel);
		cancelBtn.addStyleName("erp-btn erp-primary");

		// 取消审核
		cancelPost = new Button(StringConstants.Cancel_Post);
		cancelPost.addStyleName("erp-btn erp-primary");

		// 新增 Commodity
		commAdd = new Button(StringConstants.Add_Commodity);
		commAdd.addStyleName("erp-btn erp-primary");
		
		// Amend
		amendBtn = new Button(StringConstants.Amend);
		amendBtn.addStyleName("erp-btn erp-primary");
		
		// Amend 取消
		amendCancelBtn = new Button(StringConstants.Amend_Cancel);
		amendCancelBtn.addStyleName("erp-btn erp-primary");
		
		//Amend 审核
		amendPostBtn = new Button(StringConstants.Amend_Post);
		amendPostBtn.addStyleName("erp-btn erp-primary");
	}

	// 编辑意向主项界面的创建
	public void editInfo() {
		infoGrid.removeAllComponents();
		infoGrid.removeStyleName("erp-form-view");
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

		counterpartyBox.addValueChangeListener(e -> {
			try {
				counterpartyBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				counterpartyBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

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

		brokerBox.addValueChangeListener(e -> {
			try {
				brokerBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				brokerBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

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

		regardAsBox.addValueChangeListener(e -> {
			try {
				regardAsBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				regardAsBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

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
		intBuContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		intBuBox.setContainerDataSource(intBuContainer);
		intBuBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		if (!ObjectUtils.isEmpty(TraderValueList)) {
			traderBox.select(TraderValueList.get(0));

			intBuContainer.removeAllItems();
			List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(TraderValueList.get(0),
					"Operation Department");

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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				traderBox.setValidationVisible(true);
				submit.setEnabled(false);
			}

			intBuContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {
				// costCenterBox.setRequired(false);
			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teamList = userMemberService.findTeamByUserAndDepartmentName(user,
						"Operation Department");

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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				intBuBox.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractDateField.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractExpiredDateField.setValidationVisible(true);
				submit.setEnabled(false);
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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityTxt.setValidationVisible(true);
				submit.setEnabled(false);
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

		quantityUnitBox.addValueChangeListener(e -> {
			try {
				quantityUnitBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				quantityUnitBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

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
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				additionalRemarksTxt.setValidationVisible(true);
				submit.setEnabled(false);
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

		infoGrid.addComponent(additionalRemarksLabel, 0, 5);
		infoGrid.addComponent(additionalRemarksTxt, 1, 5, 5, 5);
	}

	// 编辑界面对应的按钮的创建
	public void buildEditBtn() {
		infoPanel.removeAllHeaderComponents();
		
		infoPanel.addHeaderBtns(cancel);
		infoPanel.addHeaderBtns(submit);
	}

	// 显示主项信息Label界面的创建
	public void buildInfo() {
		infoGrid.removeAllComponents();
		infoGrid.removeStyleName("erp-form");
		infoGrid.setSpacing(false);
		infoGrid.addStyleName("erp-form-view");

		// 长协合同号
		Label ltContractRef = new Label(StringConstants.LongTermContract_ref);
		ltContractRef.addStyleName("erp-control-label");
		ltContractRefLabel = new Label();
		ltContractRefLabel.addStyleName("erp-form-control");
		ltContractRefLabel.setContentMode(ContentMode.HTML);

		// 状态
		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-control-label");
		statusLabel = new Label();
		statusLabel.addStyleName("erp-form-control");

		// 对手方
		Label counterparty = new Label(StringConstants.LongTermContract_Counterparty);
		counterparty.addStyleName("erp-control-label");
		counterpartyLabel = new Label();
		counterpartyLabel.addStyleName("erp-form-control");
		counterpartyLabel.setContentMode(ContentMode.HTML);

		// 中介方
		Label broker = new Label(StringConstants.LongTermContract_broker);
		broker.addStyleName("erp-control-label");
		brokerLabel = new Label();
		brokerLabel.addStyleName("erp-form-control");
		brokerLabel.setContentMode(ContentMode.HTML);

		// 实际买家/等同效力方
		Label regardAs = new Label(StringConstants.LongTermContract_regardAs);
		regardAs.addStyleName("erp-control-label");
		regardAsLabel = new Label();
		regardAsLabel.addStyleName("erp-form-control");
		regardAsLabel.setContentMode(ContentMode.HTML);

		// Counterparty Ref.
		Label counterpartyRef = new Label(StringConstants.COUNTERPARY_REF);
		counterpartyRef.addStyleName("erp-control-label");
		counterpartyRefLabel = new Label();
		counterpartyRefLabel.addStyleName("erp-form-control");
		counterpartyRefLabel.setContentMode(ContentMode.HTML);

		// 交易员
		Label trader = new Label(StringConstants.Trader);
		trader.addStyleName("erp-control-label");
		traderLabel = new Label();
		traderLabel.addStyleName("erp-form-control");
		traderLabel.setContentMode(ContentMode.HTML);

		Label intBu = new Label(StringConstants.Int_BU);
		intBu.addStyleName("erp-control-label");
		intBuLabel = new Label();
		intBuLabel.addStyleName("erp-form-control");
		intBuLabel.setContentMode(ContentMode.HTML);

		// 合同签署日
		Label contractDate = new Label(StringConstants.LongTermContract_Date);
		contractDate.addStyleName("erp-control-label");
		contractDateLabel = new Label();
		contractDateLabel.addStyleName("erp-form-control");
		contractDateLabel.setContentMode(ContentMode.HTML);

		// 合同有效期
		Label contractExpiredDate = new Label(StringConstants.LongTermContractExpired_Date);
		contractExpiredDate.addStyleName("erp-control-label");
		contractExpiredDateLabel = new Label();
		contractExpiredDateLabel.addStyleName("erp-form-control");
		contractExpiredDateLabel.setContentMode(ContentMode.HTML);

		// 操作员
		Label operator = new Label(StringConstants.OPERATION_USER);
		operator.addStyleName("erp-control-label");
		operatorLabel = new Label();
		operatorLabel.addStyleName("erp-form-control");
		operatorLabel.setContentMode(ContentMode.HTML);

		// 长协重量
		Label quantity = new Label(StringConstants.QUANTITY);
		quantity.addStyleName("erp-control-label");
		quantityLabel = new Label();
		quantityLabel.addStyleName("erp-form-control");
		quantityLabel.setContentMode(ContentMode.HTML);

		// 重量单位
		Label quantityUnit = new Label(StringConstants.Unit);
		quantityUnit.addStyleName("erp-control-label");
		quantityUnitLabel = new Label();
		quantityUnitLabel.addStyleName("erp-form-control");
		quantityUnitLabel.setContentMode(ContentMode.HTML);

		Label additionalRemarks = new Label("Additional Remarks");
		additionalRemarks.addStyleName("erp-control-label");
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		additionalRemarksLabel.setContentMode(ContentMode.HTML);

		infoGrid.addComponent(ltContractRef, 0, 0);
		infoGrid.addComponent(ltContractRefLabel, 1, 0, 3, 0);
		infoGrid.addComponent(status, 4, 0);
		infoGrid.addComponent(statusLabel, 5, 0);

		infoGrid.addComponent(counterparty, 0, 1);
		infoGrid.addComponent(counterpartyLabel, 1, 1);
		infoGrid.addComponent(broker, 2, 1);
		infoGrid.addComponent(brokerLabel, 3, 1);
		infoGrid.addComponent(regardAs, 4, 1);
		infoGrid.addComponent(regardAsLabel, 5, 1);

		infoGrid.addComponent(counterpartyRef, 0, 2);
		infoGrid.addComponent(counterpartyRefLabel, 1, 2);
		infoGrid.addComponent(trader, 2, 2);
		infoGrid.addComponent(traderLabel, 3, 2);
		infoGrid.addComponent(intBu, 4, 2);
		infoGrid.addComponent(intBuLabel, 5, 2);

		infoGrid.addComponent(contractDate, 0, 3);
		infoGrid.addComponent(contractDateLabel, 1, 3);
		infoGrid.addComponent(contractExpiredDate, 2, 3);
		infoGrid.addComponent(contractExpiredDateLabel, 3, 3);
		infoGrid.addComponent(operator, 4, 3);
		infoGrid.addComponent(operatorLabel, 5, 3);

		infoGrid.addComponent(quantity, 0, 4);
		infoGrid.addComponent(quantityLabel, 1, 4);
		infoGrid.addComponent(quantityUnit, 2, 4);
		infoGrid.addComponent(quantityUnitLabel, 3, 4, 5, 4);

		infoGrid.addComponent(additionalRemarks, 0, 5);
		infoGrid.addComponent(additionalRemarksLabel, 1, 5, 5, 5);

	}

	// 显示主项信息界面对应编辑按钮的创建
	public void buildBtn() {

		infoPanel.removeAllHeaderComponents();
		infoPanel.removeAllFooterComponents();
		
		Set<Integer> set = new HashSet<>();
		set.add(ContractStatusEnum.getInstance().Long_Term_Draft.getId());
		set.add(ContractStatusEnum.getInstance().Long_Term_Rejected.getId());
		
		if (longTermContract.getStatus() == null) {
			
		} else {
			int status = longTermContract.getStatus().getId().intValue();
			if (set.contains(status)) {

				infoPanel.addHeaderBtns(postBtn);
				infoPanel.addHeaderBtns(editBtn);
				
				infoPanel.addFooterCompents(commAdd, "left");
			} else if (status == ContractStatusEnum.getInstance().Long_Term_Confirm.getId()) {
//				infoPanel.addHeaderBtns(cancelPost);
				infoPanel.addHeaderBtns(amendBtn);
			} else if (status == ContractStatusEnum.getInstance().Long_Term_Amend.getId()) {
				infoPanel.addHeaderBtns(amendCancelBtn);
				infoPanel.addHeaderBtns(amendPostBtn);
				infoPanel.addHeaderBtns(editBtn);
			}
		}
	}

	public void refreshData() {
		// 显示数据
		displayData();
	}

	public void initDate(LongTermContract longTermContract) {
		this.longTermContract = longTermContract;
		this.amendContract = null;
		
		Set<Integer> set = new HashSet<>();
		set.add( ContractStatusEnum.getInstance().Long_Term_Amend.getId());
		set.add( ContractStatusEnum.getInstance().Long_Term_Amend_Posted.getId());
		set.add( ContractStatusEnum.getInstance().Long_Term_Amend_Rejected.getId());
		
		if (longTermContract.getStatus() != null && set.contains(longTermContract.getStatus().getId())) {
			amendContract = longTermContractAmendService.findLatestAmend(longTermContract.getId());
		}

		// 意向信息
		buildInfo();
		// 编辑按钮
		buildBtn();
		// 显示数据
		displayData();

		buildFileUpload();

		refreshCommodity();
	}

	public void displayData() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		String txt = StringUtils.ObjectToString(longTermContract.getLtContractRef());
		String amendTxt = "";
		if (amendContract != null)
			amendTxt = StringUtils.isTrimEmpty(amendContract.getLtContractRef()) ? " " : amendContract.getLtContractRef();

		ltContractRefLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getIntBu() != null)
			txt = longTermContract.getIntBu().getName();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getIntBu() == null ? "" : amendContract.getIntBu().getName();
		
		intBuLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getCounterparty() != null)
			txt = longTermContract.getCounterparty().getCompanyCode();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getCounterparty() == null ? " " : amendContract.getCounterparty().getCompanyCode();
		
		counterpartyLabel.setValue(getAmend(txt, amendTxt));
		
		if (longTermContract.getStatus() != null)
			statusLabel.setValue(contractStatusService.findById(longTermContract.getStatus().getId()).getStatusName());
		
		txt = "";
		if (longTermContract.getTrader() != null)
			txt = longTermContract.getTrader().getUserid();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getTrader() == null ? " " : amendContract.getTrader().getUserid();
		
		traderLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getOperator() != null)
			txt = longTermContract.getOperator().getUserid();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getOperator() == null ? " " : amendContract.getOperator().getUserid();
		
		operatorLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getBroker() != null)
			txt = longTermContract.getBroker().getCompanyCode();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getBroker() == null ? " " : amendContract.getBroker().getCompanyCode();
		
		brokerLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getContractDate() != null)
			txt = sdf.format(longTermContract.getContractDate());
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getContractDate() == null ? " " : sdf.format(amendContract.getContractDate());
		
		contractDateLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getContractExpiredDate() != null)
			txt = sdf.format(longTermContract.getContractExpiredDate());
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getContractExpiredDate() == null ? " " : sdf.format(amendContract.getContractExpiredDate());
		
		contractExpiredDateLabel.setValue(getAmend(txt, amendTxt));
		
		txt = FormatUtil.formatBigDecimal(longTermContract.getQuantity());
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getQuantity() == null ? " " : FormatUtil.formatBigDecimal(amendContract.getQuantity());
		
		quantityLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getQuantityUnit() != null)
			txt = longTermContract.getQuantityUnit().getName();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getQuantityUnit() == null ? " " : amendContract.getQuantityUnit().getName();
		
		quantityUnitLabel.setValue(getAmend(txt, amendTxt));
		
		txt = "";
		if (longTermContract.getRegardAs() != null)
			txt = longTermContract.getRegardAs().getCompanyCode();
		amendTxt = "";
		if (amendContract != null)
			amendTxt = amendContract.getRegardAs() == null ? " " : amendContract.getRegardAs().getCompanyCode();
		
		regardAsLabel.setValue(getAmend(txt, amendTxt));
		
		txt =StringUtils.ObjectToString(longTermContract.getCounterpartyRef());
		amendTxt = "";
		if (amendContract != null)
			amendTxt = StringUtils.isTrimEmpty(amendContract.getCounterpartyRef()) ? " " : amendContract.getCounterpartyRef();
		
		counterpartyRefLabel.setValue(getAmend(txt, amendTxt));
		
		txt =StringUtils.ObjectToString(longTermContract.getAdditionalRemarks());
		amendTxt = "";
		if (amendContract != null)
			amendTxt = StringUtils.isTrimEmpty(amendContract.getAdditionalRemarks()) ? " " : amendContract.getAdditionalRemarks();
		
		additionalRemarksLabel.setValue(getAmend(txt, amendTxt));
	}
	
	private String getAmend(String txt, String amendTxt) {
		if (amendTxt != null && !amendTxt.equals("") && !amendTxt.equals(txt)) {
			return "<span class=\"erp-txt-lineth erp-txt-red\">" + amendTxt + "</span>" + txt;
		} else {
			return txt;
		}
	}

	// 编辑后信息的更新
	public void updateData() {
		ltContractRefTxt.setValue(StringUtils.ObjectToString(longTermContract.getLtContractRef()));
		if (longTermContract.getIntBu() != null)
			intBuBox.setValue(longTermContract.getIntBu());
		if (longTermContract.getCounterparty() != null)
			counterpartyBox.setValue(longTermContract.getCounterparty());
		if (longTermContract.getStatus() != null)
			statusTxt.setValue(contractStatusService.findById(longTermContract.getStatus().getId()).getStatusName());
		if (longTermContract.getTrader() != null)
			traderBox.setValue(longTermContract.getTrader());
		if (longTermContract.getOperator() != null)
			operatorTxt.setValue(longTermContract.getOperator().getUserid());
		if (longTermContract.getBroker() != null)
			brokerBox.setValue(longTermContract.getBroker());
		if (longTermContract.getContractDate() != null)
			contractDateField.setValue(longTermContract.getContractDate());
		if (longTermContract.getContractExpiredDate() != null)
			contractExpiredDateField.setValue(longTermContract.getContractExpiredDate());
		quantityTxt.setValue(longTermContract.getQuantity().toString());
		if (longTermContract.getQuantityUnit() != null)
			quantityUnitBox.setValue(longTermContract.getQuantityUnit());
		if (longTermContract.getRegardAs() != null)
			regardAsBox.setValue(longTermContract.getRegardAs());
		counterpartyRefTxt.setValue(StringUtils.ObjectToString(longTermContract.getCounterpartyRef()));
		additionalRemarksTxt.setValue(StringUtils.ObjectToString(longTermContract.getAdditionalRemarks()));
	}

	public LongTermContract getLongTermContract() {
		return longTermContract;
	}

	public void setLongTermContract(LongTermContract longTermContract) {
		this.longTermContract = longTermContract;
	}

	// 主项中点击提交的方法
	public void submit() {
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

		longTermContract.setQuantity(new BigDecimal(quantityTxt.getValue()));

		if (quantityUnitBox.getValue() != null)
			longTermContract.setQuantityUnit((Item) quantityUnitBox.getValue());

		if (regardAsBox.getValue() != null)
			longTermContract.setRegardAs((Company) regardAsBox.getValue());

		longTermContract.setCounterpartyRef(counterpartyRefTxt.getValue());

		longTermContract.setAdditionalRemarks(additionalRemarksTxt.getValue());

		longTermContractService.save(longTermContract);
	}
	
	// 主项中点击提交的方法
	public void amendSubmit() {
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

		longTermContract.setQuantity(new BigDecimal(quantityTxt.getValue()));

		if (quantityUnitBox.getValue() != null)
			longTermContract.setQuantityUnit((Item) quantityUnitBox.getValue());

		if (regardAsBox.getValue() != null)
			longTermContract.setRegardAs((Company) regardAsBox.getValue());

		longTermContract.setCounterpartyRef(counterpartyRefTxt.getValue());

		longTermContract.setAdditionalRemarks(additionalRemarksTxt.getValue());

		if (longTermContract.getStatus().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend) {

			LongTermContractAmend amend = new LongTermContractAmend();
			BeanUtils.copyProperties(longTermContract, amend);
			amend.setLongTermContract(longTermContract);
			Integer version = longTermContractAmendService.findMaxVersion(longTermContract);
			if(version == null){
				version = new Integer(1);
			} else {
				version =new Integer(version.intValue() + 1);
			}
			amend.setVersion(version);
			longTermContractAmendService.save(amend);

		} else {

			longTermContractService.save(longTermContract);
		}
	}

	// 刷新商品信息
	public void refreshCommodity() {
		CommodityInfo();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 用于显示商品信息
	public void CommodityInfo() {
		selectCommodityIdSet.clear();
		commodityLayout.removeAllComponents();

		List<LongTermContractCommodity> longTermContractCommodityList = longTermContractCommodityService
				.findByLongTermContract(longTermContract);
		if (!ObjectUtils.isEmpty(longTermContractCommodityList)) {
			int num = 1;
			for (LongTermContractCommodity longTermContractCommodity : longTermContractCommodityList) {
				if (longTermContractCommodity.getCommodity() == null)
					continue;

				Commodity commodity = longTermContractCommodity.getCommodity();

				selectCommodityIdSet.add(commodity.getId());

				// 容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityLayout.addComponent(commodityPanel);

				commodityPanel.addStyleName("erp-mr-10");

				commodityPanel.setHeader("Commodity Num. : " + num);

				commodityPanel.setWidth("");

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 11);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

				// Draft状态的，删除按钮可见
				if (longTermContract.getStatus().getId() == ItemConstants.LONG_TERM_CONTRACT_STATUS_DRAFT) {

					// 删除按钮
					Button commDel = new Button(StringConstants.DELETE);
					commDel.addStyleName("erp-btn erp-primary");
					commodityPanel.addHeaderBtns(commDel);

					// 资源删除
					commDel.addClickListener(e -> {
						UI.getCurrent().addWindow(buildDeleteMessageBox(longTermContractCommodity));
					});

				}

				Label nameLabel = new Label(StringConstants.COMMODITY_NAME + ":");
				nameLabel.addStyleName("erp-control-label");
				Label name = new Label();
				name.addStyleName("erp-form-control");
				commodityInfo.addComponent(nameLabel, 0, 0);
				commodityInfo.addComponent(name, 1, 0, 3, 0);

				Label shortNameLabel = new Label(StringConstants.COMMODITY_NAME_SHORT + ":");
				shortNameLabel.addStyleName("erp-control-label");
				Label shortName = new Label();
				shortName.addStyleName("erp-form-control");
				commodityInfo.addComponent(shortNameLabel, 0, 1);
				commodityInfo.addComponent(shortName, 1, 1);

				Label cnNameLabel = new Label(StringConstants.COMMODITY_NAME_CN + ":");
				cnNameLabel.addStyleName("erp-control-label");
				Label cnName = new Label();
				cnName.addStyleName("erp-form-control");
				commodityInfo.addComponent(cnNameLabel, 2, 1);
				commodityInfo.addComponent(cnName, 3, 1);

				Label groupLabel = new Label(StringConstants.COMMODITY_GROUP + ":");
				groupLabel.addStyleName("erp-control-label");
				Label group = new Label();
				group.addStyleName("erp-form-control");
				commodityInfo.addComponent(groupLabel, 0, 2);
				commodityInfo.addComponent(group, 1, 2, 3, 2);

				Label countryLabel = new Label(StringConstants.COMMODITY_COUNTRY + ":");
				countryLabel.addStyleName("erp-control-label");
				Label country = new Label();
				country.addStyleName("erp-form-control");
				commodityInfo.addComponent(countryLabel, 0, 3);
				commodityInfo.addComponent(country, 1, 3);

				Label manufactoryLabel = new Label(StringConstants.COMMODITY_MANUFACTORY + ":");
				manufactoryLabel.addStyleName("erp-control-label");
				Label manufactory = new Label();
				manufactory.addStyleName("erp-form-control");
				commodityInfo.addComponent(manufactoryLabel, 2, 3);
				commodityInfo.addComponent(manufactory, 3, 3);

				Label descLabel = new Label(StringConstants.COMMODITY_DESC + ":");
				descLabel.addStyleName("erp-control-label");
				Label description = new Label();
				description.addStyleName("erp-form-control");
				commodityInfo.addComponent(descLabel, 0, 4);
				commodityInfo.addComponent(description, 1, 4, 3, 4);

				if (commodity.getName() != null)
					name.setValue(commodity.getName());

				if (commodity.getGroup() != null && !StringUtils.isTrimEmpty(commodity.getGroup().getName()))
					group.setValue(commodity.getGroup().getName());
				else
					group.setValue("");

				if (!StringUtils.isTrimEmpty(commodity.getShortName()))
					shortName.setValue(commodity.getShortName());
				else
					shortName.setValue("");

				if (!StringUtils.isTrimEmpty(commodity.getCnName()))
					cnName.setValue(commodity.getCnName());
				else
					cnName.setValue("");

				if (commodity.getCountry() != null && !StringUtils.isTrimEmpty(commodity.getCountry().getName()))
					country.setValue(commodity.getCountry().getName());
				else
					country.setValue("");

				if (commodity.getManufactory() != null
						&& !StringUtils.isTrimEmpty(commodity.getManufactory().getCompanyName()))
					manufactory.setValue(commodity.getManufactory().getCompanyName());
				else
					manufactory.setValue("");

				if (!StringUtils.isTrimEmpty(commodity.getDescription()))
					description.setValue(commodity.getDescription());
				else
					description.setValue("");
				num++;
			}

		}

	}

	// 用户上传 确认意向的邮件
	private void buildFileUpload() {
		fileLayout.removeAllComponents();

		// 上传文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);
		fileLayout.addComponent(rightlayout);

		Label filename = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		Upload upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		upload.setEnabled(true);

		// 附件类型
		List<Item> list = itemService.findByGroup(ItemConstants.GROUP_ATTACHMENT_TYPE);

		// 清空合同附件
		contractEventFileList.clear();
		contractEventFileContainer.removeAllItems();

		// 展示上传文件表格
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 附件类型
		table.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
				itemContainer.addAll(list);
				// 合同类型的下拉框
				ComboBox typeBox = new ComboBox();
				typeBox.setContainerDataSource(itemContainer);
				typeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				typeBox.setItemCaptionPropertyId("name");
				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());

				// ComboBox的值改变时间
				typeBox.addValueChangeListener(e -> {
					if (typeBox.getValue() != null) {
						contractEventFile.setAttachmentType((Item) typeBox.getValue());
						contractEventFileService.save(contractEventFile);
					}
				});

				return typeBox;

			}
		});
		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FtpSource ftpSource = context.getBean(FtpSource.class, newName);
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(ftpSource, oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					// 删除的弹窗
					UI.getCurrent().addWindow(buildDeleteFileMessageBox(contractEventFile, ftpSource, table));
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		rightlayout.addComponents(filename, upload, table);

		// 点击上传
		FtpHelper helper = context.getBean(FtpHelper.class, "/ERP/EventFile/");
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Long Term Contract");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(longTermContract.getId());
				// 讲附件保存到FTP中，同时生成记录
				helper.storeFile(contractEventFile.getFileLocation(),
						new ByteArrayInputStream(receiver.getFos().toByteArray()));
				contractEventFileService.save(contractEventFile);

				// 更新Table数据
				refreshUploadFile(table);

			}

		});
		refreshUploadFile(table);
	}

	private void refreshUploadFile(Table table) {
		contractEventFileList.clear();
		contractEventFileList.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Long Term Contract",
				longTermContract.getId()));
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(contractEventFileList.size());
	}

	// 删除文件
	private void deleteFile(ContractEventFile contractEventFile, FtpSource ftpSource, Table table) {
		if (contractEventFile.getId() == null) {
			return;
		}
		// Delete this file from FTP and DB
		ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
		contractEventFileService.delete(contractEventFile);

		contractEventFileList.remove(contractEventFile);
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(table.getItemIds().size());

	}

	public void delete(LongTermContractCommodity longTermContractCommodity) {
		longTermContractCommodityService.delete(longTermContractCommodity);

		refreshCommodity();
	}

	public MessageBox buildDeleteMessageBox(LongTermContractCommodity longTermContractCommodity) {
		// 消息删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			delete(longTermContractCommodity);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	// 删除上传文件提示框
	public MessageBox buildDeleteFileMessageBox(ContractEventFile contractEventFile, FtpSource ftpSource, Table table) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete ？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteFile(contractEventFile, ftpSource, table);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;

	}
}
