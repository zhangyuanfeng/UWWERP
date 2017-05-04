package com.bpt.ui.view.home;


import java.util.List;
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

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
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
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;

@SuppressWarnings("serial")
@Component
@UIScope
public class MySubmitTaskView extends CustomComponent implements BaseView,LCFinanceRefresh {

	public final static String HOME_VIEW = "homeView";
	
    @Autowired
    TaskService taskService;
    
    @Autowired
    IdentityService identityService;
    
    @Autowired
    FormService formService;
    
    @Autowired
    RepositoryService repositoryService ;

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
    
    private BeanItemContainer<TaskRespond> container;
    
   // private Table table;
    private PagedFilterTable<IndexedContainer>  table;
    
    private User user;
       
	public MySubmitTaskView(@Autowired ApplicationContext context) {
		setCaption(StringConstants.My_Submit_Task);
		
		taskService = context.getBean(TaskService.class);
		identityService = context.getBean(IdentityService.class);
		formService = context.getBean(FormService.class);
		repositoryService = context.getBean(RepositoryService.class);
		contractService =  context.getBean(ContractService.class);
		contractCostService =  context.getBean(ContractCostService.class);
		lcService =  context.getBean(LCService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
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
		
		mainLayout.addComponent(new Label(StringConstants.My_Submit_Task));
		
		//表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout,1f);
		
		//筛选功能的表格布局
		PagedFilterTable<IndexedContainer> table = buildPagedFilterTable();
		table.setSizeFull();

		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table,1f);
		refreshPendingList();
		// 添加主菜单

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
		
		List<Task> taskList=taskService.createTaskQuery().list();	
		getTaskRespondList(taskList);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("taskId",StringConstants.Task_Id);
		table.setColumnHeader("processName",StringConstants.Process_Name);
		table.setColumnHeader("taskName",StringConstants.Task_Name);
		table.setColumnHeader("taskRef",StringConstants.Task_Reference);
		table.setColumnHeader("taskTime",StringConstants.Task_Time);	
		table.setColumnHeader("eventUser",StringConstants.Submit_By);
		table.setColumnHeader("action",StringConstants.ACTION);

		table.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
		    	TaskRespond taskRespond = (TaskRespond) itemId;	  		    	
		    	Button approve = new Button("View"); 
		    	approve.addStyleName("erp-txt-blue link");
		    	approve.addClickListener(e->{
		    		Task elementData=taskService.createTaskQuery().taskId(taskRespond.getTaskId()).orderByTaskId().desc().singleResult();
			    		UI.getCurrent().getNavigator().navigateTo(TaskView.TASK_VIEW);
			    		TaskView view = (TaskView) UI.getCurrent().getNavigator().getCurrentView();
			    		view.initData(elementData);
		    	});

				return approve;
			}
		});
		
		table.setVisibleColumns("taskId","processName","taskName","taskRef","taskTime","eventUser","action");
		table.setWidth("100%");

		return table;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		refreshPendingList();
	}
	
	public void refreshPendingList(){
		TaskQuery usertask = taskService.createTaskQuery().processVariableValueEquals("eventUser", (String) user.getUserid());
		List<Task> listApproveTask = new Vector<Task>();
		for(Task task:usertask.list()){
			listApproveTask.add(task);
		}
		container.removeAllItems();
		getTaskRespondList(listApproveTask);
		table.setPageLength(table.getItemIds().size());
	}

	public void getTaskRespondList(List<Task> taskList){
		List<TaskRespond> taskRespondList=new Vector<TaskRespond>();
		for(Task task:taskList){
			TaskRespond taskRespond=new TaskRespond();
			//taskId
			taskRespond.setTaskId(task.getId());
			//processName
	    	String processId = task.getProcessDefinitionId();
	    	ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(processId).singleResult();
			taskRespond.setProcessName(processDefinition.getName());
			//taskName
			taskRespond.setTaskName(task.getName());
			
			//taskRef
	    	String costId = (String) taskService.getVariable(task.getId(), "eventId"); 	
	    	String costType = (String) taskService.getVariable(task.getId(), "eventType");  	    	
	    	String refNo = "";
	    	
	    	if(costType.equals("Contract")){  		
	    		Contract contract = contractService.findById(NumberUtils.parseInt(costId));
		        if(contract !=null){
		        	refNo = contract.getContractId();
		        }
	    	}
	    	
	    	if(costType.equals("ComodityCost")||costType.equals("Cost")){
	    		
	    		ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
		        if(contractCost !=null){
		        	refNo = contractCost.getContract().getContractId();
		        }
	    	}
	    	
	    	if(costType.equals("LC")){
	    		
	    		/*Letterofcredit contractCost = lcService.findById(NumberUtils.parseInt(costId));
		        if(contractCost !=null){
		        	refNo = contractCost.getLcReference();
		        }*/
	    		refNo = lcService.findResourceRefByLcId(NumberUtils.parseInt(costId));
	    	}

	    	if(costType.equals("Payment")){
	    		ContractPayment payment = contractPaymentService
						.findById(NumberUtils.parseInt(costId));
		        if(payment !=null){
		        	refNo = payment.getPaymentRef();
		        }
	    	}
	    	
	    	if(costType.equals("Invoice")){
	    		ContractInvoice invoice = contractInvoiceService
						.findById(NumberUtils.parseInt(costId));
		        if(invoice !=null){
		        	refNo = invoice.getInvoiceRef();
		        }
	    	}
			taskRespond.setTaskRef(refNo);
			
			//taskTime
			taskRespond.setTaskTime(task.getCreateTime());
			//eventUser
			taskRespond.setEventUser((String) taskService.getVariable(task.getId(), "eventUser"));

			taskRespondList.add(taskRespond);			
		}
		container.addAll(taskRespondList);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public String getPathName() {
		return StringConstants.Home_Page;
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
		// TODO Auto-generated method stub
		refreshPendingList();
	}
}
