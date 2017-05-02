package com.bpt.ui.view.activiti;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.activiti.view.ComodityCostConfirmView;
import com.bpt.activiti.view.ContractApproveView;
import com.bpt.activiti.view.CostConfirmView;
import com.bpt.activiti.view.InvoiceApproveView;
import com.bpt.activiti.view.LCApproveView;
import com.bpt.activiti.view.NoticeOfArrivalView;
import com.bpt.activiti.view.PaymentApproveView;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.image.ProcessInstanceImage;
import com.bpt.ui.view.activiti.operation.ApproveOperation;
import com.bpt.ui.view.home.HomeView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailView;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = NoticeView.NOTICE_VIEW)
public class NoticeView extends CustomComponent implements BaseView, View {
	public final static String NOTICE_VIEW = "noticeView";
	@Autowired
	private HistoryService historyService;
	@Autowired
	private ManagementService managementService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private FormService formService;
	@Autowired
	public ContractService contractService;
	@Autowired
	public ContractCostService contractCostService;
	@Autowired
	public LCService lcService;
	@Autowired
	public ContractInvoiceService contractInvoiceService;
	@Autowired
	public ContractPaymentService contractPaymentService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ApplicationContext context;
	private Label titleLabel;
	private Button noticeBtn;

	private VerticalLayout documentInfoLayout;
	private VerticalLayout approvalInfoLayout;
	private VerticalLayout operationInfoLayout;
	private TabSheet tabSheet;
	// 当前的任务
	private Task task;
	private String costId;
	private String costType;

	public NoticeView(@Autowired ApplicationContext context) {
		this.context = context;
		historyService = context.getBean(HistoryService.class);
		managementService = context.getBean(ManagementService.class);
		taskService = context.getBean(TaskService.class);
		formService = context.getBean(FormService.class);
		contractService = context.getBean(ContractService.class);
		contractCostService = context.getBean(ContractCostService.class);
		lcService = context.getBean(LCService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		initUI();
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		VerticalLayout contentLayout = buildContentLayout();
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1.0f);

		operationInfoLayout = new VerticalLayout();
		operationInfoLayout.addStyleName("erp-componentAutoWidth txt-center");
		noticeBtn = new Button(StringConstants.Noticed);
		noticeBtn.addStyleName("erp-btn erp-primary erp-mr-5");
		operationInfoLayout.addComponent(noticeBtn);
		mainLayout.addComponent(operationInfoLayout);
	}

	// 内容布局
	private VerticalLayout buildContentLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// 文档信息
		documentInfoLayout = new VerticalLayout();
		documentInfoLayout
				.addStyleName("123 erp-box-block erp-scrollable-y erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		documentInfoLayout.setCaption(StringConstants.Document_Info);
		documentInfoLayout.setSizeFull();
		tabSheet.addTab(documentInfoLayout);

		// 审批信息
		approvalInfoLayout = new VerticalLayout();
		approvalInfoLayout.addStyleName("456 erp-box-block erp-scrollable-y  erp-noshadow erp-noborder");
		approvalInfoLayout.setCaption(StringConstants.Approval_Info);
		approvalInfoLayout.setSizeFull();
		tabSheet.addTab(approvalInfoLayout);
		return mainLayout;
	}

