package com.bpt.ui.view.home;

import javax.annotation.PostConstruct;

import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.ApprovalView;
import com.bpt.ui.view.activiti.TaskView;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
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
public class MyRemindTaskView extends CustomComponent implements  LCFinanceRefresh {

	@Autowired
	TaskService taskService;
	@Autowired
	IdentityService identityService;
	@Autowired
	RepositoryService repositoryService;
	@Autowired
	public ContractService contractService;

	private BeanItemContainer<TaskRespond> container;
	private PagedFilterTable<IndexedContainer> table;
	private User user;

	@PostConstruct
	private void init() {
		user = getCurrentUser();
		initUI();
	}

	private void initUI() {
		setCaption(StringConstants.My_REMIND_Task);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 标题
		mainLayout.addComponent(new Label(StringConstants.REMIND_Action_List));

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 筛选功能的表格布局
		table = buildPagedFilterTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new PagedFilterTable<IndexedContainer>();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new PendingApproveDecorator());

		// 将task转换成taskRespond
		// getTaskRespond(taskList);
		container = new BeanItemContainer<TaskRespond>(TaskRespond.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId", StringConstants.Task_Id);
		table.setColumnHeader("processName", StringConstants.Process_Name);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("taskRef", StringConstants.Task_Reference);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				TaskRespond taskRespond = (TaskRespond) itemId;
				Button Approve = new Button("Action");				
				return Approve;
			}
		});

		table.setVisibleColumns("taskId", "processName", "taskName", "taskRef", "action");
		table.setWidth("100%");
		return table;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}


	@Override
	public void refresh() {
	}
}
