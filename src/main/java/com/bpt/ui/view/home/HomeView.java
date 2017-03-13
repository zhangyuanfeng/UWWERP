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
import com.bpt.entity.User;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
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
@UIScope
@SpringView(name = HomeView.HOME_VIEW)
public class HomeView extends CustomComponent implements BaseView {

	public final static String HOME_VIEW = "homeView";
	
    @Autowired
    TaskService taskService;
    
    @Autowired
    IdentityService identityService;
    
    @Autowired
    FormService formService;
    
    @Autowired
    RepositoryService repositoryService ;

    private BeanItemContainer container;
    
    private Table table;
    
    private User user;
    
	public HomeView(@Autowired ApplicationContext context) {
		taskService = context.getBean(TaskService.class);
		identityService = context.getBean(IdentityService.class);
		formService = context.getBean(FormService.class);
		repositoryService = context.getBean(RepositoryService.class);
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
		table.setColumnHeader("taskCandidate","Task Candidate");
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
		
		table.addGeneratedColumn("taskCandidate", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	return new Label((String) taskService.getVariable(elementData.getId(), "cost_center"));
		    	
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
		    	return new Label((String) taskService.getVariable(elementData.getId(), "eventUser"));
		    	
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;	    	
		    	Button Approve = new Button("Action"); 
		    	Approve.addClickListener(e->{
		    		UI.getCurrent().getNavigator().navigateTo(ApprovalView.APPROVAL_VIEW);
		    		ApprovalView view = (ApprovalView) UI.getCurrent().getNavigator().getCurrentView();
		    		view.initData(elementData);
		    	});
		    	
		    	return Approve;
		    	
		    }
		});
		
		table.setVisibleColumns("taskId","processName","taskName","taskCandidate","taskTime","eventUser","action");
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
		}
		TaskQuery userAssiggntask = taskService.createTaskQuery().taskAssignee((String) user.getUserid());
		for(Task task:userAssiggntask.list()){
			if(task.getTaskDefinitionKey().startsWith("Approve")){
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
}
