package com.bpt.ui.view.activiti;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.ui.view.activiti.image.ProcessInstanceImage;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ApprovalView.APPROVAL_VIEW)
public class ApprovalView extends CustomComponent implements View {
	public final static String APPROVAL_VIEW = "approvalView";
	@Autowired
	private HistoryService historyService;
	@Autowired
	private ManagementService managementService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private ApplicationContext context;
	private Label titleLabel;
	private Button agreeBtn;
	private Button rejectBtn;
	private VerticalLayout documentInfoLayout;
	private VerticalLayout approvalInfoLayout;
	private TextField memoTextField;
	// 当前的任务
	private Task task;

	@Override
	public void enter(ViewChangeEvent event) {
		task = taskService.createTaskQuery().processInstanceId("42501").singleResult();
		initData(task);
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		agreeBtn.addClickListener(e -> {
			completeTask("Approve");

		});

		rejectBtn.addClickListener(e -> {
			completeTask("Reject");
		});
	}

	private void completeTask(String type) {
		String memo = memoTextField.getValue();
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
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		VerticalLayout titleLayout = buildTitleLayout();
		mainLayout.addComponent(titleLayout);

		VerticalLayout contentLayout = buildContentLayout();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1.0f);

		VerticalLayout btnLayout = buildBtnLayout();
		mainLayout.addComponent(btnLayout);
	}

	private VerticalLayout buildBtnLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		Label line = new Label("<HR style=\"height:1px;border:none;border-top:1px solid #BFBFBF;\">", ContentMode.HTML);
		mainLayout.addComponent(line);

		// 备注
		HorizontalLayout memoLayout = new HorizontalLayout();
		// memoLayout.setWidth("100%");
		mainLayout.addComponent(memoLayout);

		Label memoLabel = new Label("Memo:");
		memoLayout.addComponent(memoLabel);
		memoLayout.setComponentAlignment(memoLabel, Alignment.MIDDLE_CENTER);

		memoTextField = new TextField();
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
		return mainLayout;
	}

	// 内容布局
	private VerticalLayout buildContentLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		TabSheet tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);

		// 文档信息
		documentInfoLayout = new VerticalLayout();
		documentInfoLayout.setCaption("Document Info");
		documentInfoLayout.setSizeFull();
		tabSheet.addTab(documentInfoLayout);

		// 审批信息
		approvalInfoLayout = new VerticalLayout();
		approvalInfoLayout.setCaption("Approval Info");
		approvalInfoLayout.setSizeFull();
		tabSheet.addTab(approvalInfoLayout);
		return mainLayout;
	}

	private VerticalLayout buildTitleLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false));
		// 标题
		titleLabel = new Label("Document Approval");
		titleLabel.setWidthUndefined();
		mainLayout.addComponent(titleLabel);
		mainLayout.setComponentAlignment(titleLabel, Alignment.MIDDLE_CENTER);

		Label line = new Label("<HR style=\"height:1px;border:none;border-top:1px solid #BFBFBF;\">", ContentMode.HTML);
		mainLayout.addComponent(line);
		return mainLayout;
	}

	public void initData(Task task) {
		String processInstanceId = task.getProcessInstanceId();
		// 表单信息
		VerticalLayout documentInfo = buildDocumentInfo(processInstanceId);
		documentInfoLayout.removeAllComponents();
		documentInfoLayout.addComponent(documentInfo);
		// 审批信息
		VerticalLayout approvalInfo = buildApprovalInfo(processInstanceId);
		approvalInfoLayout.removeAllComponents();
		approvalInfoLayout.addComponent(approvalInfo);
	}

	private VerticalLayout buildDocumentInfo(String processInstanceId) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		Label info = new Label("Cost,Ref ProceddInstanceId" + processInstanceId);
		mainLayout.addComponent(info);

		return mainLayout;
	}

	// 审批历史
	private VerticalLayout buildApprovalInfo(String processInstanceId) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		// 执行流程图
		Image image = buildProcessInstanceImage(processInstanceId);
		mainLayout.addComponent(image);
		// 审批信息
		Table table = buildApprovalTable(processInstanceId);
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		return mainLayout;
	}

	private Table buildApprovalTable(String processInstanceId) {

		BeanItemContainer<ApprovalInfo> container = new BeanItemContainer<>(ApprovalInfo.class);

		Table table = new Table();
		table.setWidth("500px");
		table.setContainerDataSource(container);
		table.setColumnHeader("taskName", "Task Name");
		table.setColumnHeader("result", "Result");
		table.setColumnHeader("memo", "Memo");
		table.setColumnHeader("userName", "User Name");
		table.setColumnHeader("operationDate", "Date");
		table.setVisibleColumns("taskName", "result", "memo", "userName", "operationDate");
		table.setPageLength(5);

		List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
				.processInstanceId(processInstanceId).orderByExecutionId().asc().finished().list();
		for (HistoricTaskInstance task : tasks) {

			ApprovalInfo approvalInfo = new ApprovalInfo();
			approvalInfo.setTaskName(task.getName());
			approvalInfo.setOperationDate(task.getEndTime());
			approvalInfo.setUserName(task.getOwner());

			List<HistoricVariableInstance> variables = historyService.createHistoricVariableInstanceQuery()
					.taskId(task.getId()).list();
			for (HistoricVariableInstance historicVariableInstance : variables) {
				String value = historicVariableInstance.getValue().toString();

				switch (historicVariableInstance.getVariableName()) {
				case "result":
					approvalInfo.setResult(value);
					break;
				case "memo":
					approvalInfo.setMemo(value);
				default:
					break;
				}
			}
			container.addBean(approvalInfo);
		}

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
