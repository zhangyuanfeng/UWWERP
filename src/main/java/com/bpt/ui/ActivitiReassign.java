package com.bpt.ui;

import java.util.ArrayList;
import java.util.List;

import org.activiti.engine.IdentityService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.identity.User;
import org.activiti.engine.identity.UserQuery;
import org.activiti.engine.task.IdentityLink;
import org.springframework.beans.factory.annotation.Autowired;

import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
@SuppressWarnings("serial")
@SpringUI(path = "Reassign")
public class ActivitiReassign extends UI {

	@Autowired
	private RuntimeService rs;
	@Autowired
	private TaskService ts;
	@Autowired
	private IdentityService is;
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub

		VerticalLayout vl = new VerticalLayout();
		
		vl.setMargin(true);
		vl.setSpacing(true);
		
		TextField taskId = new TextField("Task Id");
		TextField user = new TextField("User Name");
		
		//Button b = new Button("Submit", e->{ts.setAssignee(taskId.getValue(), user.getValue());});
		Button b = new Button("Submit", e->{ts.setAssignee(taskId.getValue(), user.getValue());});
		
		Button s = new Button("Get Users",e->getUser(taskId.getValue()));
		
		vl.addComponent(taskId);
		vl.addComponent(user);
		vl.addComponent(b);
		vl.addComponent(s);
		gl.setMargin(true);
		gl.setSpacing(true);
		
		vl.addComponent(gl);
		
		setContent(vl);
	}

	private VerticalLayout gl = new VerticalLayout();
	
	private void getUser(String taskId){
		UserQuery query = is.createUserQuery();
		List<String> users = new ArrayList();
		gl.removeAllComponents();
		
		String assignee = ts.createTaskQuery().taskId(taskId).list().get(0).getAssignee();
		if(assignee != null) {
			gl.addComponent(new Label(assignee));
		}else{
			try{
				for(IdentityLink il : ts.getIdentityLinksForTask(taskId)){
					if(il.getUserId()!=null){
						users.add(il.getUserId());
					}
					if(il.getGroupId()!=null){
						for(User u:query.memberOfGroup(il.getGroupId()).list()){
							users.add(u.getId());
						}
					}
				}
				users.stream().distinct().forEach(x->gl.addComponent(new Label(x)));
			}catch(NullPointerException npe){
				gl.addComponent(new Label("No Candidate Found"));
			}
		}
	}
}
