package com.bpt.ui.view.home;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.activiti.engine.task.TaskQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Loi;
import com.bpt.entity.LoiDetail;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.BLMappingService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.BLTransferService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LoiDetailService;
import com.bpt.service.LoiService;
import com.bpt.service.LongTermContractService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.activiti.TaskView;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class PendingApproveView extends CustomComponent implements BaseView, LCFinanceRefresh {

	public final static String HOME_VIEW = "homeView";

	@Autowired
	TaskService taskService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	IdentityService identityService;

	@Autowired
	FormService formService;

	@Autowired
	RepositoryService repositoryService;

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
	private ContractresourceService contractresourceService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private BLTransferService bLTransferService;
	@Autowired
	private BLTransferMappingService blTransferMappingService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private LoiDetailService loiDetailService;
	@Autowired
	private LongTermContractService longTermContractService;
	@Autowired
	private BLMappingService blMappingService;
	@Autowired
	private LoiService loiService;
	private BeanItemContainer<TaskRespond> container;

	// private Table table;
	private ErpPagedFilterTable<IndexedContainer> table;

	private User user;

	private ApplicationContext context;

	final Logger logger = LoggerFactory.getLogger(PendingApproveView.class);
	
	public PendingApproveView(@Autowired ApplicationContext context) {
		this.context = context;
		setCaption("Pending Task");
		//logger.debug("Start "+new Date());
//		taskService = context.getBean(TaskService.class);
//		identityService = context.getBean(IdentityService.class);
//		formService = context.getBean(FormService.class);
//		repositoryService = context.getBean(RepositoryService.class);
//		contractService = context.getBean(ContractService.class);
//		contractresourceService = context.getBean(ContractresourceService.class);
//		contractCostService = context.getBean(ContractCostService.class);
//		lcService = context.getBean(LCService.class);
//		contractInvoiceService = context.getBean(ContractInvoiceService.class);
//		contractPaymentService = context.getBean(ContractPaymentService.class);
//		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
//		context.getBean(CompanyService.class);
//		loiService = context.getBean(LoiService.class);
//		bLTransferService = context.getBean(BLTransferService.class);
//		blTransferMappingService = context.getBean(BLTransferMappingService.class);
//		bLResourceMappingService = context.getBean(BLResourceMappingService.class);
//		loiDetailService = context.getBean(LoiDetailService.class);
//		longTermContractService = context.getBean(LongTermContractService.class);
		init();
	}

	public void init() {
		setSizeFull();

		container = new BeanItemContainer<TaskRespond>(TaskRespond.class);

		user = getCurrentUser();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// mainLayout.addComponent(new Label("MainPage"));

		// HorizontalLayout actionLayout = new HorizontalLayout();
		// mainLayout.addComponent(actionLayout);
		// mainLayout.addComponent(new
		// Label(StringConstants.Pending_Action_List));
		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refreshPendingList();
		});
		mainLayout.addComponent(refreshBtn);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);
		// 筛选功能的表格布局
		VerticalLayout table = buildTable();
		table.setSizeFull();

		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
		// 添加主菜单

	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		ErpPagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		return mainLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, "b2ab1fb3-896a-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new PendingApproveDecorator());

		// 将task转换成taskRespond
		// getTaskRespond(taskList);
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId", StringConstants.Task_Id);
		table.setColumnHeader("processName", StringConstants.Process_Name);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("taskRef", StringConstants.Task_Reference);
		table.setColumnHeader("taskTime", StringConstants.Task_Time);
		table.setColumnHeader("eventUser", StringConstants.Submit_By);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vessel", StringConstants.Vessel);
