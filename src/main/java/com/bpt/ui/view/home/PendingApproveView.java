package com.bpt.ui.view.home;


import java.util.Date;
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

import com.bpt.activiti.view.ComodityCostConfirmView;
import com.bpt.activiti.view.ContractApproveView;
import com.bpt.activiti.view.LCApproveView;
import com.bpt.activiti.view.PaymentApproveView;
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
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.activiti.NoticeView;
import com.bpt.ui.view.finance.LC.EditLCWindow;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.finance.LC.LCFinanceView;
import com.bpt.ui.view.physical.intention.detail.IntentionDetailView;
import com.bpt.util.NumberUtils;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class PendingApproveView extends CustomComponent implements BaseView,LCFinanceRefresh {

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
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
    
    private BeanItemContainer container;
    
    private Table table;
    
    private User user;
    
    private ApplicationContext context;
    
	public PendingApproveView(@Autowired ApplicationContext context) {
		this.context = context;
		setCaption("Pending Task");
		
		taskService = context.getBean(TaskService.class);
		identityService = context.getBean(IdentityService.class);
		formService = context.getBean(FormService.class);
		repositoryService = context.getBean(RepositoryService.class);
		contractService =  context.getBean(ContractService.class);
		contractCostService =  context.getBean(ContractCostService.class);
		lcService =  context.getBean(LCService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		init();
	}
    
	public void init() {
		setSizeFull();
		
		container = new BeanItemContainer<Task>(Task.class);
		
		user = getCurrentUser();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		//mainLayout.addComponent(new Label("MainPage"));
		
		mainLayout.addComponent(new Label("Pending Action List"));
		
		//表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout,1f);
		
		table = new Table();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setContainerDataSource(container);
		
		table.setColumnHeader("taskId","Task Id");
		table.setColumnHeader("processName","Process Name");
		table.setColumnHeader("taskName","Task Name");
		table.setColumnHeader("taskRef","Task Reference");
		table.setColumnHeader("taskTime","Task Time");
		table.setColumnHeader("eventUser","Submit By");
		table.setColumnHeader("action","Action");
		
		table.addGeneratedColumn("taskId", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	return new Label(elementData.getId());
		    	
		    }
		});
		
		table.addGeneratedColumn("processName", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	String processId = elementData.getProcessDefinitionId();
		    	ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(processId).singleResult();		    	
		    	return new Label(processDefinition.getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("taskName", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	return new Label(elementData.getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("taskRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	String refNo = "";

		    	String costId = (String) taskService.getVariable(elementData.getId(), "eventId"); 	
		    	String costType = (String) taskService.getVariable(elementData.getId(), "eventType");  	    	

		    	if(costType.equals("Contract")){  	
		    		
			        refNo = contractService.findContractIdById(NumberUtils.parseInt(costId));
			        
		    	}else if(costType.equals("ComodityCost")||costType.equals("Cost")){
		    		
		    		ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
			        if(contractCost !=null){
			        	refNo = contractCost.getContract().getContractId();
			        }
		    		
		    	}else if(costType.equals("LC")){
		    		refNo = lcService.findLcReferenceById(NumberUtils.parseInt(costId));
	
		    	}else if(costType.equals("Payment")){
		    		refNo = contractPaymentService
							.findPaymentRefById(NumberUtils.parseInt(costId));
		    	}else if(costType.equals("Invoice")){
		    		refNo= contractInvoiceService
							.findInvoiceRefById(NumberUtils.parseInt(costId));
		    	}else if(costType.equals("Event")){
		    		refNo= contractShipmentEventService.findById(NumberUtils.parseInt(costId)).getContract().getContractId();
		    	}
		    	
		    	return new Label(refNo);
		    	
		    }
		});
		
		table.addGeneratedColumn("taskTime", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	return new Label(elementData.getCreateTime().toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("eventUser", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	String user = (String) taskService.getVariable(elementData.getId(), "eventUser");
		    	return new Label(user);
		    	
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;	    	
		    	Button Approve = new Button("Action"); 
		    	Approve.addStyleName("link erp-txt-blue");
		    	Approve.addClickListener(e->{
					if(elementData.getTaskDefinitionKey().startsWith("Approve")){
			    		UI.getCurrent().getNavigator().navigateTo(ApprovalView.APPROVAL_VIEW);
			    		ApprovalView view = (ApprovalView) UI.getCurrent().getNavigator().getCurrentView();
			    		view.initData(elementData);
					}
					if(elementData.getTaskDefinitionKey().startsWith("Update")){
						EditLCWindow editLCWindow = new EditLCWindow(context,PendingApproveView.this);
						String costId = (String) taskService.getVariable(elementData.getId(), "eventId"); 	
						editLCWindow.initEditLCData(lcService.findById(NumberUtils.parseInt(costId)));
						editLCWindow.setWidth("1200");
						UI.getCurrent().addWindow(editLCWindow);
					}
					if(elementData.getTaskDefinitionKey().startsWith("Notice")){
			    		UI.getCurrent().getNavigator().navigateTo(NoticeView.NOTICE_VIEW);
			    		NoticeView view = (NoticeView) UI.getCurrent().getNavigator().getCurrentView();
			    		view.initData(elementData);
					}
		    	});
		    	return Approve;
		    	
		    }
		});
		
		table.setVisibleColumns("taskId","processName","taskName","taskRef","taskTime","eventUser","action");
		table.setWidth("100%");
		
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table,1f);
		refreshPendingList();
		// 添加主菜单

	}
	
	
	@Override
	public void enter(ViewChangeEvent event) {
		refreshPendingList();
	}
	
	public void refreshPendingList(){
		TaskQuery usertask = taskService.createTaskQuery().taskCandidateUser((String) user.getUserid());
		List<Task> listApproveTask = new Vector();
		for(Task task:usertask.list()){
			if(task.getTaskDefinitionKey().startsWith("Approve")){
				listApproveTask.add(task);
			}
			if(task.getTaskDefinitionKey().startsWith("Update")){
				listApproveTask.add(task);
			}
			if(task.getTaskDefinitionKey().startsWith("Notice")){
				listApproveTask.add(task);
			}
		}
		TaskQuery userAssiggntask = taskService.createTaskQuery().taskAssignee((String) user.getUserid());
		for(Task task:userAssiggntask.list()){
			if(task.getTaskDefinitionKey().startsWith("Approve")){
				listApproveTask.add(task);
			}
			if(task.getTaskDefinitionKey().startsWith("Update")){
				listApproveTask.add(task);
			}
			if(task.getTaskDefinitionKey().startsWith("Notice")){
				listApproveTask.add(task);
			}
		}
		container.removeAllItems();
		container.addAll(listApproveTask);
		table.setPageLength(table.getItemIds().size());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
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
		// TODO Auto-generated method stub
		refreshPendingList();
	}
}
