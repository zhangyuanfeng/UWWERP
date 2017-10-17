package com.bpt.ui.view.home;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.activiti.engine.IdentityService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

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
	@Autowired
	public ApplicationContext context;

	private BeanItemContainer<RemindTaskRespond> container;
	private ErpPagedFilterTable<IndexedContainer> table;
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
		contentLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		contentLayout.setExpandRatio(table, 1.0f);
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, "4924447d-896a-11e7-8868-005056be5fdf");
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new PendingApproveDecorator());

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("lcStatus", "ciqStatus");
		table.setFilterGenerator(erpFilterGenerator);
		// 将task转换成taskRespond
		// getTaskRespond(taskList);
		container = new BeanItemContainer<RemindTaskRespond>(RemindTaskRespond.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("taskId", StringConstants.Task_Id);
		table.setColumnHeader("processName", StringConstants.Process_Name);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("taskRef", StringConstants.Task_Reference);
		table.setColumnHeader("vessel", StringConstants.Vessel);
		table.setColumnHeader("lcStatus", StringConstants.LC_STATUS);
		table.setColumnHeader("lcDueDate", StringConstants.LC_DUE_DATE);
		table.setColumnHeader("ciqStatus", StringConstants.CIQ_STATUS);
		table.setColumnHeader("ciqDueDate", StringConstants.CIQ_DUE_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

		table.addGeneratedColumn("lcDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RemindTaskRespond taskRespond = (RemindTaskRespond) itemId;
				if (taskRespond.getLcDueDate() == null)
					return null;
				return dateFormat.format(taskRespond.getLcDueDate());
			}
		});

		table.addGeneratedColumn("ciqDueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RemindTaskRespond taskRespond = (RemindTaskRespond) itemId;
				if (taskRespond.getCiqDueDate() == null)
					return null;
				return dateFormat.format(taskRespond.getCiqDueDate());
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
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

		table.setVisibleColumns("taskId", "processName", "taskName", "taskRef", "vessel", "lcStatus", "lcDueDate",
				"ciqStatus", "ciqDueDate", "action");
		table.setWidth("100%");
		return table;
	}

	public void refreshRemindList() {
		container.removeAllItems();
		List<RemindTaskRespond> taskRespondList = new Vector<RemindTaskRespond>();

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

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

			String lcStatus = (String) taskService.getVariable(task.getId(), "lcStatus");
			taskRespond.setLcStatus(lcStatus);

			String ciqStatus = (String) taskService.getVariable(task.getId(), "ciqStatus");
			taskRespond.setCiqStatus(ciqStatus);

			String vessel = (String) taskService.getVariable(task.getId(), "vessel");
			taskRespond.setVessel(vessel);

			try {
				Object lcDueDate = taskService.getVariable(task.getId(), "lcDueDate");
				if (lcDueDate != null)
					taskRespond.setLcDueDate(dateFormat.parse((String) lcDueDate));

				Object ciqDueDate = taskService.getVariable(task.getId(), "ciqDueDate");
				if (ciqDueDate != null)
					taskRespond.setCiqDueDate(dateFormat.parse((String) ciqDueDate));
			} catch (Exception e) {
				continue;
			}

			taskRespondList.add(taskRespond);
		}
		container.addAll(taskRespondList);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void refresh() {
		refreshRemindList();
	}
}
