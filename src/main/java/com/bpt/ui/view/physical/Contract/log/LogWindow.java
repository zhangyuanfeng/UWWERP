package com.bpt.ui.view.physical.Contract.log;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.ui.view.activiti.image.ProcessInstanceImage;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class LogWindow extends Window {

	@Autowired
	private HistoryService historyService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ManagementService managementService;

	private BeanItemContainer<LogTask> container;

	private HistoricProcessInstance historicProcessInstance;

	public LogWindow(HistoricProcessInstance historicProcessInstance) {
		this.historicProcessInstance = historicProcessInstance;
	}

	@PostConstruct
	private void initUI() {
		setCaption(StringConstants.PROCESS_BROWSE);
		setWidth("1500px");
		setHeight("800px");
		center();
		setModal(true);

		// 主布局
		Panel panel = new Panel();
		panel.setSizeFull();
		setContent(panel);

		HorizontalLayout infoLayout = new HorizontalLayout();
		infoLayout.setMargin(true);
		infoLayout.setSpacing(true);
		infoLayout.setWidth("100%");
		panel.setContent(infoLayout);

		Image image = buildProcessInstanceImage(historicProcessInstance.getId());
		image.setWidth("100%");
		infoLayout.addComponent(image);

		Table table = buildTable();
		table.setWidth("100%");
		infoLayout.addComponent(table);
	}

	// 审批历史
	private Table buildTable() {
		// 表格
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");

		table.setColumnHeader("id", StringConstants.Task_ID);
		table.setColumnHeader("name", StringConstants.Task_Name);
		table.setColumnHeader("result", StringConstants.Result);
		table.setColumnHeader("memo", StringConstants.Comment);
		table.setColumnHeader("userName", StringConstants.User_Name);
		table.setColumnHeader("operationDate", StringConstants.DATE);

		container = new BeanItemContainer<>(LogTask.class);
		table.setContainerDataSource(container);

		table.setVisibleColumns("id", "name", "result", "memo", "userName", "operationDate");

		// 找出相关的Task
		List<LogTask> logTasks = new ArrayList<>();

		List<HistoricTaskInstance> historicTaskInstances = historyService.createHistoricTaskInstanceQuery()
				.processInstanceId(historicProcessInstance.getId()).list();
		for (HistoricTaskInstance historicTaskInstance : historicTaskInstances) {
			LogTask logTask = new LogTask();
			logTask.setProcessId(historicTaskInstance.getProcessInstanceId());
			logTask.setId(historicTaskInstance.getId());
			logTask.setName(historicTaskInstance.getName());
			logTask.setOperationDate(historicTaskInstance.getEndTime());
			logTask.setUserName(historicTaskInstance.getAssignee());

			// 查询任务的变量获取审批结果和备注信息
			List<HistoricVariableInstance> variables = historyService.createHistoricVariableInstanceQuery()
					.taskId(historicTaskInstance.getId()).list();
			for (HistoricVariableInstance historicVariableInstance : variables) {
				String value = historicVariableInstance.getValue().toString();
				switch (historicVariableInstance.getVariableName()) {
				case "result":
					logTask.setResult(value);
					break;
				case "memo":
					logTask.setMemo(value);
					break;
				default:
					break;
				}
			}
			logTasks.add(logTask);
		}

		container.addAll(logTasks);

		return table;
	}

	// 生成流程图
	private Image buildProcessInstanceImage(String processInstanceId) {
		Command<InputStream> cmd = context.getBean(ProcessInstanceImage.class, processInstanceId);

		Image image = new Image("", new StreamResource(new StreamSource() {
			@Override
			public InputStream getStream() {
				return managementService.executeCommand(cmd);
			}
		}, ""));
		return image;
	}

}
