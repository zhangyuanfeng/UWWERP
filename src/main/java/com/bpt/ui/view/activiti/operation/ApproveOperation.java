package com.bpt.ui.view.activiti.operation;

import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.home.HomeView;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextArea;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ApproveOperation extends CustomComponent {
	@Autowired
	private TaskService taskService;
	private TextArea memoTextField;
	private Button agreeBtn;
	private Button rejectBtn;
	private Task task;

	public ApproveOperation(Task task) {
		this.task = task;
		initUI();
		initEvent();
	}

	private void initEvent() {
		agreeBtn.addClickListener(e -> {
			completeTask("Approve");
			UI.getCurrent().getNavigator().navigateTo(HomeView.HOME_VIEW);
			HomeView view = (HomeView) UI.getCurrent().getNavigator().getCurrentView();
			view.refreshPendingList();
		});

		rejectBtn.addClickListener(e -> {
			completeTask("Reject");
			UI.getCurrent().getNavigator().navigateTo(HomeView.HOME_VIEW);
			HomeView view = (HomeView) UI.getCurrent().getNavigator().getCurrentView();
			view.refreshPendingList();
		});
	}

	private void completeTask(String type) {
		String memo = memoTextField.getValue();
		taskService.claim(task.getId(), getCurrentUser().getUserid());
		Map<String, String> processInsteanceVariables = new HashMap<>();
		processInsteanceVariables.put("ApproveAction", type);
		processInsteanceVariables.put("ApproveCmmt", memo);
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

		Label memoLabel = new Label("Comment:");
		memoLayout.addComponent(memoLabel);
		memoLayout.setComponentAlignment(memoLabel, Alignment.MIDDLE_CENTER);

		memoTextField = new TextArea();
		memoTextField.setWidth("500");
		memoLayout.addComponent(memoTextField);

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		mainLayout.addComponent(btnLayout);

		agreeBtn = new Button("Agree");
		agreeBtn.setWidth("100%");
		btnLayout.addComponent(agreeBtn);

		rejectBtn = new Button("Reject");
		rejectBtn.setWidth("100%");
		btnLayout.addComponent(rejectBtn);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
