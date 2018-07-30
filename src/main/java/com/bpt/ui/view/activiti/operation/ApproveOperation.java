package com.bpt.ui.view.activiti.operation;

import java.util.HashMap;
import java.util.Map;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.User;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.home.HomeView;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ApproveOperation extends CustomComponent {
	@Autowired
	private TaskService taskService;
	private TextArea memoTextField;
	private Button agreeBtn;
	private ConfirmButton rejectBtn;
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
			view.getPendingApproveSheet().refreshPendingList(task.getId());
		});

		rejectBtn.addClickListener(e -> {
			completeTask("Reject");
			UI.getCurrent().getNavigator().navigateTo(HomeView.HOME_VIEW);
			HomeView view = (HomeView) UI.getCurrent().getNavigator().getCurrentView();
			view.getPendingApproveSheet().refreshPendingList(task.getId());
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
		mainLayout.addStyleName("erp-p-15");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		Label memoLabel = new Label(StringConstants.Comment);
		memoLabel.addStyleName("erp-form-label");

		memoTextField = new TextArea();
		memoTextField.addStyleName("erp-form-control");
		memoTextField.setWidth("100%");

		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.addStyleName("erp-componentAutoWidth txt-center");
		btnLayout.setWidth("100%");
		mainLayout.addComponents(memoLabel, memoTextField, btnLayout);

		agreeBtn = new Button(StringConstants.Agree);
		agreeBtn.addStyleName("erp-btn erp-primary erp-mr-5");
		btnLayout.addComponent(agreeBtn);

		rejectBtn = new ConfirmButton(StringConstants.Reject, StringConstants.CONFIRM_REJECT);
		rejectBtn.addStyleName("erp-btn erp-secondary");
		btnLayout.addComponent(rejectBtn);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
