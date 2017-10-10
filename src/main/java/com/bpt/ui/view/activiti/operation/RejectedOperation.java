package com.bpt.ui.view.activiti.operation;

import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.ui.component.ConfirmButton;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class RejectedOperation extends CustomComponent {
	@Autowired
	private TaskService taskService;
	private TextField memoTextField;
	private Button agreeBtn;
	private ConfirmButton rejectBtn;
	private Task task;

	public RejectedOperation(Task task) {
		this.task = task;
		initUI();
		initEvent();
	}

	private void initEvent() {
		agreeBtn.addClickListener(e -> {
			completeTask(StringConstants.ReSubmit);
		});

		rejectBtn.addClickListener(e -> {
			completeTask(StringConstants.Cancel);
		});
	}

	private void completeTask(String type) {
		String memo = memoTextField.getValue();
		Map<String, String> processInsteanceVariables = new HashMap<>();
		processInsteanceVariables.put("RejectedAction", type);
		taskService.setVariables(task.getId(), processInsteanceVariables);

		Map<String, String> taskVariables = new HashMap<>();
		taskVariables.put("result", type);
		taskVariables.put("memo", memo);
		taskService.setVariablesLocal(task.getId(), taskVariables);
		taskService.complete(task.getId());
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		// 备注
		HorizontalLayout memoLayout = new HorizontalLayout();
		mainLayout.addComponent(memoLayout);

		Label memoLabel = new Label("Memo:");
		memoLayout.addComponent(memoLabel);
		memoLayout.setComponentAlignment(memoLabel, Alignment.MIDDLE_CENTER);

		memoTextField = new TextField();
		memoLayout.addComponent(memoTextField);

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		mainLayout.addComponent(btnLayout);

		agreeBtn = new Button("ReSubmit");
		agreeBtn.setWidth("100%");
		btnLayout.addComponent(agreeBtn);

		rejectBtn = new ConfirmButton("Cancle", StringConstants.CONFIRM_CANCEL);
		rejectBtn.setWidth("100%");
		btnLayout.addComponent(rejectBtn);
	}

}
