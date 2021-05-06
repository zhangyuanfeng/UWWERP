package com.bpt.ui.view.physical.intention.detail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.EmailLog;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.entity.TradeRecord;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.EmailLogService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.service.TradeRecordService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.excel.tradeRecord.AddTradeRecordUSWindow;
import com.bpt.ui.view.message.EmailDataSourceHelper;
import com.bpt.ui.view.message.SendEmailWindow;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.util.ERPPanel;
import com.bpt.util.FormatUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.client.ui.calendar.schedule.DateUtil;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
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
	private TaskService taskService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private RuntimeService runtimeService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ActivityControlService activityControlService;
	private EmailDataSourceHelper emailDataSourceHelper;
	@Autowired
	private EmailService emailService;
	@Autowired
	private EmailLogService emailLogService;
	@Autowired
	private LongTermContractService longTermContractService;
	
	private final Logger logger = LoggerFactory.getLogger(SendEmailWindow.class);
	
	@Autowired
	private CommodityService commodityService;
	private Contract contract;
	private TextField intentionRef;
	private OptionGroup roleValueBox;
	private ErpComboBox counterpartyBox;
	private ComboBox traderBox;
	private ComboBox operationUserBox;
	private ErpComboBox brokerBox;
	private ComboBox regardCounterpartyValue;
	private VerticalLayout mainLayout;
	private Button editBtn;
	private ComboBox profitCenterBox;
	private TextField commissionRateValue;
	private Label commissionRateValueLabel;
	private Label intentionRefLabel;
	private Label roleLLabel;
	private Label counterpartyLLabel;
	private Label traderLLabel;
	private Label brokerLLabel;
	private Label regardCounterpartyLabel;
	private Label statusValueLabel;
	private Label profitCenterLabel;
	private Label contractTypeLabel;
	private Label longtermContractLabel;
	private Button submitBtn;
	private Button postBtn;
	private ConfirmButton sendTradeBtn;
	private ConfirmButton cancelBtn;
	private ConfirmButton deleteBtn;
	private ConfirmButton cancelPost;
	private HorizontalLayout commodityLayout;
	private GridLayout infoGrid;
	private VerticalLayout fileLayout;
	
	private Label contractDeadLineValueLabel;
	private DateField contractDeadLineValue;
	private Label contractDeadLineFiledLable;
	private Label contractDeadLineLabel;
	
	private ComboBox contractTypeValue;
	private ComboBox longTermContractValue;
	
	private Label LongTermContract;
	private Label longTermContractLabel;
	private BeanItemContainer<LongTermContract> longTermContractContainer;

	private AddIntentionCommodityWindow addIntentionCommodityWindow;

	// 2017-02-15 BE-40
	private ContractShipmentEventService contractShipmentEventService;
	private ContractStatusService contractStatusService;

	private CommodityTypicalValueService commodityTypicalValueService;

	private PriceIndexService priceComponentService;

	@Autowired
	private TradeRecordService tradeRecordService;
	
	private Button generateBtn;
	
	private Button tradeRecordBtn;

	private Button commAdd;

	private Button revokeBtn;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;
	// 意向容器
	private ERPPanel infoPanel;

	// private ComboBox offerTypeBox;
	private DateField offerDateDateField;

	private Label paymentTermLLabel;
	private Label offerDateLLabel;
	private ComboBox paymentTermBox;
	private TextField statusValue;
	private DateField offerConfirmDateField;

	// ftp想关
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	// 配置文件列表
	private BeanItemContainer<ContractEventFile> contractEventFileContainer = new BeanItemContainer<ContractEventFile>(
			ContractEventFile.class);

	public IntentionDetailView(@Autowired ApplicationContext context) {
		contractService = context.getBean(ContractService.class);

		itemService = context.getBean(ItemService.class);
		ftpService = context.getBean(FtpService.class);
		companyService = context.getBean(CompanyService.class);
		activityControlService = context.getBean(ActivityControlService.class);
		userService = context.getBean(UserService.class);

		contractStatusService = context.getBean(ContractStatusService.class);

		context.getBean(UserMemeberService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		priceComponentService = context.getBean(PriceIndexService.class);

		resourceComponentService = context.getBean(ResourceComponentService.class);

		commodityTypicalValueService = context.getBean(CommodityTypicalValueService.class);

		companyTeamService = context.getBean(CompanyTeamService.class);
		emailDataSourceHelper = context.getBean(EmailDataSourceHelper.class);
		setCaption("Offer");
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
		// 保存意向主项信息
		submitBtn.addClickListener(e -> {
			if (!judge()) {
				return;
			}
			submit();
			buildInfo();
			buildBtn();
			refreshData();
		});

		cancelBtn.addClickListener(e -> {
			buildInfo();
			buildBtn();
			refreshData();
		});

		// 撤销状态按钮，将意向状态由confirm转为draft
		revokeBtn.addClickListener(e -> {
			ContractStatus contractStatus = contractStatusService
					.findById(ItemConstants.CONTRACT_STATUS_IntentionDraft);
			contract = contractService.findById(contract.getId());
			// 判断该意向是否存在以及是否属于“意向”
			if (contract != null && contract.getStatusId().getStatusName().startsWith("Offer")) {
				contract.setStatusId(contractStatus);
				contract = contractService.save(contract);
				buildInfo();
				buildBtn();
				refreshData();
				refreshCommodity();
				// table刷新
				IntentionView intentionView = context.getBean(IntentionView.class);
				intentionView.refresh();
			} else {
				NotificationUtil.error(StringConstants.PLEASE_REFRESH_FIRST);
				return;
			}

		});

		cancelPost.addClickListener(e -> {
			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			boolean cancelPostFlag = true;
			for (Task task : taskList) {
				if (task.getName().equalsIgnoreCase("Biz Dept Mgr Approve")) {
					runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
				} else {
					cancelPostFlag = false;
				}
			}
			if (cancelPostFlag) {
				ContractStatus cs = new ContractStatus();
				cs.setId(ItemConstants.CONTRACT_STATUS_IntentionDraft);
				contract.setStatusId(cs);
				contractService.save(contract);

				UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
				IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
				view.refresh();
			} else {
				NotificationUtil.error("Team Leader has approval this offer. Can't cancel the approval loop.");
			}
		});
		
		sendTradeBtn.addClickListener(e->{
			TradeRecord tradeRecord = new TradeRecord();
			
			List<Contractresource> commodityList = contractresourceService.findByContract(contract);
			
			// 先判断是否有资源
			if (commodityList.size()== 0) {
				// 提示当前意向下没有资源, 不可post
				NotificationUtil.error("No resources under current intent, cannot send to USD Trade Info");
				return;
			}
			
			String priceShort = "";
			String qty = "";
			String fe = "";
			String commodityName = "";
			String comment = "";
			
			Contractresource resource = commodityList.get(0);
			
			priceShort = resource.getPriceDetail();
			qty = resource.getQuantity().toString();
			comment = resource.getResourceRef();
			Commodity commodityOne = commodityService.findById(resource.getCommodityId());
			tradeRecord.setCommodityId(commodityOne.getId());
			PriceIndex priceIndex = new PriceIndex();
			priceIndex.setId(ItemConstants.PRICE_INDEX_FE);
			if(commodityOne!=null){
				commodityName = commodityOne.getName();
				CommodityTypicalValue typicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(commodityOne, priceIndex);
				if(typicalValue!=null)
					fe = typicalValue.getStandardValue();
			}

			if(commodityList.size()> 1){
				Contractresource resourceTwo = commodityList.get(1);
				priceShort = priceShort + "/" + resourceTwo.getPriceDetail();
				qty = qty + "/" + resourceTwo.getQuantity().toString();		
				comment = comment + "/" + resourceTwo.getResourceRef();
				Commodity commodityTwo = commodityService.findById(resourceTwo.getCommodityId());
				tradeRecord.setSecondCommodity(commodityTwo.getId());
				commodityName = commodityName + "/" + commodityTwo.getName();
				CommodityTypicalValue typicalValue = commodityTypicalValueService.findByCommodityAndPriceComponent(commodityTwo, priceIndex);
				if(typicalValue!=null)
					fe = fe + "/" + typicalValue.getStandardValue();
			}

			Item tradeMethod = new Item();
			tradeMethod.setId(ItemConstants.ITEM_TRADEMETHOD_OPENBID);
			tradeRecord.setTradeMethod(tradeMethod);
			tradeRecord.setTradeDate(contract.getOfferDate());
			tradeRecord.setPriceShort(priceShort);
			tradeRecord.setQty(qty);
			tradeRecord.setTradeType(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem());
			tradeRecord.setFe(fe);
			tradeRecord.setLaycanStart(resource.getLaycanStartDate());
			tradeRecord.setLaycanEnd(resource.getLaycanEndDate());
			tradeRecord.setCommodityName(commodityName);
			tradeRecord.setComment(comment);
			tradeRecordService.save(tradeRecord);
			
			buildBtn();
		});

		// 审批
		postBtn.addClickListener(e -> {
			// 先判断是否有资源
			if (commodityLayout == null || commodityLayout.getComponentCount() == 0) {
				// 提示当前意向下没有资源, 不可post
				NotificationUtil.error("No resources under current intent, not Post.");
				return;
			}
			contract.setOfferConfirmationDate(new Date());
			contract.setContractDate(new Date());

			// ERP-189
			contract.setCreateBy(getCurrentUser());
			contract.setCreateTime(new Date());

			contractService.save(contract);

			String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"OfferConfirm");

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processDefinitionKey(flowName)
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "ReSubmit");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			if (taskList.size() == 0) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(flowName).latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contract.getId()).toString());
				formService.submitStartFormData(processDefintition.getId(), variables);
				
				//Send Email 进口PSU资源
				if(contract.getProfitCenter().getId().intValue() == 14 && contract.getRoleId().getId() == 1) {
					List<Contractresource> resourceList = contractresourceService.findByContract(contract);
					if(resourceList.size()>0) {
						Contractresource resource = resourceList.get(0);
						List<EmailLog> emailList = emailLogService.findByLinkIdAndLinkType(resource.getId(), "Resource");
						if(emailList.size()==0) {
							EmailDataSource emailContent = emailDataSourceHelper.buildEmailDataSource(resource);
							try {
								// 发送附件
								Email email = new Email();
								email.setSubject(emailContent.getSubjetct());
								
								StringBuffer contentBuffer = new StringBuffer();
			
								List<String> content = emailContent.getContent();
								for (String line : content) {
									contentBuffer.append(line);
									contentBuffer.append("<br>");
								}
			
								contentBuffer.append("------------------").append("<br>");
								contentBuffer.append(getCurrentUser().getUserid()).append("<br>").append("<br>");
			
								if (emailContent.getLinkId() != null) {
									List<EmailLog> emailLogs = emailLogService.findByLinkId(emailContent.getLinkId());
									for (EmailLog emailLog : emailLogs) {
										contentBuffer.append(emailLog.getContent());
									}
								}
								
								String[] addressesArray = ItemEnum.getInstance().EMAIL_RECEIVER_DEFAULT_RECEIVER.getItem().getDescription().split(";");
								List<String> addressesList = Arrays.asList(addressesArray);
								
								String[] addressesCCArray = contract.getProfitCenter().getTeamEmail().split(";");
								List<String> addressesCCList = Arrays.asList(addressesCCArray);
								
								Commodity commodity = commodityService.findById(resource.getCommodityId());
								if(commodity.getDescription().contains("生铁")||commodity.getDescription().contains("HBI")||commodity.getDescription().contains("方坯")) {
									String[] pigironaddressesArray = ItemEnum.getInstance().EMAIL_RECEIVER_PIGIRON.getItem().getDescription().split(";");
									addressesList.addAll(Arrays.asList(pigironaddressesArray));
								}
								
								email.setContent(contentBuffer.toString());
								emailService.sendEmail(email, addressesList,addressesCCList);
			
								// 生成日志
								Date sendDate = new Date();
								User sendUser = getCurrentUser();
								String linkType = emailContent.getLinkType();
			
								List<Integer> linkIds = new ArrayList<>();
								if (linkType.equals("Resource")) {
									// 对于Resource，将该邮件存储到关联的每一个资源上
									List<Contractresource> contractresources = contractresourceService
											.findSameVesselResourceByResource(resource);
									for (Contractresource contractresource : contractresources)
										linkIds.add(contractresource.getId());
								} else {
									linkIds.add(emailContent.getLinkId());
								}
			
								for (Integer linkId : linkIds) {
									EmailLog emailLog = new EmailLog();
									emailLog.setContent(contentBuffer.toString());
									emailLog.setSubject(emailContent.getSubjetct());
									emailLog.setSendTime(sendDate);
									emailLog.setSendUser(sendUser);
									emailLog.setLinkType(linkType);
									emailLog.setLinkId(linkId);
									emailLogService.save(emailLog);
								}
							} catch (Exception e2) {
								e2.printStackTrace();
								logger.error(e2.getMessage());
							}
						}
					}
				}
			}
			
			UI.getCurrent().getNavigator().navigateTo(IntentionView.INTENTION_VIEW);
			IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
			view.refresh();
		});

		deleteBtn.addClickListener(e -> {

			String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"OfferConfirm");

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Contract")
					.processDefinitionKey(flowName)
					.processVariableValueEquals("eventId", new Integer(contract.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Cancel");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			if (taskList.size() == 0) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(flowName).latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", "R");
				variables.put("eventType", "Contract");
				variables.put("eventAction", "Cancel");
				variables.put("eventId", new Integer(contract.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);
			}
			List<Contractresource> resourceList = contractresourceService.findByContract(contract);
			for (Contractresource resource : resourceList) {
				updateCounterPartyResource(resource);
			}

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
		
		tradeRecordBtn.addClickListener(e->{
			GenerateTradeRecordUSWindow window = context.getBean(GenerateTradeRecordUSWindow.class);
			window.initData(contract);
			UI.getCurrent().addWindow(window);
		});

		commAdd.addClickListener(e -> {
			addIntentionCommodityWindow = context.getBean(AddIntentionCommodityWindow.class);
			Contractresource resourceItem = new Contractresource();
			// addIntentionCommodityWindow.setWidth("1000");
			resourceItem.setContract(contract);
			resourceItem.setQuantity(new BigDecimal("0"));
			resourceItem.setTolerancePlus(new BigDecimal("10.0"));
			resourceItem.setToleranceMinus(new BigDecimal("10.0"));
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
		mainLayout.addStyleName("erp-box-block erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);
		//
		/*----------------------------意向详情----------------------------------------*/
		// 容器
		infoPanel = new ERPPanel();
		infoPanel.setWidth("");
		infoPanel.setHeader("Offer Detail");
		mainLayout.addComponent(infoPanel);

		// gridview
		infoGrid = new GridLayout(6, 5);
		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSizeUndefined();
		// infoGrid.setSpacing(true);
		infoPanel.addBodyContent(infoGrid);

		// 附件
		fileLayout = new VerticalLayout();
		mainLayout.addComponent(fileLayout);

		// 布局
		commodityLayout = new HorizontalLayout();
		commodityLayout.setSizeFull();
		commodityLayout.addStyleName("erp-scrollable-x");
		mainLayout.addComponent(commodityLayout);

		/*--------------------------------------------------------------------*/

		editBtn = new Button(StringConstants.EDIT);
		editBtn.addStyleName("erp-btn erp-primary");

		// 审批
		postBtn = new Button(StringConstants.Post);
		postBtn.addStyleName("erp-btn erp-primary");

		generateBtn = new Button(StringConstants.Generate_Contract);
		generateBtn.addStyleName("erp-btn erp-dark");
		
		tradeRecordBtn = new Button("AddTradeRecord");
		tradeRecordBtn.addStyleName("erp-btn erp-dark");

		deleteBtn = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
		deleteBtn.addStyleName("erp-btn erp-primary");
		
		sendTradeBtn = new ConfirmButton("Add TradeInfo","Do You Want to Add this Offer to USD Trade Info report？");
		sendTradeBtn.addStyleName("erp-btn erp-primary");

		cancelPost = new ConfirmButton(StringConstants.Cancel_Post, StringConstants.CONFIRM_CANCEL);
		cancelPost.addStyleName("erp-btn erp-primary");

		// 提交
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");

		// 取消
		cancelBtn = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
		cancelBtn.addStyleName("erp-btn erp-primary");

		revokeBtn = new Button(StringConstants.REVOKE);
		revokeBtn.addStyleName("erp-btn erp-primary");

		// 新增资源
		commAdd = new Button(StringConstants.Add_Commodity);
		commAdd.addStyleName("erp-btn erp-primary");
		infoPanel.addFooterCompents(commAdd, "left");

	}

	// 编辑意向主项界面的创建
	public void editInfo() {
		infoGrid.removeAllComponents();
		infoGrid.removeStyleName("erp-form-view");
		infoGrid.setSpacing(true);
		infoGrid.removeStyleName("erp-form-view");
		infoGrid.addStyleName("erp-form");

		// 意向号
		Label ContractReference = new Label(StringConstants.OFFER_REF);
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRef = new TextField();
		intentionRef.setEnabled(false);
		intentionRef.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRef, 1, 0);

		// 合同角色
		Label roleLabel = new Label(StringConstants.BUY_SELL);
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleValueBox = new OptionGroup();
		roleValueBox.addStyleName("erp-radio");
		roleValueBox.setRequired(true);
		roleValueBox.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValueBox.setContainerDataSource(roleValueContainer);
		roleValueBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValueBox.setItemCaptionPropertyId("name");
		roleValueBox.setEnabled(false);
		infoGrid.addComponent(roleValueBox, 3, 0);

		// Status
		contractDeadLineFiledLable = new Label(StringConstants.CONTRACT_DEADLINE);
		contractDeadLineFiledLable.addStyleName("erp-control-label");
		infoGrid.addComponent(contractDeadLineFiledLable, 4, 0);
		contractDeadLineValue = new DateField();
		contractDeadLineValue.addStyleName("erp-form-control");
		contractDeadLineValue.setRequired(true);
		contractDeadLineValue.setRequiredError("Contract DeadLine Value can not be null.");
		infoGrid.addComponent(contractDeadLineValue, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label(StringConstants.OFFER_COUNTERY_PARTY);
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyBox = new ErpComboBox();
		counterpartyBox.addStyleName("erp-form-control");
		counterpartyBox.setRequired(true);
		counterpartyBox.setRequiredError("Offer Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyBox.setContainerDataSource(CounterpartyValueContainer);
		infoGrid.addComponent(counterpartyBox, 1, 1);

		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 2, 1);
		traderBox = new ComboBox();
		traderBox.addStyleName("erp-form-control");
		traderBox.setRequired(true);
		traderBox.setRequiredError("Trader can not be null.");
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
		offerDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerDateLabel, 0, 2);
		offerDateDateField = new DateField();
		offerDateDateField.addStyleName("erp-form-control");
		offerDateDateField.setRequired(true);
		offerDateDateField.setRequiredError("Offer Date can not be null.");
		infoGrid.addComponent(offerDateDateField, 1, 2);

		// Operation User
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(operationUserLabel, 2, 2);
		operationUserBox = new ComboBox();
		operationUserBox.addStyleName("erp-form-control");
		operationUserBox.setRequired(true);
		operationUserBox.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		operationUserBox.setContainerDataSource(OperationUserValueContainer);
		operationUserBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserBox.setItemCaptionPropertyId("userid");
		operationUserBox.setEnabled(false);
		infoGrid.addComponent(operationUserBox, 3, 2);

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(paymentTermLabel, 4, 2);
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
		infoGrid.addComponent(paymentTermBox, 5, 2);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 0, 3);
		brokerBox = new ErpComboBox();
		brokerBox.addStyleName("erp-form-control");
		List<Company> BrokerValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		brokerBox.setContainerDataSource(BrokerValueContainer);
		infoGrid.addComponent(brokerBox, 1, 3);
		brokerBox.addValueChangeListener(e->{
			Company broker = (Company) brokerBox.getValue();
			if(broker.getCommissionRate()!= null){
				commissionRateValue.setValue(broker.getCommissionRate());
			}else{
				commissionRateValue.setValue("");
			}
		});
		
		traderBox.addValueChangeListener(e -> {
			if (operationUserBox.getValue() == null && traderBox.getValue() != null) {
				operationUserBox.setValue((User) traderBox.getValue());
			}
		});

		// Regard As ，Required
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		regardCounterparty.addStyleName("erp-control-label");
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
		
		//commissionRate
		Label commissionRateLabel = new Label(StringConstants.commission_rate);
		commissionRateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(commissionRateLabel, 4, 3);
		
		commissionRateValue= new TextField();
		commissionRateValue.addStyleName("erp-form-control");
		infoGrid.addComponent(commissionRateValue, 5, 3);	
		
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
		contractTypeValue.setValue(contract.getContractTypeId());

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
		
		if (contract.getContractTypeId() != null) {
			if (contract.getContractTypeId().getName().startsWith("LTC")) {
				List<LongTermContract> longTermContractList = longTermContractService.findByConfirmStatus();
				longTermContractContainer.removeAllItems();
				longTermContractContainer.addAll(longTermContractList);
				
				longTermContractValue.setValue(contract.getLongTermContract());
			}
		}
		

		infoGrid.addComponent(longTermContractLabel, 2, 4);
		infoGrid.addComponent(longTermContractValue, 3, 4);

	}

	// 显示主项信息界面对应编辑按钮的创建
	public void buildBtn() {

		infoPanel.removeAllHeaderComponents();

		if (contract.getStatusId() != null
				&& contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionConfirm) {
			infoPanel.addHeaderBtns(revokeBtn);
			infoPanel.addHeaderBtns(generateBtn);
			infoPanel.addHeaderBtns(deleteBtn);
			infoPanel.addHeaderBtns(tradeRecordBtn);
		} else if (contract.getStatusId() != null
				&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			if(contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_BUYER){
				List<Contractresource> commodityList = contractresourceService.findByContract(contract);
				String comment = "";
				if(commodityList.size()> 1){
					Contractresource resource = commodityList.get(0);
					comment = resource.getResourceRef();
					if(commodityList.size()> 1){
						Contractresource resourceTwo = commodityList.get(1);
						comment = comment + "/" + resourceTwo.getResourceRef();
					}
					if(comment.equalsIgnoreCase("")){
						infoPanel.addHeaderBtns(sendTradeBtn);
					}else{
						List<TradeRecord> recordlist = tradeRecordService.findByComment(comment);
						if(recordlist.size()==0){
							infoPanel.addHeaderBtns(sendTradeBtn);
						}
					}
				}
			}
			infoPanel.addHeaderBtns(deleteBtn);
			infoPanel.addHeaderBtns(tradeRecordBtn);
			infoPanel.addHeaderBtns(editBtn);
			infoPanel.addHeaderBtns(postBtn);
			infoPanel.addFooterCompents(commAdd, "left");
		} else if (contract.getStatusId() != null
				&& contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionPosted) {
			infoPanel.addHeaderBtns(cancelPost);
			infoPanel.addHeaderBtns(tradeRecordBtn);
		} else {
			// actionLayout.setVisible(false);
		}
	}

	// 编辑界面对应的按钮的创建
	public void buildEditBtn() {
		infoPanel.removeAllHeaderComponents();
		infoPanel.addHeaderBtns(submitBtn);
		infoPanel.addHeaderBtns(cancelBtn);
	}

	// 显示主项信息Label界面的创建
	public void buildInfo() {
		infoGrid.removeAllComponents();
		infoGrid.setSpacing(false);
		infoGrid.addStyleName("erp-form-view");
		infoGrid.setSpacing(false);
		infoGrid.removeStyleName("erp-form");
		infoGrid.addStyleName("erp-form-view");

		// 意向号
		Label ContractReference = new Label(StringConstants.OFFER_REF);
		ContractReference.addStyleName("erp-control-label");
		infoGrid.addComponent(ContractReference, 0, 0);
		intentionRefLabel = new Label();
		intentionRefLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(intentionRefLabel, 1, 0);

		// 合同角色
		Label roleLabel = new Label(StringConstants.BUY_SELL);
		roleLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(roleLabel, 2, 0);
		roleLLabel = new Label();
		roleLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(roleLLabel, 3, 0);

		// Status
		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-control-label");
		infoGrid.addComponent(status, 4, 0);
		statusValueLabel = new Label();
		statusValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(statusValueLabel, 5, 0);

		// Counterparty
		Label counterpartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterpartyLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(counterpartyLabel, 0, 1);
		counterpartyLLabel = new Label();
		counterpartyLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(counterpartyLLabel, 1, 1);
		// Cost Center
		Label profitCenter = new Label(StringConstants.ProfitCenter);
		profitCenter.addStyleName("erp-control-label");
		profitCenterLabel = new Label();
		profitCenterLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(profitCenter, 2, 1);
		infoGrid.addComponent(profitCenterLabel, 3, 1);
		// Trader
		Label traderLabel = new Label(StringConstants.Trader);
		traderLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(traderLabel, 4, 1);
		traderLLabel = new Label();
		traderLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(traderLLabel, 5, 1);

		// Offer Date
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE);
		offerDateLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(offerDateLabel, 0, 2);
		offerDateLLabel = new Label();
		offerDateLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(offerDateLLabel, 1, 2);

		// Payment Type
		Label paymentTermLabel = new Label(StringConstants.Payment_Type);
		paymentTermLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(paymentTermLabel, 2, 2);
		paymentTermLLabel = new Label();
		paymentTermLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(paymentTermLLabel, 3, 2);

		// Broker
		Label brokerLabel = new Label(StringConstants.Broker);
		brokerLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(brokerLabel, 4, 2);
		brokerLLabel = new Label();
		brokerLLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(brokerLLabel, 5, 2);

		// Regard As
		Label regardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		regardCounterparty.addStyleName("erp-control-label");
		infoGrid.addComponent(regardCounterparty, 0, 3);
		regardCounterpartyLabel = new Label();
		regardCounterpartyLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(regardCounterpartyLabel, 1, 3);
		
		// commission_rate
		Label commissionRateValue = new Label(StringConstants.commission_rate);
		commissionRateValue.addStyleName("erp-control-label");
		infoGrid.addComponent(commissionRateValue, 2, 3);
		commissionRateValueLabel = new Label();
		commissionRateValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(commissionRateValueLabel, 3, 3);
		
		//sign_deadline
		contractDeadLineLabel = new Label(StringConstants.CONTRACT_DEADLINE);
		contractDeadLineLabel.addStyleName("erp-control-label");
		infoGrid.addComponent(contractDeadLineLabel, 4, 3);
		contractDeadLineValueLabel = new Label();
		contractDeadLineValueLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(contractDeadLineValueLabel, 5, 3);
		
		Label contractType = new Label(StringConstants.Offer_Type);
		contractType.addStyleName("erp-control-label");
		infoGrid.addComponent(contractType, 0, 4);
		contractTypeLabel = new Label();
		contractTypeLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(contractTypeLabel, 1, 4);
		
		LongTermContract = new Label("Long Term Contract:");
		LongTermContract.addStyleName("erp-control-label");
		infoGrid.addComponent(LongTermContract, 2, 4);
		longtermContractLabel = new Label();
		longtermContractLabel.addStyleName("erp-form-control");
		infoGrid.addComponent(longtermContractLabel, 3, 4);
		
	}

	public void refreshData() {
		intentionRefLabel.setValue(contract.getContractId());
		if (contract.getRoleId() != null) {
			roleLLabel.setValue(contract.getRoleId().getName());
		}

		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());

		if (contract.getOfferCounterparty() != null) {
			counterpartyLLabel.setValue(contract.getOfferCounterparty().getCompanyName());
		}
		if (contract.getProfitCenter() != null)
			profitCenterLabel.setValue(contract.getProfitCenter().getName());
		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());
		if (contract.getOfferDate() != null) {
			SimpleDateFormat formater = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			offerDateLLabel.setValue(formater.format(contract.getOfferDate()));
		}
		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		if (contract.getRegardCounterpartyId() != null)
			regardCounterpartyLabel.setValue(contract.getRegardCounterpartyId().getCompanyCode());
		if(contract.getCommissionRate() != null)
			commissionRateValueLabel.setValue(contract.getCommissionRate());
		
		if (contract.getRoleId().getName().equals("Buy")) {
			contractDeadLineValueLabel.setVisible(false);
			contractDeadLineLabel.setVisible(false);
		}else{
			contractDeadLineValueLabel.setVisible(true);
			contractDeadLineLabel.setVisible(true);
			SimpleDateFormat formate = new SimpleDateFormat("yyyy-MM-dd ", Locale.US);
			if(contract.getContractSignDeadline()!=null)
				contractDeadLineValueLabel.setValue(formate.format(contract.getContractSignDeadline()));
		}
		
		if(contract.getContractTypeId()!=null) {
			String txt = contract.getContractTypeId().getName();
			contractTypeLabel.setValue(txt);

			if (txt.startsWith("LTC")) {
				LongTermContract.setValue("Long Term Contract:");
				LongTermContract.setVisible(true);
				longtermContractLabel.setVisible(true);
				if (contract.getLongTermContract() != null) {
					longtermContractLabel.setValue(contract.getLongTermContract().getCounterpartyRef());
				}
			}else {
				LongTermContract.setVisible(false);
				longtermContractLabel.setVisible(false);
			}
		}else {
			contractTypeLabel.setValue("");
			LongTermContract.setVisible(false);
			longtermContractLabel.setVisible(false);
		}
	}

	public void initDate(Contract contract) {
		this.contract = contract;

		// 意向信息
		buildInfo();
		// 编辑按钮
		buildBtn();

		// Label初始化数据
		intentionRefLabel.setValue(contract.getContractId());

		if (contract.getRoleId() != null) {
			roleLLabel.setValue(contract.getRoleId().getName());
		} else {
			roleLLabel.setValue("");
		}
		if (contract.getProfitCenter() != null)
			profitCenterLabel.setValue(contract.getProfitCenter().getName());

		if (contract.getStatusId() != null)
			statusValueLabel.setValue(contract.getStatusId().getStatusName());
		if (contract.getOfferCounterparty() != null)
			counterpartyLLabel.setValue(contract.getOfferCounterparty().getCompanyName());
		if (contract.getTraderId() != null)
			traderLLabel.setValue(contract.getTraderId().getLastname() + contract.getTraderId().getFirstname());
		if (contract.getOfferDate() != null) {
			// 时间格式加上“hh:MM:ss”时，显示的并不是数据库里的时间，暂时屏蔽，只显示到日
			SimpleDateFormat formate = new SimpleDateFormat("yyyy-MM-dd ", Locale.US);
			offerDateLLabel.setValue(formate.format(contract.getOfferDate()));
		}
		if (contract.getPaymentTermId() != null)
			paymentTermLLabel.setValue(contract.getPaymentTermId().getName());
		if (contract.getBroker() != null)
			brokerLLabel.setValue(contract.getBroker().getCompanyName());
		if (contract.getRegardCounterpartyId() != null)
			regardCounterpartyLabel.setValue(contract.getRegardCounterpartyId().getCompanyCode());
		
		if(contract.getCommissionRate() != null)
			commissionRateValueLabel.setValue(contract.getCommissionRate());
		
		if (contract.getRoleId().getName().equals("Buy")) {
			contractDeadLineValueLabel.setVisible(false);
			contractDeadLineLabel.setVisible(false);
		}else{
			contractDeadLineValueLabel.setVisible(true);
			contractDeadLineLabel.setVisible(true);
			SimpleDateFormat formate = new SimpleDateFormat("yyyy-MM-dd ", Locale.US);
			if(contract.getContractSignDeadline()!=null)
				contractDeadLineValueLabel.setValue(formate.format(contract.getContractSignDeadline()));
		}

		if(contract.getContractTypeId()!=null) {
			String txt = contract.getContractTypeId().getName();
			contractTypeLabel.setValue(txt);

			if (txt.startsWith("LTC")) {
				LongTermContract.setValue("Long Term Contract:");
				LongTermContract.setVisible(true);
				longtermContractLabel.setVisible(true);
				if (contract.getLongTermContract() != null) {
					longtermContractLabel.setValue(contract.getLongTermContract().getCounterpartyRef());
				}
			}else {
				LongTermContract.setVisible(false);
				longtermContractLabel.setVisible(false);
			}
		}else {
			contractTypeLabel.setValue("");
			LongTermContract.setVisible(false);
			longtermContractLabel.setVisible(false);
		}
		
		CommodityInfo();

		if (contract.getStatusId() != null
				&& (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected)) {
			commAdd.setVisible(true);
		} else {
			commAdd.setVisible(false);
		}

		buildFileUpload(contract);

	}

	// 编辑后信息的更新
	public void updateData() {
		intentionRef.setValue(contract.getContractId());
		roleValueBox.setValue(contract.getRoleId());
//		statusValue.setValue(contract.getStatusId().getStatusName());

		counterpartyBox.setValue(contract.getOfferCounterparty());

		traderBox.setValue(contract.getTraderId());

		// offerTypeBox.setValue(contract.getOfferType());
		offerDateDateField.setValue(contract.getOfferDate());
		operationUserBox.setValue(contract.getOperationUserId());

		paymentTermBox.setValue(contract.getPaymentTermId());
		brokerBox.setValue(contract.getBroker());

		regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());

		profitCenterBox.setValue(contract.getProfitCenter());
		
		if(contract.getCommissionRate() != null)
			commissionRateValue.setValue(contract.getCommissionRate());
		
		if (contract.getRoleId().getName().equals("Buy")) {
			contractDeadLineValue.setVisible(false);
			contractDeadLineFiledLable.setVisible(false);
		}else{
			contractDeadLineValue.setVisible(true);
			contractDeadLineFiledLable.setVisible(true);
			contractDeadLineValue.setValue(contract.getContractSignDeadline());
		}
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	// 主项中点击提交的方法
	private void submit() {

		contract = getContract();
		contract.setContractId(intentionRef.getValue());
		contract.setRoleId((Item) roleValueBox.getValue());
		// 状态不修改
		contract.setOfferCounterparty((Company) counterpartyBox.getValue());
		CompanyTeam team = companyTeamService.findOne(24);
		contract.setCostCenter(team);
		contract.setTraderId((User) traderBox.getValue());

		// contract.setOfferType((Item) offerTypeBox.getValue());
		contract.setOfferDate(offerDateDateField.getValue());
		contract.setOperationUserId((User) operationUserBox.getValue());
		contract.setProfitCenter((CompanyTeam) profitCenterBox.getValue());
		contract.setPaymentTermId((Item) paymentTermBox.getValue());
		contract.setBroker((Company) brokerBox.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setOperationUserId(getCurrentUser());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());
		contract.setContractSignDeadline(contractDeadLineValue.getValue());
		contract.setCommissionRate(commissionRateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		Item type = (Item) contractTypeValue.getValue();

		if (type.getName().startsWith("LTC")) {
			contract.setLongTermContract((LongTermContract) longTermContractValue.getValue());
		} else {
			contract.setLongTermContract(null);
		}
		
		contractService.save(contract);
	}

	// 刷新商品信息
	public void refreshCommodity() {
		CommodityInfo();
	}

	// 2017-02-15 BE-40
	// 转化为合同
	private Contract UpdateMainInfo() {

		ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractDraft);
		contract.setStatusId(status);

		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

		contract.setCounterpartyId(contract.getOfferCounterparty());
		contract.setShipCounterpartyId(contract.getOfferCounterparty());
		contract.setInvoiceCounterpartyId(contract.getOfferCounterparty());

		contract.setOperationUserId(getCurrentUser());

		contract = contractService.save(contract);

		ContractShipmentEvent createEvent = new ContractShipmentEvent();
		createEvent.setContract(contract);

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);
		if (contractShipEvent == null) {
			createEvent.setEventId(contractEvent);
			createEvent.setEventName("Contract Create");
			createEvent.setCreateBy(getCurrentUser());
			createEvent.setEventTime(new Date());
			createEvent.setParamenterUpdateNeed(1);
			contractShipEvent = contractShipmentEventService.save(createEvent, null);
		}

		// 查询当前意向的确定邮件附件
		List<ContractEventFile> fileList = contractEventFileService.findByEventLinkTypeAndEventLinkId("Offer",
				contract.getId());
		if (fileList.size() > 0) {
			for (ContractEventFile contractEventFile : fileList) {
				contractEventFile.setContractShipmentEvent(contractShipEvent);
				contractEventFileService.save(contractEventFile);
			}
		}

		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		// 补充资源典型值
		for (Contractresource resourceItem : resourceList) {

			List<CommodityTypicalValue> typicalValueList = commodityTypicalValueService
					.findByCommodityId(resourceItem.getCommodityId());
			
			// boolean water = false;
			BigDecimal waterValue = new BigDecimal("0");
			PriceIndex water = priceComponentService.findById(ItemConstants.PRICE_INDEX_Moisture);
			CommodityTypicalValue waterTypicalValue = commodityTypicalValueService.findByCommodityIdAndPriceComponent(resourceItem.getCommodityId(),water);
			if (waterTypicalValue!=null && waterTypicalValue.getStandardValue()!=null) {
				waterValue = new BigDecimal(waterTypicalValue.getStandardValue());
			}else if(waterTypicalValue!=null && waterTypicalValue.getMaxValue()!=null) {
				waterValue = new BigDecimal(waterTypicalValue.getMaxValue());
			}else if(waterTypicalValue!=null && waterTypicalValue.getMinValue()!=null) {
				waterValue = new BigDecimal(waterTypicalValue.getMinValue());
			}
			
			
			// 重量
			if (resourceItem.getUint().getName().equals("DMT")) {
							ResourceComponent resourcecomponentDMT = new ResourceComponent();
							resourcecomponentDMT.setContractresource(resourceItem);
							PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
							PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
							resourcecomponentDMT.setEvent(contractShipEvent);
							resourcecomponentDMT.setPriceComponent(DMT);
							BigDecimal DMTValue = resourceItem.getQuantity();
							resourcecomponentDMT.setValue(DMTValue);
							resourcecomponentDMT.setComponentValueStage("Contract Value");
							resourcecomponentDMT
									.setMaxValue(DMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
											.divide(new BigDecimal("100")));
							resourcecomponentDMT
									.setMinValue(DMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
											.divide(new BigDecimal(" 100")));
							resourceComponentService.save(resourcecomponentDMT);

							BigDecimal WMTValue = DMTValue.multiply(new BigDecimal("100"))
									.divide(new BigDecimal("100").subtract(waterValue));
							ResourceComponent resourcecomponentWMT = new ResourceComponent();
							resourcecomponentWMT.setContractresource(resourceItem);
							resourcecomponentWMT.setEvent(contractShipEvent);
							resourcecomponentWMT.setPriceComponent(WMT);
							resourcecomponentWMT.setValue(WMTValue);
							resourcecomponentWMT.setComponentValueStage("Contract Value");
							resourcecomponentWMT
									.setMaxValue(WMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
											.divide(new BigDecimal("100")));
							resourcecomponentWMT
									.setMinValue(WMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
											.divide(new BigDecimal("100")));
							resourceComponentService.save(resourcecomponentWMT);

			} else {
							ResourceComponent resourcecomponentDMT = new ResourceComponent();
							resourcecomponentDMT.setContractresource(resourceItem);
							PriceIndex WMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_WMT);
							PriceIndex DMT = priceComponentService.findById(ItemConstants.PRICE_INDEX_DMT);
							resourcecomponentDMT.setEvent(contractShipEvent);
							resourcecomponentDMT.setPriceComponent(DMT);
							BigDecimal WMTValue = resourceItem.getQuantity();
							BigDecimal DMTValue = WMTValue.multiply(new BigDecimal("100").subtract(waterValue))
									.divide(new BigDecimal("100"));
							resourcecomponentDMT.setValue(DMTValue);
							resourcecomponentDMT.setComponentValueStage("Contract Value");
							resourcecomponentDMT
									.setMaxValue(DMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
											.divide(new BigDecimal("100")));
							resourcecomponentDMT
									.setMinValue(DMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
											.divide(new BigDecimal("100")));
							resourceComponentService.save(resourcecomponentDMT);

							ResourceComponent resourcecomponentWMT = new ResourceComponent();
							resourcecomponentWMT.setContractresource(resourceItem);
							resourcecomponentWMT.setEvent(contractShipEvent);
							resourcecomponentWMT.setPriceComponent(WMT);
							resourcecomponentWMT.setComponentValueStage("Contract Value");
							resourcecomponentWMT.setValue(WMTValue);
							resourcecomponentWMT
									.setMaxValue(WMTValue.multiply(new BigDecimal("100").add(resourceItem.getTolerancePlus()))
											.divide(new BigDecimal("100")));
							resourcecomponentWMT
									.setMinValue(WMTValue.multiply(new BigDecimal("100").subtract(resourceItem.getToleranceMinus()))
											.divide(new BigDecimal("100")));
							resourceComponentService.save(resourcecomponentWMT);
			}
						
			// 典型值
			for (CommodityTypicalValue typicalValue : typicalValueList) {
				ResourceComponent resourcecomponent = new ResourceComponent();
				resourcecomponent.setContractresource(resourceItem);
				resourcecomponent.setEvent(contractShipEvent);
				resourcecomponent.setPriceComponent(typicalValue.getPriceComponent());
				if (typicalValue.getStandardValue() != null
						&& NumberUtils.isFloatNumber(typicalValue.getStandardValue()))
					resourcecomponent.setValue(new BigDecimal(typicalValue.getStandardValue()));
				if (typicalValue.getMaxValue() != null && NumberUtils.isFloatNumber(typicalValue.getMaxValue()))
					resourcecomponent.setMaxValue(new BigDecimal(typicalValue.getMaxValue()));
				if (typicalValue.getMinValue() != null && NumberUtils.isFloatNumber(typicalValue.getMinValue()))
					resourcecomponent.setMinValue(new BigDecimal(typicalValue.getMinValue()));
				resourcecomponent.setComponentValueStage("Contract Value");
				resourceComponentService.save(resourcecomponent);
			}
			

			if (resourceItem.getCounterpartyResource() != null) {
				Item item = itemService.findById(ItemConstants.ITEM_VESSEL_NOMINATION);
				List<ContractShipmentEvent> eventList = contractShipmentEventService
						.findByContractresourceAndEventId(resourceItem.getCounterpartyResource(), item);
				if (eventList.size() > 0) {
					ContractShipmentEvent contractShipmentEvent = eventList.get(0);
					ContractShipmentEvent event = new ContractShipmentEvent();
					event.setContract(resourceItem.getContract());
					event.setContractresource(resourceItem);
					event.setEventId(contractShipmentEvent.getEventId());
					event.setEventName(contractShipmentEvent.getEventName());
					event.setEventTime(new Date());
					event.setUpdatedTime(new Timestamp(new Date().getTime()));
					event.setUpdatedBy(getCurrentUser());
					event.setVessel(contractShipmentEvent.getVessel());
					event.setDemurrageRate(contractShipmentEvent.getDemurrageRate());
					event.setInsuredAmount(contractShipmentEvent.getInsuredAmount());
					event.setInsuranceCover(contractShipmentEvent.getInsuranceCover());
					event.setUponObl(contractShipmentEvent.getUponObl());
					contractShipmentEventService.save(event);
				}
			}
		}
		return contract;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private Button buildSendEmailBtn(Contractresource resource) {
		Button btn = new Button(StringConstants.EMAIL);
		btn.addStyleName("erp-btn erp-primary");
		btn.addClickListener((e) -> {
			SendEmailWindow window = context.getBean(SendEmailWindow.class,
					emailDataSourceHelper.buildEmailDataSource(resource));
			
			String emailList = ItemEnum.getInstance().EMAIL_RECEIVER_DEFAULT_RECEIVER.getItem().getDescription();
			
			Commodity commodity = commodityService.findById(resource.getCommodityId());
			
			if(commodity.getDescription().contains("生铁")||commodity.getDescription().contains("HBI")) {
				emailList = emailList + "; "+ItemEnum.getInstance().EMAIL_RECEIVER_PIGIRON.getItem().getDescription();
			}
			
			window.setAddress(emailList);
			
			if(resource.getContract().getProfitCenter()!=null) {
				window.setCCAddress(resource.getContract().getProfitCenter().getTeamEmail());
			}else {
				window.setCCAddress("");
			}
			

			
			UI.getCurrent().addWindow(window);
		});
		return btn;
	}

	// 用于显示商品信息
	public void CommodityInfo() {
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM");
		
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				// 容器
				ERPPanel commodityPanel = new ERPPanel();
				commodityLayout.addComponent(commodityPanel);
				commodityPanel.addStyleName("erp-mr-10");

				if (contract.getRoleId() != null && contract.getRoleId().getId() != null
						&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityPanel.setHeader(sb.toString());
				} else {
					commodityPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());

					// Send Email
					commodityPanel.addHeaderBtns(buildSendEmailBtn(resourceItem));
				}
				commodityPanel.setWidth("");

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 11);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				commodityPanel.addBodyContent(commodityInfo);

				// ************ Line 1 ******************
				Label Commodity = new Label(StringConstants.COMMODITY);
				Commodity.addStyleName("erp-control-label");
				Label CommodityValue;
				Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
				if (commodity != null)
					CommodityValue = new Label(commodity.getGroup().getName());
				else
					CommodityValue = new Label();
				CommodityValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);

				Label Brand = new Label(StringConstants.Brand);
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(commodity.getName());
				BrandValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);

				// ************ Line 2 ******************
				Label commodityNameCn = new Label(StringConstants.Commodity_CN);
				commodityNameCn.addStyleName("erp-control-label");
				Label commodityNameCnValue = new Label(
						commodity == null ? "" : commodity.getCnName());
				commodityNameCnValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(commodityNameCn, 0, 1);
				commodityInfo.addComponent(commodityNameCnValue, 1, 1);
				
				if(resourceItem.getContract().getRoleId().getId() == 1){
					Label buyback = new Label(StringConstants.BuyBack);
					buyback.addStyleName("erp-control-label");
					commodityInfo.addComponent(buyback, 2, 1);
					Label buybackValue = new Label(
							resourceItem.getBuyback() == null ? "false" : resourceItem.getBuyback());
					buybackValue.addStyleName("erp-form-control");
					commodityInfo.addComponent(buybackValue,3,1);
				}
				
				// ************ Line 3 ******************
				Label Quantity = new Label(StringConstants.QUANTITY);
				Quantity.addStyleName("erp-control-label");
				Label QuantityValue = new Label(FormatUtil.formatBigDecimal(resourceItem.getQuantity()));
				QuantityValue.addStyleName("erp-form-control");
				Label Tolerance = new Label("+" + FormatUtil.formatBigDecimal(resourceItem.getTolerancePlus()) + "%/-"
						+ FormatUtil.formatBigDecimal(resourceItem.getToleranceMinus()) + "%");
				Tolerance.addStyleName("erp-form-control");
				commodityInfo.addComponent(Quantity, 0, 2);
				commodityInfo.addComponent(QuantityValue, 1, 2);
				commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);

				// ************ Line 3 ******************
				Label unitLabel = new Label(StringConstants.Unit);
				unitLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(unitLabel, 0, 3);
				Label unitValue = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unitValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(unitValue, 1, 3);

				Label currency = new Label(StringConstants.Currency);
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(
						resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(currency, 2, 3);
				commodityInfo.addComponent(cuurencyValue, 3, 3);

				// ************ Line 4 ******************
				Label priceshortform = new Label(StringConstants.Price_Short_Form);
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(priceshortform, 0, 4);
				commodityInfo.addComponent(priceshortformValue, 1, 4);
				
				Label qpMonth = new Label(StringConstants.QP_Month);
				qpMonth.addStyleName("erp-control-label");
				Label qpMonthValue = new Label(resourceItem.getQpMonth() == null ? "" : df.format(resourceItem.getQpMonth()));
				priceshortformValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(qpMonth, 2, 4);
				commodityInfo.addComponent(qpMonthValue, 3, 4);

				// ************ Line 5 ******************
				Label priceformula = new Label(StringConstants.Price_Detail);
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");
				priceformulaValue.setWidth("100%");
				commodityInfo.addComponent(priceformula, 0, 5);
				commodityInfo.addComponent(priceformulaValue, 1, 5, 3, 5);

				// ************ Line 6 ******************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port);
				loadPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(loadPortLabel, 0, 6);
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(loadPortValue, 1, 6);

				// Load Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
				dischargingPortLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(dischargingPortLabel, 2, 6);
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(dischargingPortValue, 3, 6);

				// ************ Line 7 ******************
				// Load Port
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
				laycanStartDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanStartDateLabel, 0, 7);

				SimpleDateFormat fomater = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(fomater.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanStartDateValue, 1, 7);

				// Load Port
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
				laycanEndDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(laycanEndDateLabel, 2, 7);
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(fomater.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(laycanEndDateValue, 3, 7);

				// ************ Line 8 ******************
				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
				latestShipmentDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestShipmentDateLabel, 0, 8);
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(fomater.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestShipmentDateValue, 1, 8);

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 8);
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(fomater.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 8);

				// ************ Line 9 ******************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms);
				incotermsLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(incotermsLabel, 0, 9);
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");
				commodityInfo.addComponent(incotermsValue, 1, 9, 3, 9);

				// ************ Line 10 ******************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes);
				memoLabel.addStyleName("erp-control-label");
				commodityInfo.addComponent(memoLabel, 0, 10);
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");
				commodityInfo.addComponent(memoValue, 1, 10, 3, 10);

				// 按钮组
				// Clone按钮
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft) {
					ConfirmButton btnClone = new ConfirmButton(StringConstants.Clone, StringConstants.CONFIRM_CLONE);
					commodityPanel.addHeaderBtns(btnClone);
					btnClone.addStyleName("erp-btn erp-primary");
					// Clone按钮的点击事件、
					btnClone.addClickListener(e -> {
						cloneResource(resourceItem);
						NotificationUtil.success("Cloning success!");
					});
				}
				// confirm状态的意向，编辑和删除按钮不可见
				if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionDraft
						|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionRejected) {

					// 编辑按钮
					Button commEdit = new Button(StringConstants.EDIT);
					commEdit.addStyleName("erp-btn erp-primary");
					commodityPanel.addHeaderBtns(commEdit);

					commEdit.addClickListener(e -> {
						addIntentionCommodityWindow = context.getBean(AddIntentionCommodityWindow.class);
						addIntentionCommodityWindow.initData(resourceItem);
						UI.getCurrent().addWindow(addIntentionCommodityWindow);
					});
					// 删除按钮
					ConfirmButton commDel = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
					commDel.addStyleName("erp-btn erp-primary");
					commodityPanel.addHeaderBtns(commDel);

					// 资源删除
					commDel.addClickListener(e -> {
						delete(resourceItem);
					});

				}

				i++;
			}

		}

	}

	// 用户上传 确认意向的邮件
	private void buildFileUpload(Contract contract) {
		fileLayout.removeAllComponents();

		// off_confirm_date 录入框
		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_IntentionConfirm) {
			// 意向确认日期布局
			VerticalLayout topLayout = new VerticalLayout();
			topLayout.setSpacing(true);

			GridLayout offConfirmDateGrid = new GridLayout(4, 1);
			offConfirmDateGrid.addStyleName("erp-form-view");
			offConfirmDateGrid.setSizeUndefined();
			offConfirmDateGrid.setSpacing(true);

			offConfirmDateGrid.removeAllComponents();
			offConfirmDateGrid.removeStyleName("erp-form-view");
			offConfirmDateGrid.setSpacing(true);
			offConfirmDateGrid.removeStyleName("erp-form-view");
			offConfirmDateGrid.addStyleName("erp-form");

			Label offerConfirmDateLabel = new Label(StringConstants.OFFER_CONFIRMATION_DATE);
			offerConfirmDateLabel.addStyleName("erp-control-label");
			offConfirmDateGrid.addComponent(offerConfirmDateLabel, 0, 0);
			offerConfirmDateField = new DateField();
			offerConfirmDateField.addStyleName("erp-form-control");
			offerConfirmDateField.setRequired(true);
			offerConfirmDateField.setRequiredError("Offer Confirm Date can not be null.");
			// 意向转换合同确认时间
			if (contract.getOfferConfirmationDate() != null) {
				offerConfirmDateField.setValue(contract.getOfferConfirmationDate());
			}
			offConfirmDateGrid.addComponent(offerConfirmDateField, 1, 0);

			Button confirmBtn = new Button(StringConstants.SAVE);
			confirmBtn.addStyleName("erp-btn erp-dark erp-mr-5");
			offConfirmDateGrid.addComponent(confirmBtn, 2, 0, 3, 0);

			confirmBtn.addClickListener(e -> {
				if (offerConfirmDateField.getValue() == null) {
					offerConfirmDateField.setValue(new Date());
					contractService.save(contract);
					NotificationUtil.success("Save successfully!");
				} else {
					contract.setOfferConfirmationDate(offerConfirmDateField.getValue());
					contractService.save(contract);
					NotificationUtil.success("Save successfully!");
				}

			});

			topLayout.addComponent(offConfirmDateGrid);
			fileLayout.addComponent(topLayout);
		}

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

				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, outputStream);

							return new ByteArrayInputStream(outputStream.toByteArray());
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}
					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					deleteFile(contractEventFile, table);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		rightlayout.addComponents(filename, upload, table);

		// 点击上传
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Offer");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contract.getId());
				// 讲附件保存到FTP中，同时生成记录
				try {
					ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
							new ByteArrayInputStream(receiver.getFos().toByteArray()));
					contractEventFileService.save(contractEventFile);
					NotificationUtil.success("上传成功！");
					
					// 更新Table数据
					refreshUploadFile(table);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					NotificationUtil.error(e.getMessage());
				}

				

			}

		});
		refreshUploadFile(table);
	}

	private void refreshUploadFile(Table table) {
		contractEventFileList.clear();
		contractEventFileList
				.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Offer", contract.getId()));

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(contractEventFileList.size());

	}

	// 删除文件
	private void deleteFile(ContractEventFile contractEventFile, Table table) {
		if (contractEventFile.getId() == null) {
			return;
		}
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			
			contractEventFileService.delete(contractEventFile);

			contractEventFileList.remove(contractEventFile);
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
			table.setPageLength(table.getItemIds().size());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		

	}

	public void delete(Contractresource resourceItem) {
		// 删除资源的价格组成
		resourceComponentService.deleteByContractresource(resourceItem);
		// 删除当前资源
		contractresourceService.delete(resourceItem);
		// 宋永：因为空指针，此处调整过，但不保证正确。
		// 揣测大概的逻辑是：如果当前资源依赖与其他资源，那么当删除当前资源后同步调整其他资源的（可供）量
		if (!resourceItem.getContract().getRoleId().getId().equals(ItemConstants.ITEM_ROLE_BUYER)) {

			if (resourceItem.getCounterpartyResource() != null) {
				BigDecimal useAmount = contractresourceService
						.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
				if (useAmount != null) {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity().subtract(useAmount));
				} else {
					resourceItem.getCounterpartyResource()
							.setBalQty(resourceItem.getCounterpartyResource().getQuantity());
				}
				contractresourceService.save(resourceItem.getCounterpartyResource());
			}
		}
		refreshCommodity();

	}

	// 克隆资源
	private void cloneResource(Contractresource resourceItem) {
		// 查询出当前资源
		Contractresource contractresource = (Contractresource) contractresourceService.findById(resourceItem.getId());
		contractresource.setId(null);
		// 生成资源编号
		String contractResourceCode = contractresourceService.findResourceRef(contract, commodityService.findById(resourceItem.getCommodityId()));
		contractresource.setResourceRef(contractResourceCode);

		// 克隆商品资源信息
		contractresourceService.save(contractresource);
		// 克隆后刷新页面
		refreshCommodity();
	}

	private boolean judge() {
		if (roleValueBox.getValue() == null || roleValueBox.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (counterpartyBox.getValue() == null) {
			NotificationUtil.error("Offer Counterparty can not be null");
			return false;
		}

		if (traderBox.getValue() == null) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}

		if (offerDateDateField.getValue() == null) {
			NotificationUtil.error("OfferDate can not be null");
			return false;
		}
		/*
		 * if (operationUserBox.getValue() == null) {
		 * NotificationUtil.show("Operation User can not be null"); return; }
		 */

		if (operationUserBox.getValue() == null) {
			NotificationUtil.error("Operation User can not be null");
			return false;
		}

		if (regardCounterpartyValue.getValue() == null) {
			NotificationUtil.error("Regard Conuterparty can not be null");
			return false;
		}

		return true;

	}

	private void updateCounterPartyResource(Contractresource resourceItem) {
		if (resourceItem.getCounterpartyResource() != null) {
			BigDecimal CTuseAmount = contractresourceService
					.findCounterPartyAmnout(resourceItem.getCounterpartyResource());
			if (CTuseAmount != null) {
				resourceItem.getCounterpartyResource()
						.setBalQty(resourceItem.getCounterpartyResource().getQuantity().subtract(CTuseAmount));
			} else {
				resourceItem.getCounterpartyResource().setBalQty(resourceItem.getCounterpartyResource().getQuantity());
			}
			contractresourceService.save(resourceItem.getCounterpartyResource());
		}
	}

}
