package com.bpt.ui;

import org.activiti.engine.IdentityService;
import org.activiti.engine.TaskService;
import org.activiti.engine.identity.User;
import org.activiti.engine.task.Task;

import org.activiti.engine.task.TaskQuery;
import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.ui.component.ConfirmButton;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinRequest;
import com.vaadin.spring.annotation.SpringUI;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@SpringUI(path = "activiti")
public class activitiUI extends UI {

	@Autowired
	TaskService taskService;

	@Autowired
	IdentityService identityService;

	@Override
	protected void init(VaadinRequest request) {
		// TODO Auto-generated method stub
		// 主界面采取左右布局，作为菜单，又为视图容器
		BeanItemContainer container = new BeanItemContainer<Task>(Task.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout actionLayout = new HorizontalLayout();
		ComboBox userName = new ComboBox();
		for (User people : identityService.createUserQuery().list()) {
			userName.addItem(people.getId());
		}

		Button search = new Button(StringConstants.Search);
		actionLayout.addComponent(userName);
		actionLayout.addComponent(search);

		search.addClickListener(e -> {
			TaskQuery yuanfengtask = taskService.createTaskQuery().taskCandidateUser((String) userName.getValue());
			container.removeAllItems();
			container.addAll(yuanfengtask.list());
		});

		Button start = new Button(StringConstants.Start);

		mainLayout.addComponent(actionLayout);

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId", StringConstants.Task_Id);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("taskCandidate", StringConstants.Task_Candidate);
		table.setColumnHeader("taskTime", StringConstants.Task_Time);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("taskId", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Task elementData = (Task) itemId;
				return new Label(elementData.getId());

			}
		});

		table.addGeneratedColumn("taskName", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Task elementData = (Task) itemId;
				return new Label(elementData.getName());

			}
		});

		table.addGeneratedColumn("taskCandidate", new ColumnGenerator() { // or
																			// instead
																			// of
																			// "Action"
																			// you
																			// can
																			// add
																			// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Task elementData = (Task) itemId;
				return new Label((String) taskService.getVariable(elementData.getId(), "cost_center"));

			}
		});

		table.addGeneratedColumn("taskTime", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Task elementData = (Task) itemId;
				return new Label(elementData.getCreateTime().toGMTString());

			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Task elementData = (Task) itemId;
				ConfirmButton Compeleted = new ConfirmButton(StringConstants.Complete,
						StringConstants.CONFIRM_COMPLETE);
				Compeleted.addClickListener(e -> {
					taskService.claim(elementData.getId(), (String) userName.getValue());
					taskService.complete(elementData.getId());
					TaskQuery yuanfengtask = taskService.createTaskQuery()
							.taskCandidateUser((String) userName.getValue());
					container.removeAllItems();
					container.addAll(yuanfengtask.list());
				});
				return Compeleted;

			}
		});

		mainLayout.addComponent(table);
		setContent(mainLayout);

		// 添加主菜单
		table.setVisibleColumns("taskId", "taskName", "taskCandidate", "taskTime", "action");
		table.setWidth("100%");
	}

}