//		table.setColumnHeader("commidity", StringConstants.COMMODITY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("action", StringConstants.ACTION);
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TaskRespond taskRespond = (TaskRespond) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button Approve = new Button("Action");
				btnLayout.addComponent(Approve);
				if (taskRespond.isAction()) {
					Approve.setCaption("Action");
				} else {
					Approve.setCaption("View");
				}
				Approve.addStyleName("link erp-txt-blue");
				Approve.addClickListener(e -> {
					Task elementData = taskRespond.getTask();
					if (elementData.getTaskDefinitionKey().startsWith("Approve") && taskRespond.isAction()) {
						UI.getCurrent().getNavigator().navigateTo(ApprovalView.APPROVAL_VIEW);
						ApprovalView view = (ApprovalView) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(elementData);
					} else {
						UI.getCurrent().getNavigator().navigateTo(TaskView.TASK_VIEW);
						TaskView view = (TaskView) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(elementData);
					}
				});
				return btnLayout;
			}
		});

		table.setVisibleColumns("taskId", "processName", "taskName", "taskRef","amount", "resourceRef", "vessel",
				"eventUser", "taskTime", "action");
		table.setWidth("100%");

		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refreshPendingList();
	}

	public void refreshPendingList() {
		TaskQuery usertask = taskService.createTaskQuery().taskCandidateUser((String) user.getUserid());
		List<Task> listApproveTask = new Vector<Task>();
		for (Task task : usertask.list()) {
			if (task.getTaskDefinitionKey().startsWith("Approve")) {
				listApproveTask.add(task);
			}
		}
		TaskQuery userAssiggntask = taskService.createTaskQuery().taskAssignee((String) user.getUserid());
		for (Task task : userAssiggntask.list()) {
			if (task.getTaskDefinitionKey().startsWith("Approve")) {
				listApproveTask.add(task);
			}
		}
		container.removeAllItems();
		getTaskRespond(listApproveTask, true);
		TaskQuery userSubmittask = taskService.createTaskQuery().processVariableValueEquals("eventUser",
				(String) user.getUserid());
		List<Task> listSubmitApproveTask = new Vector<Task>();
		for (Task task : userSubmittask.list()) {
			if (task.getTaskDefinitionKey().startsWith("Approve")) {
				boolean flag = true;
				for (Task approvetask : listApproveTask) {
					if (approvetask.getId().equals(task.getId())) {
						flag = false;
						break;
					}
				}
				if (flag) {
					listSubmitApproveTask.add(task);
				}
			}
		}
		getTaskRespond(listSubmitApproveTask, false);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void getTaskRespond(List<Task> taskList, boolean action) {
		List<TaskRespond> taskRespondList = new Vector<TaskRespond>();
		for (Task task : taskList) {
			// taskId
			TaskRespond taskRespond = new TaskRespond();
			taskRespond.setTask(task);
			taskRespond.setTaskId(task.getId());
			// taskProcessName
			String processId = task.getProcessDefinitionId();
			ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionId(processId).singleResult();
			taskRespond.setProcessName(processDefinition.getName());
			// taskName
			taskRespond.setTaskName(task.getName());
			//logger.debug("Start L3 "+task.getId()+" "+new Date());
			/*-------task Reference-----------------------------------------------*/
			String refNo = "";
			// 资源编号
			String resourceRefNo = "";
			// 船名
			String vesselName = "";
			// 货种
			String commidityName = "";
			String costId = (String) taskService.getVariable(task.getId(), "eventId");
			String costType = (String) taskService.getVariable(task.getId(), "eventType");
			StringBuffer resourceNo = new StringBuffer();
			StringBuffer vessel = new StringBuffer();
//			StringBuffer commidity = new StringBuffer();
			if (costType.equals("Contract")) {
				Contract contract = contractService.findById(NumberUtils.parseInt(costId));
				if (contract != null) {
					refNo = contract.getContractId();
					List<Contractresource> contractresources = contractresourceService.findByContract(contract);
					Set<String> resourceNoSet = new HashSet<String>();
					Set<String> resourceNameSet = new HashSet<String>();
					Set<String> vesselSet = new HashSet<String>();

					for (Contractresource contractresource : contractresources) {
						if (contractresource.getCounterpartyResource() != null) {
							if (!resourceNoSet.contains(contractresource.getCounterpartyResource().getResourceRef())) {
								resourceNo.append(resourceNoSet.size() > 0 ? "/" : "")
										.append(contractresource.getCounterpartyResource().getResourceRef());
								resourceNoSet.add(contractresource.getCounterpartyResource().getResourceRef());
							}

						} else {
							if (!resourceNoSet.contains(contractresource.getResourceRef())) {
								resourceNo.append(resourceNoSet.size() > 0 ? "/" : "")
										.append(contractresource.getResourceRef());
								resourceNoSet.add(contractresource.getResourceRef());
							}
						}
						// 货种-LC
//						Commodity commodity = commodityService.findById(contractresource.getCommodityId());
//						if (!resourceNameSet.contains(commodity.getShortName())) {
//							commidity.append(resourceNameSet.size() > 0 ? "/" : "")
//									.append(commodity.getShortName());
//							resourceNameSet.add(commodity.getShortName());
//						}
						// 船名-LC
						if(contractresource.getShipName()!=null){
							vessel.append(vesselSet.size() > 0 ? "/" : "")
							.append(contractresource.getShipName());
							vesselSet.add(contractresource.getShipName());
						}else{
							List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
									.findByContractresourceAndEventId(contractresource,
											ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
	
							if (contractShipmentEvents.size() > 0) {
								ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
								if (contractShipmentEvent.getVessel() != null) {
									if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
										vessel.append(vesselSet.size() > 0 ? "/" : "")
												.append(contractShipmentEvent.getVessel().getName());
										vesselSet.add(contractShipmentEvent.getVessel().getName());
									}
								}
							}
						}
					}
					if (resourceNo.length() > 0)
						resourceRefNo = resourceNo.toString();
					if (vessel.length() > 0)
						vesselName = vessel.toString();
//					if (commidity.length() > 0)
//						commidityName = commidity.toString();
				}
			} else if (costType.equals("ComodityCost") || costType.equals("Cost")) {
				ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
				if (contractCost != null) {
					refNo = contractCost.getContract().getContractId();
					// 资源编号-Cost
					if (contractCost.getContractresource().getContract().getRoleId()
							.getId() == ItemConstants.ITEM_ROLE_BUYER)
						resourceRefNo = contractCost.getContractresource().getResourceRef();
					else
						resourceRefNo = contractCost.getContractresource().getCounterpartyResource().getResourceRef();
					// 货 种 -Cost
//					Commodity commodity = commodityService.findById(contractCost.getContractresource().getCommodityId());
//					commidityName = commodity.getShortName();
					// 船 名-Cost
					// 船名-LC
					if(contractCost.getContractresource().getShipName()!=null){

						vesselName =  contractCost.getContractresource().getShipName();
					}else{
						List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
								.findByContractresourceAndEventId(contractCost.getContractresource(),
										ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
						if (contractShipmentEvents.size() > 0) {
							ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
							if (contractShipmentEvent.getVessel() != null) {
									vesselName = contractShipmentEvent.getVessel().getName();
							}
						}
					}
				}
			} else if (costType.equals("LC")) {
				refNo = lcService.findResourceRefByLcId(NumberUtils.parseInt(costId));
				Letterofcredit lc = lcService.findById(NumberUtils.parseInt(costId));
				// 资源编号-LC
				List<LcResourceMapping> lcresourceMappings = lcResourceService.findByLetterofcredit(lc);
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				Set<String> resourceNameSet = new HashSet<String>();
				for (LcResourceMapping LcResourceMapping : lcresourceMappings) {
					if (LcResourceMapping.getResource() != null) {
						Contractresource tmp;
						if (LcResourceMapping.getResource().getCounterpartyResource() != null)
							tmp = LcResourceMapping.getResource().getCounterpartyResource();
						else
							tmp = LcResourceMapping.getResource();
						if (!resourceNoSet.contains(tmp.getResourceRef())) {
							resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

							resourceNoSet.add(tmp.getResourceRef());
						}

						// 货种-LC
						// 货种-LC
//						Commodity commodity = commodityService.findById(tmp.getCommodityId());
//						if (!resourceNameSet.contains(commodity.getShortName())) {
//							commidity.append(resourceNameSet.size() > 0 ? "/" : "")
//									.append(commodity.getShortName());
//							resourceNameSet.add(commodity.getShortName());
//						}
						// 船名-LC
						// 船名-LC
						if(LcResourceMapping.getResource().getShipName()!=null){
							vessel.append(vesselSet.size() > 0 ? "/" : "")
							.append(LcResourceMapping.getResource().getShipName());
							vesselSet.add(LcResourceMapping.getResource().getShipName());
						}else{
							List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
									.findByContractresourceAndEventId(LcResourceMapping.getResource(),
											ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
	
							if (contractShipmentEvents.size() > 0) {
								ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
								if (contractShipmentEvent.getVessel() != null) {
									if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
										vessel.append(vesselSet.size() > 0 ? "/" : "")
												.append(contractShipmentEvent.getVessel().getName());
										vesselSet.add(contractShipmentEvent.getVessel().getName());
									}
								}
							}
						}
					}
				}
				if (resourceNo.length() > 0)
					resourceRefNo = resourceNo.toString();
				if (vessel.length() > 0)
					vesselName = vessel.toString();
//				if (commidity.length() > 0)
//					commidityName = commidity.toString();
			} else if (costType.equals("Payment") || costType.equals("PaymentCancel")) {
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				Set<String> resourceNameSet = new HashSet<String>();
				// 资源编号-Payment
				ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
				refNo = contractPayment.getPaymentRef();
				if(contractPayment!=null){
				List<ContractInvoiceDetail> contractInvoiceDetails = contractPaymentDetailService
						.findInvoiceDetailByPayment(contractPayment);
					for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
						if (contractInvoiceDetail.getContractCost().getContractresource() != null) {
							Contractresource tmp;
							if (contractInvoiceDetail.getContractCost().getContractresource()
									.getCounterpartyResource() != null)
								tmp = contractInvoiceDetail.getContractCost().getContractresource()
										.getCounterpartyResource();
							else
								tmp = contractInvoiceDetail.getContractCost().getContractresource();

							if (!resourceNoSet.contains(tmp.getResourceRef())) {
								resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

								resourceNoSet.add(tmp.getResourceRef());
							}

//							// 货种-LC
//							Commodity commodity = commodityService.findById(tmp.getCommodityId());
//							if (!resourceNameSet.contains(commodity.getShortName())) {
//								commidity.append(resourceNameSet.size() > 0 ? "/" : "")
//										.append(commodity.getShortName());
//								resourceNameSet.add(commodity.getShortName());
//							}
							// 船名-LC
							// 船名-LC
							if(tmp.getShipName()!=null){
								vessel.append(vesselSet.size() > 0 ? "/" : "")
								.append(tmp.getShipName());
								vesselSet.add(tmp.getShipName());
							}else{
								List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
										.findByContractresourceAndEventId(tmp,
												ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		
								if (contractShipmentEvents.size() > 0) {
									ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
									if (contractShipmentEvent.getVessel() != null) {
										if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
											vessel.append(vesselSet.size() > 0 ? "/" : "")
													.append(contractShipmentEvent.getVessel().getName());
											vesselSet.add(contractShipmentEvent.getVessel().getName());
										}
									}
								}
							}
						}
					}
				if (resourceNo.length() > 0)
					resourceRefNo = resourceNo.toString();
				if (vessel.length() > 0)
					vesselName = vessel.toString();
//				if (commidity.length() > 0)
//					commidityName = commidity.toString();
				String amount = "";
				amount = contractPayment.getPayRole().getName()+": "+contractPayment.getAmount();
				taskRespond.setAmount(amount);
				}
			} else if (costType.equals("Invoice")) {
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				// 资源编号-Invoice
				ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
				refNo =  contractInvoice.getInvoiceRef();
				if(contractInvoice!=null){
					List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
							.findByContractInvoice(contractInvoice);
					for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
						if (contractInvoiceDetail.getContractCost().getContractresource() != null) {
							Contractresource tmp;
							if (contractInvoiceDetail.getContractCost().getContractresource()
									.getCounterpartyResource() == null)
								tmp = contractInvoiceDetail.getContractCost().getContractresource();
							else
								tmp = contractInvoiceDetail.getContractCost().getContractresource()
										.getCounterpartyResource();
	
							if (!resourceNoSet.contains(tmp.getResourceRef())) {
								resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());
	
								resourceNoSet.add(tmp.getResourceRef());
							}
	
							// 货种-LC
//							Commodity commodity = commodityService.findById(tmp.getCommodityId());
//							commidityName = commodity.getShortName();
							// 船名-LC
							if(tmp.getShipName()!=null){
								vessel.append(vesselSet.size() > 0 ? "/" : "")
								.append(tmp.getShipName());
								vesselSet.add(tmp.getShipName());
							}else{
								List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
										.findByContractresourceAndEventId(tmp,
												ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
		
								if (contractShipmentEvents.size() > 0) {
									ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
									if (contractShipmentEvent.getVessel() != null) {
										if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
											vessel.append(vesselSet.size() > 0 ? "/" : "")
													.append(contractShipmentEvent.getVessel().getName());
											vesselSet.add(contractShipmentEvent.getVessel().getName());
										}
									}
								}
							}
						}
					}
					if (resourceNo.length() > 0)
						resourceRefNo = resourceNo.toString();
					if (vessel.length() > 0)
						vesselName = vessel.toString();
					String amount = "";
					amount = contractInvoice.getPaymentRole().getName()+": "+contractInvoice.getAmount();
					taskRespond.setAmount(amount);
				}
			} else if (costType.equals("Event")) {
				refNo = contractShipmentEventService.findById(NumberUtils.parseInt(costId)).getContract()
						.getContractId();
			} else if (costType.equals("MarketIndex")) {
				refNo = costId;
			} else if (costType.equals("LOI")) {
				Loi loi = loiService.findById(NumberUtils.parseInt(costId));
				if (loi != null) {
					refNo = loi.getContract().getContractId();
				}
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				List<LoiDetail> loiDetails = loiDetailService.findByLoi(loi);
				for (LoiDetail loiDetail : loiDetails) {
					if (loiDetail.getResource() != null) {
						Contractresource tmp;
						if (loiDetail.getResource().getCounterpartyResource() == null)
							tmp = loiDetail.getResource();
						else
							tmp = loiDetail.getResource().getCounterpartyResource();

						if (!resourceNoSet.contains(tmp.getResourceRef())) {
							resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

							resourceNoSet.add(tmp.getResourceRef());
						}

						// 货种-LC
//						Commodity commodity = commodityService.findById(tmp.getCommodityId());
//						commidityName = commodity.getShortName();
						// 船名-LC
						if(tmp.getShipName()!=null){
							vessel.append(vesselSet.size() > 0 ? "/" : "")
							.append(tmp.getShipName());
							vesselSet.add(tmp.getShipName());
						}else{
							List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
									.findByContractresourceAndEventId(tmp,
											ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
	
							if (contractShipmentEvents.size() > 0) {
								ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
								if (contractShipmentEvent.getVessel() != null) {
									if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
										vessel.append(vesselSet.size() > 0 ? "/" : "")
												.append(contractShipmentEvent.getVessel().getName());
										vesselSet.add(contractShipmentEvent.getVessel().getName());
									}
								}
							}
						}
					}
				}
				if (resourceNo.length() > 0)
					resourceRefNo = resourceNo.toString();
				if (vessel.length() > 0)
					vesselName = vessel.toString();

			} else if (costType.equals("BLTransfer")) {
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				Set<String> resourceNameSet = new HashSet<String>();
				BLTransfer blTransfer = bLTransferService.findById(NumberUtils.parseInt(costId));

				List<BLTransferMapping> blTransferMapList = blTransferMappingService
						.findByBLTransferMapping(blTransfer);
				for (BLTransferMapping blTransferMap : blTransferMapList) {
					if (blTransferMap.getLadingBillId() != null) {
						Contractresource tmp = bLResourceMappingService
								.findByLadingbill(blTransferMap.getLadingBillId()).getContractResource()
								.getCounterpartyResource();
						
						if(tmp==null){
							tmp = bLResourceMappingService
							.findByLadingbill(blTransferMap.getLadingBillId()).getContractResource();
						}

						List<Ladingbill> blList = blMappingService.findByParentBL(blTransferMap.getLadingBillId());
						if(blList.size()>0){
							Ladingbill sellbl = blList.get(0);
							BLResourceMapping bl = bLResourceMappingService.findByLadingbill(sellbl);
							if (bl != null && bl.getContractResource() != null) {
								if (bl.getContractResource().getContract().getCounterpartyId() != null) {
									refNo = bl.getContractResource().getContract().getCounterpartyId().getCompanyCode();
								} else {
									refNo = "";
								}
							}
						}
						
						if (!resourceNoSet.contains(tmp.getResourceRef())) {
							resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

							resourceNoSet.add(tmp.getResourceRef());
						}

//						// 货种-LC
//						Commodity commodity = commodityService.findById(tmp.getCommodityId());
//						if (!resourceNameSet.contains(commodity.getShortName())) {
//							commidity.append(resourceNameSet.size() > 0 ? "/" : "")
//									.append(commodity.getShortName());
//							resourceNameSet.add(commodity.getShortName());
//						}
						// 船名-LC
						// 船名-LC
						if(tmp.getShipName()!=null){
							vessel.append(vesselSet.size() > 0 ? "/" : "")
							.append(tmp.getShipName());
							vesselSet.add(tmp.getShipName());
						}else{
							List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
									.findByContractresourceAndEventId(tmp,
											ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());
	
							if (contractShipmentEvents.size() > 0) {
								ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
								if (contractShipmentEvent.getVessel() != null) {
									if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
										vessel.append(vesselSet.size() > 0 ? "/" : "")
												.append(contractShipmentEvent.getVessel().getName());
										vesselSet.add(contractShipmentEvent.getVessel().getName());
									}
								}
							}
						}
					}
				}
				if (resourceNo.length() > 0)
					resourceRefNo = resourceNo.toString();
				if (vessel.length() > 0)
					vesselName = vessel.toString();
//				if (commidity.length() > 0)
//					commidityName = commidity.toString();
			} else if (costType.equals("LongTermContract")) {
				LongTermContract tmp = longTermContractService.findById(NumberUtils.parseInt(costId));
				if (tmp != null) {
					refNo = tmp.getLtContractRef();
				}
			}

			taskRespond.setTaskRef(refNo);
			// 资源编号
			taskRespond.setResourceRef(resourceRefNo);
			// 船名
			taskRespond.setVessel(vesselName);
			// 货种
//			taskRespond.setCommidity(commidityName);
			/*-----------------------------------------------------------------------*/
			// taskTime
			taskRespond.setTaskTime(task.getCreateTime());
			// submitBy
			//logger.debug("Start L4 "+new Date());
			String user = (String) taskService.getVariable(task.getId(), "eventUser");
			taskRespond.setEventUser(user);
			taskRespond.setAction(action);
			//logger.debug("Start L5 "+new Date());
			taskRespondList.add(taskRespond);
		}
		container.addAll(taskRespondList);
	}

	@Override
	public String getPathName() {
		return "Home Page";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.HOME;
	}

	@Override
	public String getViewName() {
		return HOME_VIEW;
	}

	@Override
	public String getParentViewName() {
		return null;
	}

	@Override
	public void refresh() {
		refreshPendingList();
	}
}
