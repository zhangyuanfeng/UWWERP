package com.bpt.ui.view.activiti;

import java.io.InputStream;
import java.util.List;
import org.activiti.engine.FormService;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricVariableInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.activiti.view.ComodityCostConfirmView;
import com.bpt.activiti.view.CompanyConfirmView;
import com.bpt.activiti.view.ConfirmBLTransferView;
import com.bpt.activiti.view.ConfirmLoiView;
import com.bpt.activiti.view.ContractApproveView;
import com.bpt.activiti.view.CostConfirmView;
import com.bpt.activiti.view.IntentionApproveView;
import com.bpt.activiti.view.InvoiceApproveView;
import com.bpt.activiti.view.LCAmendApproveView;
import com.bpt.activiti.view.LCApproveView;
import com.bpt.activiti.view.LongTermContractApproveView;
import com.bpt.activiti.view.PaymentApproveView;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Loi;
import com.bpt.service.BLTransferService;
import com.bpt.entity.LongTermContract;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCService;
import com.bpt.service.LoiService;
import com.bpt.service.LongTermContractService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.activiti.image.ProcessInstanceImage;
import com.bpt.ui.view.activiti.operation.ApproveOperation;
import com.bpt.ui.view.home.HomeView;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.Image;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ApprovalView.APPROVAL_VIEW)
public class ApprovalView extends CustomComponent implements BaseView,View {
	public final static String APPROVAL_VIEW = "approvalView";
	@Autowired
	private HistoryService historyService;
	@Autowired
	private ManagementService managementService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private FormService formService;
    @Autowired
	public ContractService contractService;
    @Autowired
    public LongTermContractService longTermContractService;
    @Autowired
	public ContractCostService contractCostService;
    @Autowired
    public LCService lcService;
    @Autowired
    public ContractInvoiceService contractInvoiceService;
    @Autowired
    public ContractPaymentService contractPaymentService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private LoiService loiService;
	@Autowired
	private BLTransferService bLTransferService;
	
	private Label titleLabel;

	private VerticalLayout documentInfoLayout;
	private VerticalLayout approvalInfoLayout;
	private VerticalLayout operationInfoLayout;
	private TabSheet tabSheet;
	// 当前的任务
	private Task task;

	
	public ApprovalView(@Autowired ApplicationContext context) {
		this.context = context;
		historyService = context.getBean(HistoryService.class);
		managementService = context.getBean(ManagementService.class);
		taskService = context.getBean(TaskService.class);
		formService = context.getBean(FormService.class);
		contractService =  context.getBean(ContractService.class);
		contractCostService =  context.getBean(ContractCostService.class);
		lcService =  context.getBean(LCService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		companyService = context.getBean(CompanyService.class); 
		loiService = context.getBean(LoiService.class); 
		bLTransferService = context.getBean(BLTransferService.class);
		initUI();
	}


	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		VerticalLayout contentLayout = buildContentLayout();
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1.0f);

