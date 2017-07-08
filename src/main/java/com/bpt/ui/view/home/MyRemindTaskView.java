package com.bpt.ui.view.home;

import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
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
public class MyRemindTaskView extends CustomComponent implements LCFinanceRefresh {

	@Autowired
	TaskService taskService;
	@Autowired
	IdentityService identityService;
	@Autowired
	RepositoryService repositoryService;
	@Autowired
	public ContractService contractService;

	private BeanItemContainer<RemindTaskRespond> container;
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
		container = new BeanItemContainer<RemindTaskRespond>(RemindTaskRespond.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId", StringConstants.Task_Id);
		table.setColumnHeader("processName", StringConstants.Process_Name);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("taskRef", StringConstants.Task_Reference);
		table.setColumnHeader("needIssuedLC", StringConstants.NEED_ISSUED_LC);
		table.setColumnHeader("needUpdateCIQ", StringConstants.NEED_UPDATE_CIQ);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("needIssuedLC", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				RemindTaskRespond taskRespond = (RemindTaskRespond) itemId;
				CheckBox checkBox = new CheckBox();
				checkBox.setValue(taskRespond.isNeedIssuedLC());
				checkBox.setEnabled(false);
				return checkBox;
			}
		});

		table.addGeneratedColumn("needUpdateCIQ", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				RemindTaskRespond taskRespond = (RemindTaskRespond) itemId;
				CheckBox checkBox = new CheckBox();
				checkBox.setValue(taskRespond.isNeedUpdateCIQ());
				checkBox.setEnabled(false);
				return checkBox;
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				RemindTaskRespond taskRespond = (RemindTaskRespond) itemId;
				Button button = new Button("Go to the Contract");
				button.addStyleName("link erp-txt-blue");
				button.addClickListener((e) -> {
					// 点击后将候选人移走
					taskService.deleteCandidateUser(taskRespond.getTaskId(), getCurrentUser().getUserid());
					container.removeItem(taskRespond);
					// 跳转到合同界面
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(taskRespond.getTaskRef()));
				});
				return button;
			}
		});

		table.setVisibleColumns("taskId", "processName", "taskName", "taskRef", "needIssuedLC", "needUpdateCIQ",
				"action");
		table.setWidth("100%");
		return table;
	}

	public void refreshRemindList() {
		container.removeAllItems();
		List<RemindTaskRespond> taskRespondList = new Vector<RemindTaskRespond>();

		// 查询出需要提醒的所有任务
		List<Task> tasks = taskService.createTaskQuery().processDefinitionKey("RemindTask")
				.taskCandidateUser((String) user.getUserid()).list();
		for (Task task : tasks) {
			RemindTaskRespond taskRespond = new RemindTaskRespond();

			taskRespond.setTask(task);
			taskRespond.setTaskId(task.getId());
			taskRespond.setTaskTime(task.getCreateTime());
			taskRespond.setTaskName(task.getName());

			String processId = task.getProcessDefinitionId();
			ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionId(processId).singleResult();
			taskRespond.setProcessName(processDefinition.getName());

			String eventId = (String) taskService.getVariable(task.getId(), "eventId");
			taskRespond.setTaskRef(contractService.findContractIdById(NumberUtils.parseInt(eventId)));

			String needIssuedLC = (String) taskService.getVariable(task.getId(), "needIssuedLC");
			taskRespond.setNeedIssuedLC(Boolean.parseBoolean(needIssuedLC));

			String needUpdateCIQ = (String) taskService.getVariable(task.getId(), "needUpdateCIQ");
			taskRespond.setNeedUpdateCIQ(Boolean.parseBoolean(needUpdateCIQ));

			taskRespondList.add(taskRespond);
		}
		container.addAll(taskRespondList);
		table.setPageLength(container.size());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void refresh() {
		refreshRemindList();
	}
}