	private VerticalLayout buildTitleLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false));
		// 标题
		titleLabel = new Label(StringConstants.Document_Approval);
		titleLabel.setWidthUndefined();
		mainLayout.addComponent(titleLabel);
		mainLayout.setComponentAlignment(titleLabel, Alignment.MIDDLE_CENTER);

		Label line = new Label("<HR style=\"height:1px;border:none;border-top:1px solid #BFBFBF;\">", ContentMode.HTML);
		mainLayout.addComponent(line);
		return mainLayout;
	}

	/**
	 * 初始化数据
	 * 
	 * @param task
	 */
	public void initData(Task task) {
		this.task = task;
		String processInstanceId = task.getProcessInstanceId();
		// 表单信息
		VerticalLayout documentInfo = buildDocumentInfo(processInstanceId);
		documentInfoLayout.removeAllComponents();
		documentInfoLayout.addComponent(documentInfo);
		// 审批信息
		HorizontalLayout approvalInfo = buildApprovalInfo(processInstanceId);
		approvalInfoLayout.removeAllComponents();
		approvalInfoLayout.addComponent(approvalInfo);

		tabSheet.setSelectedTab(documentInfoLayout);
		// 操作
		noticeBtn.addClickListener(e -> {
			taskService.claim(task.getId(), getCurrentUser().getUserid());
			taskService.complete(task.getId());

			// 根据costType进行处理
			if (costType.equals("Event")) {
				//查询绑定事件
				ContractShipmentEvent payment = contractShipmentEventService.findById(NumberUtils.parseInt(costId));
				
				ContractPayment contractPayment = new ContractPayment();
				contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
				contractPayment.setContractId(payment.getContract());
				contractPayment.setCounterparty(payment.getContract().getCounterpartyId());
				contractPayment.setRequester(payment.getContract().getOperationUserId());
				//payment的状态
				Item item = itemService.findById(ItemConstants.ITEM_PAYMENT_DRAFT);
				contractPayment.setPaymentStatus(item);
				//截取LCNO
				String lcNo = payment.getEventName().substring(22);
				Letterofcredit lc = lcService.findByLcReference(lcNo);
				contractPayment.setLc(lc);
				//进口合同paymentrole 进口默认为AP   出口默认是AR
				if(payment.getContract().getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER){
					Item it = itemService.findById(ItemConstants.ITEM_COST_AP);
					contractPayment.setPayRole(it);
				}else{
					Item it = itemService.findById(ItemConstants.ITEM_COST_AR);
					contractPayment.setPayRole(it);
				}
				contractPaymentService.save(contractPayment);
				
				UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
				ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
				view.initData(payment.getContract());
				view.setSelectedTab(view.getContractPaymentView());
				
			} else {
				UI.getCurrent().getNavigator().navigateTo(HomeView.HOME_VIEW);
				HomeView view = (HomeView) UI.getCurrent().getNavigator().getCurrentView();
				view.getPendingApproveSheet().refreshPendingList();
			}
		});
	}

	private CustomComponent buildOperationLayout() {
		// VerticalLayout mainLayout = new VerticalLayout();

		// Label line = new Label("<HR
		// style=\"height:1px;border:none;border-top:1px solid #BFBFBF;\">",
		// ContentMode.HTML);
		// mainLayout.addComponent(line);
		CustomComponent component = null;
		/*
		 * String formKey =
		 * formService.getTaskFormData(task.getId()).getFormKey(); switch
		 * (formKey) { case "approve": component = (CustomComponent)
		 * context.getBean(ApproveOperation.class, task); break; case
		 * "rejected": component = (CustomComponent)
		 * context.getBean(RejectedOperation.class, task); break; default:
		 * break; }
		 */
		component = (CustomComponent) context.getBean(ApproveOperation.class, task);
		// mainLayout.addComponent(component);

		return component;
	}

	private VerticalLayout buildDocumentInfo(String processInstanceId) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.removeAllComponents();
		costId = (String) taskService.getVariable(task.getId(), "eventId");

		costType = (String) taskService.getVariable(task.getId(), "eventType");
		if (costType.equals("Contract")) {

			Contract contract = contractService.findById(NumberUtils.parseInt(costId));
			if (contract != null) {
				if (contract.getStatusId().getStatusName().startsWith("Offer")) {
					IntentionDetailView mainView = context.getBean(IntentionDetailView.class);
					mainView.initDate(contract);
					mainLayout.addComponent(mainView);
				} else {
					ContractApproveView mainView = context.getBean(ContractApproveView.class);
					mainView.initBrowseData(contract);
					mainLayout.addComponent(mainView);
				}
			}
		}

		if (costType.equals("ComodityCost")) {

			ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
			if (contractCost != null) {
				ComodityCostConfirmView mainView = context.getBean(ComodityCostConfirmView.class);
				mainView.initData(contractCost);
				mainLayout.addComponent(mainView);
			}
		}

		if (costType.equals("Invoice")) {

			ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
			if (contractInvoice != null) {
				InvoiceApproveView mainView = context.getBean(InvoiceApproveView.class);
				mainView.initEditData(contractInvoice);
				mainLayout.addComponent(mainView);
			}
		}

		if (costType.equals("Cost")) {

			ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
			if (contractCost != null) {
				CostConfirmView mainView = context.getBean(CostConfirmView.class);
				mainView.initData(contractCost);
				mainLayout.addComponent(mainView);
			}
		}

		if (costType.equals("LC")) {

			Letterofcredit contractCost = lcService.findById(NumberUtils.parseInt(costId));
			if (contractCost != null) {
				LCApproveView mainView = context.getBean(LCApproveView.class);
				mainView.initBrowseData(contractCost);
				mainLayout.addComponent(mainView);
			}
		}

		if (costType.equals("Payment")) {
			ContractPayment payment = contractPaymentService.findById(NumberUtils.parseInt(costId));
			if (payment != null) {
				PaymentApproveView mainView = context.getBean(PaymentApproveView.class);
				mainView.initData(payment);
				mainLayout.addComponent(mainView);
			}
		}

		if (costType.equals("Event")) {
			ContractShipmentEvent payment = contractShipmentEventService.findById(NumberUtils.parseInt(costId));
			if (payment != null) {
				NoticeOfArrivalView mainView = context.getBean(NoticeOfArrivalView.class);
				mainView.initBrowseData(payment);
				mainLayout.addComponent(mainView);
			}
		}

		return mainLayout;
	}

	// 审批历史
	private HorizontalLayout buildApprovalInfo(String processInstanceId) {
		HorizontalLayout mainLayout = new HorizontalLayout();
		// mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.removeAllComponents();
		// 执行流程图
		VerticalLayout imageContainer = new VerticalLayout();
		imageContainer.setWidth("600");
		// imageContainer.setHeight("500");
		// imageContainer.addStyleName("erp-scrollable-y");
		mainLayout.addComponent(imageContainer);
		Image image = buildProcessInstanceImage(processInstanceId);
		image.setWidth("100%");
		imageContainer.addComponent(image);

		// 审批信息
		VerticalLayout tableContainer = new VerticalLayout();
		tableContainer.setSizeFull();
		mainLayout.addComponent(tableContainer);
		mainLayout.setExpandRatio(tableContainer, 1.0f);
		Table table = buildApprovalTable(processInstanceId);
		tableContainer.addComponent(table);
		tableContainer.setExpandRatio(table, 1.0f);
		return mainLayout;
	}

	private Table buildApprovalTable(String processInstanceId) {

		BeanItemContainer<ApprovalInfo> container = new BeanItemContainer<>(ApprovalInfo.class);

		Table table = new Table();
		table.removeAllItems();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		table.setContainerDataSource(container);
		table.setColumnHeader("taskId", StringConstants.Task_ID);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("result", StringConstants.Result);
		table.setColumnHeader("memo", StringConstants.Comment);
		table.setColumnHeader("userName", StringConstants.User_Name);
		table.setColumnHeader("operationDate", StringConstants.DATE);

		table.setVisibleColumns("taskId", "taskName", "result", "memo", "userName", "operationDate");
		table.setPageLength(5);

		List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
				.processInstanceId(processInstanceId).orderByExecutionId().asc().finished().list();
		for (HistoricTaskInstance task : tasks) {

			ApprovalInfo approvalInfo = new ApprovalInfo();
			approvalInfo.setTaskId(task.getId());
			approvalInfo.setTaskName(task.getName());
			approvalInfo.setOperationDate(task.getEndTime());
			approvalInfo.setUserName(task.getAssignee());

			List<HistoricVariableInstance> variables = historyService.createHistoricVariableInstanceQuery()
					.taskId(task.getId()).list();
			for (HistoricVariableInstance historicVariableInstance : variables) {
				String value = historicVariableInstance.getValue().toString();

				switch (historicVariableInstance.getVariableName()) {
				case "result":
					approvalInfo.setResult(value);
					break;
				case "memo":
					approvalInfo.setMemo(value);
				default:
					break;
				}
			}
			container.addBean(approvalInfo);
		}

		return table;
	}

	// 生成流程图
	private Image buildProcessInstanceImage(String processInstanceId) {
		Command<InputStream> cmd = context.getBean(ProcessInstanceImage.class, processInstanceId);

		Image image = new Image("", new StreamResource(new StreamSource() {
			@Override
			public InputStream getStream() {
				return managementService.executeCommand(cmd);
			}
		}, ""));
		return image;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public FontAwesome getPathIcon() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getViewName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getParentViewName() {
		// TODO Auto-generated method stub
		return null;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
