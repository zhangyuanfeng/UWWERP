package com.bpt.ui;

import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.fin.integration.ArApGenerator;
import com.bpt.fin.integration.PayRecGenerator;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.ui.DateField;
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
	
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub

		VerticalLayout vl = new VerticalLayout();
		
		
		TextField taskId = new TextField("Task Id");
		TextField user = new TextField("User Name");
		
		Button b = new Button("Submit", e->{ts.setAssignee(taskId.getValue(), user.getValue());});
		
		
		vl.addComponent(taskId);
		vl.addComponent(user);
		vl.addComponent(b);
		
		setContent(vl);
	}

}
