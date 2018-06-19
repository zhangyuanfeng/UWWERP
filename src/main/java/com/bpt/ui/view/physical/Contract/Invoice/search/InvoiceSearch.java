package com.bpt.ui.view.physical.Contract.Invoice.search;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.InvoiceSearchService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.Invoice.AddContractInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Invoice.CompleteInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceView;
import com.bpt.ui.view.physical.Contract.Invoice.ViewContractInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Invoice.commercial.AddCommercialInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Invoice.oldResource.AddInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class InvoiceSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private InvoiceSearchService invoiceSearchService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;

	private MenuBar statusMenuBar;
	private Button setRequest;
	private Button addInvoice;
	private Button addoldResourceInvoice;
	private Button addCommercialInvoice;
	private BeanItemContainer<InvoiceResponse> container;
	private InvoiceRequest invoiceRequest = new InvoiceRequest();
	private InvoiceView invoiceView;

	private TableExport tableExport;
	private ErpPagedFilterTable<IndexedContainer> table;
	private MainMenu mainMenu;
	
	public InvoiceSearch(Item role, InvoiceView invoiceView) {
		invoiceRequest.setRole(role);
		this.invoiceView = invoiceView;
	}

	@PostConstruct
	private void init() {
		invoiceRequest.setCurrentUserId(getCurrentUser().getId());
		mainMenu = (MainMenu) UI.getCurrent().getData();
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private void initEvent() {
		setRequest.addClickListener(e -> {
			Window window = context.getBean(InvoiceRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});

		addInvoice.addClickListener(e -> {
			AddContractInvoiceWindow addContractInvoiceWindow = new AddContractInvoiceWindow(context, invoiceView);
			addContractInvoiceWindow.initNewEvent(null);
			addContractInvoiceWindow.setContract(null);
			addContractInvoiceWindow.setWidth("1500px");
			UI.getCurrent().addWindow(addContractInvoiceWindow);
		});

		addoldResourceInvoice.addClickListener(e -> {
			AddInvoiceWindow addInvoiceWindow = new AddInvoiceWindow(context);
			addInvoiceWindow.initNewData(invoiceRequest.getRole());
			addInvoiceWindow.setWidth("1200px");
			UI.getCurrent().addWindow(addInvoiceWindow);
		});
		
		addCommercialInvoice.addClickListener(e -> {
			AddCommercialInvoiceWindow addInvoiceWindow = new AddCommercialInvoiceWindow(context);
			addInvoiceWindow.initNewData(invoiceRequest.getRole());
			addInvoiceWindow.setWidth("1200px");
			UI.getCurrent().addWindow(addInvoiceWindow);
		});
	}

	public InvoiceRequest getInvoiceRequest() {
		return invoiceRequest;
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		String tableCode = "";
		if (invoiceRequest.getRole().getId().intValue() == ItemConstants.ITEM_ROLE_BUYER)
			tableCode = "8c5db480-896f-11e7-8868-005056be5fdf";
		else if (invoiceRequest.getRole().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER)
			tableCode = "906d3492-896f-11e7-8868-005056be5fdf";
		table = buildPagedFilterTable(tableCode);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

		mainLayout.addComponent(buildActionLayout());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode);
		table.setSizeFull();
		table.setFilterBarVisible(true);
		InvoiceFilterGenerator invoiceFilterGenerator = new InvoiceFilterGenerator();
		invoiceFilterGenerator.setSelectFilterColumns("resourceRef", "invoiceRef", "commodityName", "settlementStatus");

		table.setFilterGenerator(invoiceFilterGenerator);
		// 双击事件
		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					InvoiceResponse invoiceResponse = (InvoiceResponse) event.getItemId();
					ContractInvoice contractInvoice = contractInvoiceService.findById(invoiceResponse.getInvoiceId());
					ViewContractInvoiceWindow viewContractInvoiceWindow = new ViewContractInvoiceWindow(context,
							invoiceView);
					viewContractInvoiceWindow.initEditData(contractInvoice);
					viewContractInvoiceWindow.setWidth("1500");
					UI.getCurrent().addWindow(viewContractInvoiceWindow);
				}
			}
		});

		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				InvoiceResponse invoiceResponse = (InvoiceResponse) itemId;
				ContractInvoice contractInvoice = contractInvoiceService.findById(invoiceResponse.getInvoiceId());

				HorizontalLayout operationLayout = new HorizontalLayout();
				// 浏览按钮
				Button browseButton = new Button(StringConstants.Browse);
				browseButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(browseButton);
				browseButton.addClickListener(e -> {
					ViewContractInvoiceWindow viewContractInvoiceWindow = new ViewContractInvoiceWindow(context,
							invoiceView);
					viewContractInvoiceWindow.initEditData(contractInvoice);
					UI.getCurrent().addWindow(viewContractInvoiceWindow);
				});

				// 判断当前发票是否可以Cancel
				List<ContractPayment> contractPayments = contractPaymentDetailService
						.findActivePaymentByContractInvoice(contractInvoice,
								ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getItem());
				boolean isCanceled = contractPayments.size() == 0;

				// 编辑按钮
				if (invoiceResponse.getStatusId() == ItemConstants.ITEM_INVOICE_DRAFT
						|| invoiceResponse.getStatusId() == ItemConstants.ITEM_INVOICE_REJECTED) {
					Button editButton = new Button(StringConstants.EDIT);
					editButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(editButton);
					editButton.addClickListener(e -> {

						AddContractInvoiceWindow addContractInvoiceWindow = new AddContractInvoiceWindow(context,
								invoiceView);
						addContractInvoiceWindow.initEditData(contractInvoice);
						addContractInvoiceWindow.setContract(null);
						UI.getCurrent().addWindow(addContractInvoiceWindow);
					});

					// Cancle按钮
					Button cancelButton = new Button(StringConstants.Cancel);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						CancelOperation(invoiceResponse);
					});
				}
				// Query 查询历史审批流程记录
				if (invoiceResponse.getStatusId() != ItemConstants.ITEM_INVOICE_DRAFT) {
					Button queryBtn = new Button("Query");
					operationLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener((e) -> {
						List<HistoricProcessInstance> contractHistoricProcessInstances = new ArrayList<>();

						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("ExportInvoiceConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Invoice")
								// 数据主键
								.variableValueEquals("eventId", invoiceResponse.getInvoiceId().toString()).list());

						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("FinalInvoiceConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Invoice")
								// 数据主键
								.variableValueEquals("eventId", invoiceResponse.getInvoiceId().toString()).list());

						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("LCInvoiceConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Invoice")
								// 数据主键
								.variableValueEquals("eventId", invoiceResponse.getInvoiceId().toString()).list());

						for (HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances) {
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}

					});
				}

				/**
				 * ZCX 1.当处于approved,completed,rejected状态下添加Cancel按钮。
				 * 2.添加Cancel按钮，Cancel前需确认，该发票没有关联任何非Cancel状态的Payment
				 */
				// complete按钮及cancel按钮
				if (invoiceResponse.getStatusId() == ItemConstants.ITEM_INVOICE_APPROVED) {
					// complete按钮
					Button completeButton = new Button(StringConstants.Complete);
					// ConfirmButton(StringConstants.Complete, StringConstants.CONFIRM_COMPLETE);
					completeButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(completeButton);
					completeButton.addClickListener(e -> {
						CompleteInvoiceWindow viewContractInvoiceWindow = new CompleteInvoiceWindow(context,
								invoiceView);
						viewContractInvoiceWindow.initEditData(contractInvoice);
						UI.getCurrent().addWindow(viewContractInvoiceWindow);
					});
					
					// cancel按钮
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						CancelOperation(invoiceResponse);
					});
				}

				if (invoiceResponse.getStatusId() == ItemConstants.ITEM_INVOICE_COMPLETED) {

					// cancel按钮
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);
					cancelButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
					cancelButton.setVisible(isCanceled);
					cancelButton.addClickListener(e -> {
						// ProcessDefinition processDefintition =
						// repositoryService.createProcessDefinitionQuery()
						// .processDefinitionKey("CancelInvoiceConfirm").latestVersion().singleResult();
						//
						// List<ContractInvoiceDetail> contractInvoiceDetails =
						// contractInvoiceDetailService
						// .findByContractInvoice(contractInvoice);
						//
						// if(contractInvoiceDetails.size() > 0){
						// ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetails.get(0);
						// ContractCost contractCost = contractInvoiceDetail.getContractCost();
						//
						// Map<String, String> variables = new HashMap<String, String>();
						// variables.put("costCenter",
						// contractCost.getContract().getCostCenter().getCostCenterCode());
						// variables.put("eventType", "Invoice");
						// variables.put("eventAction", "Submit");
						// variables.put("eventId", new Integer(contractInvoice.getId()).toString());
						//
						// ProcessInstance processInstance =
						// formService.submitStartFormData(processDefintition.getId(),
						// variables);
						// }
						CancelOperation(invoiceResponse);
					});
					operationLayout.addComponents(cancelButton);
				}
				return operationLayout;
			}
		});

		container = new BeanItemContainer<>(InvoiceResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("statusName", StringConstants.INVOICE_STATUS);
		table.setColumnHeader("invoiceRef", StringConstants.INVOICE_REF);
		table.setColumnHeader("invoicePartyCode", StringConstants.INVOICE_TO);
		table.setColumnHeader("typeName", StringConstants.Invoice_Type);
		table.setColumnHeader("counterPartyCode", StringConstants.CONTRACT_COUNTERPARTY);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("commodityName", StringConstants.COMMODITY);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		// table.setColumnHeader("price", StringConstants.PRICE);
		// table.setColumnHeader("quantity", StringConstants.QUANTITY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("settlementStatus", StringConstants.SETTLEMENT_STATUS);
		table.setColumnHeader("createDate", StringConstants.INVOICE_DATE);
		table.setColumnHeader("operationUserName", StringConstants.OPERATION_USER);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段
		pageSort();
		// updateData();
		return table;
	}

	/*
	 * 操作Cancel的方法
	 */
	public void CancelOperation(InvoiceResponse invoiceResponse) {
		ContractInvoice contractInvoice = contractInvoiceService.findById(invoiceResponse.getInvoiceId());

		List<ContractPaymentDetail> contractPaymentDetailList = contractPaymentDetailService
				.findByContractInvoice(contractInvoice);
		// 定义set集合用来存放payment是cancel状态的ContractPaymentDetail
		Set<ContractPaymentDetail> conList = new HashSet<>();
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetailList) {
			// 如果该付款的状态不是Cancel
			ContractPayment payment = contractPaymentService.findById(contractPaymentDetail.getPaymentId());
			if (payment != null && payment.getPaymentStatus().getId() != ItemConstants.ITEM_PAYMENT_CANCEL) {
				conList.add(contractPaymentDetail);
			}
		}
		if (conList.size() > 0) { // 该发票有关联 非Cancel状态的Payment 不能修改
			NotificationUtil.error("Payment has not been canceled, can not be canceled.");
			return;
		}

		// 校验offset
		List<ContractInvoiceOffset> contractInvoiceOffsets = contractInvoiceOffsetService
				.findByLinkContractInvoice(contractInvoice);
		for (ContractInvoiceOffset contractInvoiceOffset : contractInvoiceOffsets) {
			if (!contractInvoiceOffset.getContractInvoice().getInvoiceStatusId()
					.equals(ItemEnum.getInstance().INV_STATUS_Cancel.getItem())) {
				NotificationUtil.error("Offset Invoice has not been canceled, can not be canceled.");
				return;
			}
		}

		// 开始取消操作
		// 没有关联非Cancel的payment
		contractInvoice.setInvoiceStatusId(itemService.findById(ItemConstants.ITEM_INVOICE_CANCEL));
		contractInvoiceService.save(contractInvoice);
		// 修改完成之后需刷新Table
		updateData();

	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		List<Item> paymentStatusList = itemService.findByGroup(ItemConstants.GROUP_INVOICE_STATUS);
		for (Item item : paymentStatusList) {
			statusMenuBar.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}

		addoldResourceInvoice = new Button(StringConstants.Old_Resource_Invoice);
		addoldResourceInvoice.setIcon(FontAwesome.PLUS);
		addoldResourceInvoice.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addoldResourceInvoice);

		addInvoice = new Button(StringConstants.New_Invoice);
		addInvoice.setIcon(FontAwesome.PLUS);
		addInvoice.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addInvoice);

		setRequest = new Button(StringConstants.Set_Condition);
		setRequest.setIcon(FontAwesome.SEARCH);
		setRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setRequest);
		
		addCommercialInvoice = new Button("Commercial Invoice");
		addCommercialInvoice.setIcon(FontAwesome.PLUS);
		addCommercialInvoice.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addCommercialInvoice);

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			updateData();
		});
		mainLayout.addComponent(refreshBtn);
		
		return mainLayout;
	}

	// 根据状态搜索Invoice列表
	class SearchCommand implements Command {
		private Item status;

		public SearchCommand(Item status) {
			this.status = status;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}
			if (status == invoiceRequest.getStatus()) {
				selectedItem.setChecked(false);
				invoiceRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				invoiceRequest.setStatus(status);
			}

			updateData();
		}
	}

	public void updateData() {
		invoiceRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());		
		List<InvoiceResponse> invoiceResponses = invoiceSearchService.findInvoiceBySql(invoiceRequest);
		container.removeAllItems();
		container.addAll(invoiceResponses);

	}

	public void pageSort() {
		table.setVisibleColumns("statusName", "invoiceRef", "invoicePartyCode", "typeName", "counterPartyCode",
				"paymentRole", "contractRef", "resourceRef", "commodityName", "vesselName", "amount",
				"settlementStatus", "createDate", "operationUserName", "action");
	}

	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Invoice Report", table);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Invoice_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Invoice Report", table);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Invoice_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

}
