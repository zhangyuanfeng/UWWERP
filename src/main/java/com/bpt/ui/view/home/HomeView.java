package com.bpt.ui.view.home;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.IdentityService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.activiti.engine.task.TaskQuery;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.User;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = HomeView.HOME_VIEW)
public class HomeView extends CustomComponent implements View {

	public final static String HOME_VIEW = "homeView";
	
    @Autowired
    TaskService taskService;
    
    @Autowired
    IdentityService identityService;
    
    @Autowired
    FormService formService;

    private BeanItemContainer container;
    
    private Table table;
    
    private User user;
    
	@Override
	public void enter(ViewChangeEvent event) {
		setSizeFull();
		setCompositionRoot(new Label("MainPage"));
		
		container = new BeanItemContainer<Task>(Task.class);
		
		user = getCurrentUser();
		
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
		mainLayout.addComponent(new Label("MainPage"));
		
		mainLayout.addComponent(new Label("Pending Action List"));
		
		table = new Table();
		
		table.setContainerDataSource(container);
		
		table.setColumnHeader("taskId","Task Id");
		table.setColumnHeader("taskName","Task Name");
		table.setColumnHeader("taskCandidate","Task Candidate");
		table.setColumnHeader("taskTime","Task Time");
		table.setColumnHeader("action","Action");
		
		table.addGeneratedColumn("taskId", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	return new Label(elementData.getId());
		    	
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
		    	return new Label(elementData.getCreateTime().toGMTString());
		    	
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Task elementData = (Task) itemId;
		    	HorizontalLayout actionLayout = new HorizontalLayout();
		    	Button Approve = new Button("Approve"); 
		    	Approve.addClickListener(e->{
		    		//taskService.claim(elementData.getId(), user.getUserid());
		    		Map<String,String> variables = new HashMap<String,String>();
					variables.put("ApproveAction","Approve");
					variables.put("ApproveCmnt","User Approve");
					formService.submitTaskFormData(elementData.getId(), variables);
					refreshPendingList();
		    	});
		    	
		    	Button Reject = new Button("Reject"); 
		    	Reject.addClickListener(e->{
		    		taskService.claim(elementData.getId(), user.getUserid());
		    		Map<String,String> variables = new HashMap<String,String>();
					variables.put("ApproveAction","Reject");
					variables.put("ApproveCmnt","User Reject");
					formService.submitTaskFormData(elementData.getId(), variables);
					refreshPendingList();
		    	});
		    	
		    	actionLayout.addComponent(Approve);
		    	actionLayout.addComponent(Reject);
		    	return actionLayout;
		    	
		    }
		});
		
		
		mainLayout.addComponent(table);
		refreshPendingList();
		// 添加主菜单
		table.setVisibleColumns("taskId","taskName","taskCandidate","taskTime","action");
		table.setWidth("100%");
	}
	
	private void refreshPendingList(){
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
}
