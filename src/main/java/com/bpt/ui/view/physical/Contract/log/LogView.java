package com.bpt.ui.view.physical.Contract.log;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.log;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.task.Task;
import org.activiti.engine.HistoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.ui.view.activiti.ApprovalInfo;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class LogView extends CustomComponent {

	@Autowired
	private HistoryService historyService;
	@Autowired
	private TaskService taskService;
	private Contract contract;

	private BeanItemContainer<ApprovalInfo> container;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setCaption("Log");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		Table table = buildTable();
		mainLayout.addComponent(table);
	}

	private Table buildTable() {
		// 表格
		Table table = new Table();
		table.setSizeFull();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");

		table.setColumnHeader("taskId", StringConstants.Task_ID);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("result", StringConstants.Result);
		table.setColumnHeader("memo", StringConstants.Comment);
		table.setColumnHeader("userName", StringConstants.User_Name);
		table.setColumnHeader("operationDate", StringConstants.DATE);

		container = new BeanItemContainer<>(ApprovalInfo.class);
		table.setContainerDataSource(container);

		table.setVisibleColumns("taskId", "taskName", "result", "memo", "userName", "operationDate");

		return table;
	}

	public void initData(Contract contract) {
		this.contract = contract;
		refresh();
	}

	public void refresh() {
		// 根据合同查找出相关的Task
		List<LogTask> logTasks = new ArrayList<>();
		
		List<HistoricTaskInstance> historicTaskInstances = historyService.createHistoricTaskInstanceQuery()
				.taskVariableValueEquals("eventType", "Contract").taskVariableValueEquals("eventId", contract.getId())
				.orderByTaskDueDate().asc().list();
		for(HistoricTaskInstance historicTaskInstance:historicTaskInstances){
			LogTask logTask = new LogTask();
			logTask.setProcessId(historicTaskInstance.getProcessInstanceId());
			logTask.setId(historicTaskInstance.getId());
			logTask.setName(historicTaskInstance.getName());
			logTask.setOperationDate(historicTaskInstance.getCreateTime());
//			historyService.createHistoricTaskInstanceQuery()
//			logTask.setUserName(historicTaskInstance.getu);
		}
		

		List<Task> tasks = taskService.createTaskQuery().taskVariableValueEquals("eventType", "Contract")
				.taskVariableValueEquals("eventId", contract.getId()).orderByTaskDueDate().asc().list();

		
		container.removeAllItems();
	//	container.addAll(approvalInfos);
	}
}
