package com.bpt.ui.view.home;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Loi;
import com.bpt.entity.User;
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
import com.bpt.service.LoiService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.activiti.TaskView;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class PendingApproveView extends CustomComponent implements BaseView, LCFinanceRefresh {

	public final static String HOME_VIEW = "homeView";

	@Autowired
	TaskService taskService;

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
	private CompanyService companyService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;

	private LoiService loiService;
	private BeanItemContainer<TaskRespond> container;

	// private Table table;
	private PagedFilterTable<IndexedContainer> table;

	private User user;

	private ApplicationContext context;

	public PendingApproveView(@Autowired ApplicationContext context) {
		this.context = context;
		setCaption("Pending Task");

		taskService = context.getBean(TaskService.class);
		identityService = context.getBean(IdentityService.class);
		formService = context.getBean(FormService.class);
		repositoryService = context.getBean(RepositoryService.class);
		contractService = context.getBean(ContractService.class);
		contractCostService = context.getBean(ContractCostService.class);
		lcService = context.getBean(LCService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		companyService = context.getBean(CompanyService.class); 
		loiService = context.getBean(LoiService.class); 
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

		mainLayout.addComponent(new Label(StringConstants.Pending_Action_List));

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

		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PendingApproveDecorator());

		// 将task转换成taskRespond
		// getTaskRespond(taskList);
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId",StringConstants.Task_Id);
		table.setColumnHeader("processName",StringConstants.Process_Name);
		table.setColumnHeader("taskName",StringConstants.Task_Name);
		table.setColumnHeader("taskRef",StringConstants.Task_Reference);
		table.setColumnHeader("taskTime",StringConstants.Task_Time);	
		table.setColumnHeader("eventUser",StringConstants.Submit_By);

		table.setColumnHeader("resourceRef",StringConstants.RESOURCE_REF);
		table.setColumnHeader("vessel",StringConstants.Vessel);
		table.setColumnHeader("commidity",StringConstants.COMMODITY);

		table.setColumnHeader("action",StringConstants.ACTION);

		table.addGeneratedColumn("action", new ColumnGenerator(){ 
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				TaskRespond taskRespond = (TaskRespond) itemId;
				Button Approve = new Button("Action");
				if(taskRespond.isAction()){
					Approve.setCaption("Action");
				}else{
					Approve.setCaption("View");
				}
				Approve.addStyleName("link erp-txt-blue");
				Approve.addClickListener(e -> {
					Task elementData = taskRespond.getTask();
					if (elementData.getTaskDefinitionKey().startsWith("Approve")&&taskRespond.isAction()) {
						UI.getCurrent().getNavigator().navigateTo(ApprovalView.APPROVAL_VIEW);
						ApprovalView view = (ApprovalView) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(elementData);
					}else{
						UI.getCurrent().getNavigator().navigateTo(TaskView.TASK_VIEW);
						TaskView view = (TaskView) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(elementData);
					}
				});
				return Approve;
			}
		});

		table.setVisibleColumns("taskId", "processName", "taskName", "taskRef", "resourceRef","vessel","commidity", "eventUser", "taskTime","action");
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
		getTaskRespond(listApproveTask,true);
		TaskQuery userSubmittask = taskService.createTaskQuery().processVariableValueEquals("eventUser", (String) user.getUserid());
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
				if(flag){
					listSubmitApproveTask.add(task);
				}
			}
		}
		getTaskRespond(listSubmitApproveTask,false);
		table.setPageLength(table.getItemIds().size());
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
			if (costType.equals("Contract")) {
				refNo = contractService.findContractIdById(NumberUtils.parseInt(costId));
				/*	// 查询所有的资源号
				Contract contract = contractService.findById(NumberUtils.parseInt(costId));
				List<Contractresource> resourceList = contractresourceService.findByContract(contract);
				StringBuffer resourceNo=new StringBuffer();
				for(Contractresource resource:resourceList){
					if(resource.getResourceRef()!=null && !resource.getResourceRef().equals("")){
						resourceNo.append(resource.getResourceRef()).append("/");
					}
				}
				resourceNo.deleteCharAt(resourceNo.length()-1);*/


			} else if (costType.equals("ComodityCost") || costType.equals("Cost")) {
				ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
				if (contractCost != null) {
					refNo = contractCost.getContract().getContractId();
					// 资源编号-Cost
					resourceRefNo = contractCost.getContractresource().getResourceRef();
					// 货       种 -Cost
					commidityName = contractCost.getContractresource().getCommodity().getShortName();
					// 船       名-Cost
					ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventName(contractCost.getContractresource(), "Vessel Nomination");
					if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
						vesselName = contractShipmentEvent.getVessel().getName();
					}
				}
			} else if (costType.equals("Company")) {
				refNo = companyService.findById(NumberUtils.parseInt(costId)).getCompanyName();
			} else if (costType.equals("LC")) {
				refNo = lcService.findResourceRefByLcId(NumberUtils.parseInt(costId));
				// 资源编号-LC
				List<LcResourceMapping> lcresourceMappings = lcResourceService.findByLetterofcredit(lcService.findById(NumberUtils.parseInt(costId)));
				if(lcresourceMappings.size()>0){
					for(LcResourceMapping lcresourceMapping : lcresourceMappings){
						resourceRefNo = resourceRefNo + "/" + lcresourceMapping.getResource().getResourceRef();
						// 货种-LC
						commidityName = commidityName + "/" + lcresourceMapping.getResource().getCommodity().getShortName();
						// 船名-LC
						ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractresourceAndEventName(lcresourceMapping.getResource(), "Vessel Nomination");
						if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
							vesselName = vesselName + "/" + contractShipmentEvent.getVessel().getName();
						}
					}
					if(resourceRefNo.length() > 0)
						resourceRefNo = resourceRefNo.substring(1, resourceRefNo.length());
					if(vesselName.length() > 0)
						vesselName = vesselName.substring(1, vesselName.length());
					if(commidityName.length() > 0)
						commidityName = commidityName.substring(1, commidityName.length());
				}
				
			} else if (costType.equals("Payment")) {
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				
				refNo = contractPaymentService.findPaymentRefById(NumberUtils.parseInt(costId));
				// 资源编号-Payment
				ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
				List<ContractPaymentDetail> contractPaymentDetailsList = contractPaymentDetailService.findByPayment(contractPayment);
				for(ContractPaymentDetail contractPaymentDetail:contractPaymentDetailsList){
					List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService.findByContractInvoice(contractPaymentDetail.getContractInvoice());
					for(ContractInvoiceDetail contractInvoiceDetail:contractInvoiceDetails){
						if(contractInvoiceDetail.getContractCost().getContractresource()!=null){
							Contractresource tmp = contractInvoiceDetail.getContractCost().getContractresource();
							
							if (!resourceNoSet.contains(tmp.getResourceRef())) {
								resourceNo.append(resourceNoSet.size() > 0 ? "/" : "")
								.append(tmp.getResourceRef());
								
								resourceNoSet.add(tmp.getResourceRef());
							}
							
							// 货种-LC
							commidityName = tmp.getCommodity().getShortName();
							// 船名-LC
							ContractShipmentEvent contractShipmentEvent = 
									contractShipmentEventService.findByContractresourceAndEventName(tmp, "Vessel Nomination");
							if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
								if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
									vessel.append(vesselSet.size() > 0 ? "/" : "")
									.append(contractShipmentEvent.getVessel().getName());
									
									vesselSet.add(contractShipmentEvent.getVessel().getName());
								}
							}
						}
					}
				}
				if(resourceNo.length()>0)
					resourceRefNo = resourceNo.toString();
				if(vessel.length()>0)
					vesselName = vessel.toString();
				
			} else if (costType.equals("Invoice")) {
				Set<String> resourceNoSet = new HashSet<String>();
				Set<String> vesselSet = new HashSet<String>();
				
				refNo = contractInvoiceService.findInvoiceRefById(NumberUtils.parseInt(costId));
				// 资源编号-Invoice
				ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
				List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
				for(ContractInvoiceDetail contractInvoiceDetail:contractInvoiceDetails){
					if(contractInvoiceDetail.getContractCost().getContractresource()!=null){
						Contractresource tmp = contractInvoiceDetail.getContractCost().getContractresource();
						
						if (!resourceNoSet.contains(tmp.getResourceRef())) {
							resourceNo.append(resourceNoSet.size() > 0 ? "/" : "")
							.append(tmp.getResourceRef());
							
							resourceNoSet.add(tmp.getResourceRef());
						}
						
						// 货种-LC
						commidityName = tmp.getCommodity().getShortName();
						// 船名-LC
						ContractShipmentEvent contractShipmentEvent = 
								contractShipmentEventService.findByContractresourceAndEventName(tmp, "Vessel Nomination");
						if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
							if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
								vessel.append(vesselSet.size() > 0 ? "/" : "")
								.append(contractShipmentEvent.getVessel().getName());
								
								vesselSet.add(contractShipmentEvent.getVessel().getName());
							}
						}
					}
				}
				if(resourceNo.length()>0)
					resourceRefNo = resourceNo.toString();
				if(vessel.length()>0)
					vesselName = vessel.toString();
			} else if (costType.equals("Event")) {
				refNo = contractShipmentEventService.findById(NumberUtils.parseInt(costId)).getContract()
						.getContractId();
			} else if (costType.equals("MarketIndex")) {
				refNo = costId;
			}else if (costType.equals("LOI")) {
				Loi loi = loiService.findById(NumberUtils.parseInt(costId));
				if(loi !=null){
					refNo = loi.getContract().getContractId();
				}
			}
			taskRespond.setTaskRef(refNo);
			// 资源编号
			taskRespond.setResourceRef(resourceRefNo);
			// 船名
			taskRespond.setVessel(vesselName);
			// 货种
			taskRespond.setCommidity(commidityName);
			/*-----------------------------------------------------------------------*/
			// taskTime
			taskRespond.setTaskTime(task.getCreateTime());
			// submitBy
			String user = (String) taskService.getVariable(task.getId(), "eventUser");
			taskRespond.setEventUser(user);
			taskRespond.setAction(action);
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