		operationInfoLayout = new VerticalLayout();
		mainLayout.addComponent(operationInfoLayout);
	}

	// 内容布局
	private VerticalLayout buildContentLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
		

		// 文档信息
		documentInfoLayout = new VerticalLayout();
		documentInfoLayout.addStyleName("123 erp-box-block erp-scrollable-y erp-p-0 erp-nobackground erp-noshadow erp-noborder");
		documentInfoLayout.setCaption(StringConstants.Document_Info);
		documentInfoLayout.setSizeFull();
		tabSheet.addTab(documentInfoLayout);

		// 审批信息
		approvalInfoLayout = new VerticalLayout();
		approvalInfoLayout.addStyleName("456 erp-box-block erp-scrollable-y  erp-noshadow erp-noborder");
		approvalInfoLayout.setCaption("Approval Info");
		approvalInfoLayout.setSizeFull();
		tabSheet.addTab(approvalInfoLayout);
		return mainLayout;
	}

	private VerticalLayout buildTitleLayout() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false));
		// 标题
		titleLabel = new Label(StringConstants.Document_Approval);
		titleLabel.setWidthUndefined();
		mainLayout.addComponent(titleLabel);
		mainLayout.setComponentAlignment(titleLabel, Alignment.MIDDLE_CENTER);

		Label line = new Label("<HR style=\"height:1px;border:none;border-top:1px solid #BFBFBF;\">", ContentMode.HTML);
		mainLayout.addComponent(line);
		return mainLayout;
	}

	/**
	 * 初始化数据
	 * 
	 * @param task
	 */
	public void initData(Task task) {
		this.task = task;
		String processInstanceId = task.getProcessInstanceId();
		// 表单信息
		VerticalLayout documentInfo = buildDocumentInfo(processInstanceId);
		documentInfoLayout.removeAllComponents();
		documentInfoLayout.addComponent(documentInfo);
		// 审批信息
		HorizontalLayout approvalInfo = buildApprovalInfo(processInstanceId);
		approvalInfoLayout.removeAllComponents();
		approvalInfoLayout.addComponent(approvalInfo);

		tabSheet.setSelectedTab(documentInfoLayout);
		// 操作
		CustomComponent operation = buildOperationLayout();
		operationInfoLayout.removeAllComponents();
		operationInfoLayout.addComponent(operation);
	}

	private CustomComponent buildOperationLayout() {

		CustomComponent component = null;
		component = (CustomComponent) context.getBean(ApproveOperation.class, task);

		return component;
	}

	private VerticalLayout buildDocumentInfo(String processInstanceId) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.removeAllComponents();
    	String costId = (String) taskService.getVariable(task.getId(), "eventId");
    	
    	String costType = (String) taskService.getVariable(task.getId(), "eventType");    	
    	if(costType.equals("Contract")){
    		
    		Contract contract = contractService.findById(NumberUtils.parseInt(costId));
	        if(contract !=null){
	        	if(contract.getStatusId().getStatusName().startsWith("Offer")){
	        		IntentionApproveView mainView =context.getBean(IntentionApproveView.class);
					mainView.initDate(contract);
					mainLayout.addComponent(mainView);
	        	}else{
	        		ContractApproveView mainView =context.getBean(ContractApproveView.class);
					mainView.initBrowseData(contract);
					mainView.initDate(contract);
					mainLayout.addComponent(mainView);
	        	}
	        }
    	}
    	if(costType.equals("LongTermContract")){
    		LongTermContract ltContract = longTermContractService.findById(NumberUtils.parseInt(costId));
    		if(ltContract != null){
    			LongTermContractApproveView mainView = context.getBean(LongTermContractApproveView.class);
    			mainView.initDate(ltContract);
    			mainLayout.addComponent(mainView);
    		}
    	}
    	if(costType.equals("ComodityCost")){
    		
    		ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
	        if(contractCost !=null){
	        		ComodityCostConfirmView mainView =context.getBean(ComodityCostConfirmView.class);
					mainView.initData(contractCost);
					mainLayout.addComponent(mainView);
	        }
    	}
    	
    	if(costType.equals("Invoice")){
    		
    		ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));
	        if(contractInvoice !=null){
	        	InvoiceApproveView mainView =context.getBean(InvoiceApproveView.class);
				mainView.initEditData(contractInvoice);
				mainLayout.addComponent(mainView);
	        }
    	}
    	
    	if(costType.equals("Company")){
    		
    		Company company = companyService.findById(NumberUtils.parseInt(costId));
	        if(company !=null){
	        	CompanyConfirmView mainView =context.getBean(CompanyConfirmView.class);
				mainView.initCompany(company);
				mainLayout.addComponent(mainView);
	        }
    	}
    	
    	
    	if(costType.equals("Cost")){
    		
    		ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));
	        if(contractCost !=null){
	        	CostConfirmView mainView =context.getBean(CostConfirmView.class);
				mainView.initData(contractCost);
				mainLayout.addComponent(mainView);
	        }
    	}
    	
    	if(costType.equals("LOI")){
    		
    		Loi loi = loiService.findById(NumberUtils.parseInt(costId));
	        if(loi !=null){
	        	ConfirmLoiView mainView =context.getBean(ConfirmLoiView.class);
				mainView.initData(loi);
				mainLayout.addComponent(mainView);
	        }
    	}
    	
    	if(costType.equals("LC")){
    		
    		Letterofcredit contractCost = lcService.findById(NumberUtils.parseInt(costId));
	        if(contractCost !=null){
	        	if(contractCost.getStatus().getId() == ItemConstants.ITEM_LC_Pending_Approval){
	        		LCApproveView mainView =context.getBean(LCApproveView.class);
					mainView.initBrowseData(contractCost);
					mainLayout.addComponent(mainView);
	        	}else if(contractCost.getStatus().getId() == ItemConstants.ITEM_LC_AMEND){
	        		LCAmendApproveView mainView =context.getBean(LCAmendApproveView.class);
					mainView.initBrowseData(contractCost);
					mainLayout.addComponent(mainView);
	        	}
	        }
    	}

    	if(costType.equals("Payment")){
    		ContractPayment payment = contractPaymentService
					.findById(NumberUtils.parseInt(costId));
	        if(payment !=null){
	        	PaymentApproveView mainView =context.getBean(PaymentApproveView.class);
					mainView.initData(payment);
					mainLayout.addComponent(mainView);
	        }
    	}
    	
    	if(costType.equals("BLTransfer")){
    		BLTransfer blTransfer = bLTransferService.findById(NumberUtils.parseInt(costId));
	        if(blTransfer !=null){
	        	ConfirmBLTransferView mainView =context.getBean(ConfirmBLTransferView.class);
					mainView.initData(blTransfer);
					mainLayout.addComponent(mainView);
	        }
    	}


    	
		return mainLayout;
	}

	// 审批历史
	private HorizontalLayout buildApprovalInfo(String processInstanceId) {
		HorizontalLayout mainLayout = new HorizontalLayout();
		//mainLayout.addStyleName("erp-box-block erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.removeAllComponents();
		// 执行流程图
		VerticalLayout imageContainer = new VerticalLayout();
		imageContainer.setWidth("600");
		//imageContainer.setHeight("500");
		//imageContainer.addStyleName("erp-scrollable-y");
		mainLayout.addComponent(imageContainer);
		Image image = buildProcessInstanceImage(processInstanceId);
		image.setWidth("100%");
		imageContainer.addComponent(image);
		
		// 审批信息
		VerticalLayout tableContainer = new VerticalLayout();
		tableContainer.setSizeFull();
		mainLayout.addComponent(tableContainer);
		mainLayout.setExpandRatio(tableContainer, 1.0f);
		Table table = buildApprovalTable(processInstanceId);
		tableContainer.addComponent(table);
		tableContainer.setExpandRatio(table, 1.0f);
		return mainLayout;
	}

	private Table buildApprovalTable(String processInstanceId) {

		BeanItemContainer<ApprovalInfo> container = new BeanItemContainer<>(ApprovalInfo.class);

		Table table = new Table();
		table.removeAllItems();
		table.setSizeFull();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		table.setContainerDataSource(container);
		table.setColumnHeader("taskId", StringConstants.Task_ID);
		table.setColumnHeader("taskName", StringConstants.Task_Name);
		table.setColumnHeader("result", StringConstants.Result);
		table.setColumnHeader("memo", StringConstants.Comment);
		table.setColumnHeader("userName", StringConstants.User_Name);
		table.setColumnHeader("operationDate", StringConstants.DATE);
			
		table.setVisibleColumns("taskId", "taskName", "result", "memo", "userName", "operationDate");
		table.setPageLength(5);

		List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
				.processInstanceId(processInstanceId).orderByExecutionId().asc().finished().list();
		for (HistoricTaskInstance task : tasks) {

			ApprovalInfo approvalInfo = new ApprovalInfo();
			approvalInfo.setTaskId(task.getId());
			approvalInfo.setTaskName(task.getName());
			approvalInfo.setOperationDate(task.getEndTime());
			approvalInfo.setUserName(task.getAssignee());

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


	@Override
	public void enter(ViewChangeEvent event) {
		
	}


	@Override
	public String getPathName() {
		return StringConstants.Pending_Task_Detail;
	}


	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}


	@Override
	public String getViewName() {
		return APPROVAL_VIEW;
	}


	@Override
	public String getParentViewName() {
		return HomeView.HOME_VIEW;
	}

}
