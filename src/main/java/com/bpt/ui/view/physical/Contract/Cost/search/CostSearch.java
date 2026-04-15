package com.bpt.ui.view.physical.Contract.Cost.search;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.CostSearchService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.BrowseContractCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Cost.CostDecorator;
import com.bpt.ui.view.physical.Contract.Cost.CostView;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.server.ConnectorResource;
import com.vaadin.server.DownloadStream;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.Resource;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinResponse;
import com.vaadin.server.VaadinService;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class CostSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CostSearchService costSearchService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private RuntimeService runtimeService;
	@Autowired
	private HistoryService historyService;

	private CostView costView;
	private MenuBar statusMenuBar;
	private BeanItemContainer<CostResponse> container;
	private Button setCostRequest;
	private Button addCost;
	private ConfirmButton costCancel;
	private ErpPagedFilterTable<IndexedContainer> table;
	private CostRequest costRequest = new CostRequest();
	private MainMenu mainMenu;
	
	private Button export;
	
	private TableExport tableExport;
	
	
	public CostSearch(Item costRole, CostView costView) {
		costRequest.setCostRole(costRole);
		costRequest.setCurrentUserId(getCurrentUser().getId());
		this.costView = costView;
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public CostRequest getCostRequest() {
		return costRequest;
	}

	public void updateData() {
		costRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());	
		List<CostResponse> costResponses = costSearchService.findCostBySql(costRequest);
		container.removeAllItems();
		container.addAll(costResponses);

	}

	public void pageSort() {
		table.setVisibleColumns("statusName", "costTypeName", "price", "amount", "qty", "resourceRef", "vesselName",
				"dischargePort", "contractRef", "counterCompanyCode", "applyDate", "operationUserName",
				"paymentRoleName", "action");
	}

	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		initUI();
		initEvent();
	}

	private void initEvent() {
		setCostRequest.addClickListener(e -> {
			Window window = context.getBean(CostRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});

		addCost.addClickListener(e -> {
			AddCostWindow addCostWindow = new AddCostWindow(context, costView);
			addCostWindow.initNewCost(null);
			addCostWindow.setWidth("1200px");
			UI.getCurrent().addWindow(addCostWindow);
		});
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		
		// 表格
		String tableCode = "";
		if (costRequest.getCostRole().getId().intValue() == ItemConstants.ITEM_ROLE_BUYER)
			tableCode = "fd3021ad-896e-11e7-8868-005056be5fdf";
		else if (costRequest.getCostRole().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER)
			tableCode = "498c80b4-896e-11e7-8868-005056be5fdf";
		table = buildPagedFilterTable(tableCode);
				
		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Cost Report", table);
		
		table.addValueChangeListener(e -> {
			tableExport.clear();
			tableExport.initData("Cost Report", table);
		});

		
		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
		mainLayout.addComponent(buildActionLayout());
		
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);
		
	}

	// 可过滤表格
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode);
		table.setSizeFull();
		table.setFilterBarVisible(true);
		CostFilterGenerator costFilterGenerator = new CostFilterGenerator();
		table.setFilterGenerator(costFilterGenerator);
		// 双击事件
		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					CostResponse costResponse = (CostResponse) event.getItemId();
					ContractCost contractCost = contractCostService.findById(costResponse.getCostId());
					BrowseContractCostWindow browseContractCostWindow = context.getBean(BrowseContractCostWindow.class);
					browseContractCostWindow.initBrowseData(contractCost);
					browseContractCostWindow.setWidth("1500");
					UI.getCurrent().addWindow(browseContractCostWindow);
				}
			}
		});

		table.setFilterDecorator(new CostDecorator());

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				CostResponse costResponse = (CostResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// 浏览
				Button browseBtn = new Button("Browse");
				browseBtn.addStyleName("link erp-txt-blue");
				operationLayout.addComponent(browseBtn);
				browseBtn.addClickListener(e -> {
					ContractCost contractCost = contractCostService.findById(costResponse.getCostId());
					if (contractCost.getCostType().getItemGroup().getId() == ItemConstants.GROUP_COMODITY_COST_TYPE) {
						ComodityCostWindows browseContractCostWindow = context.getBean(ComodityCostWindows.class);
						browseContractCostWindow.initData(contractCost);
						UI.getCurrent().addWindow(browseContractCostWindow);
					} else if (contractCost.getCostType().getItemGroup()
							.getId() == ItemConstants.GROUP_OTHER_COST_TYPE) {
						BrowseContractCostWindow browseContractCostWindow = context
								.getBean(BrowseContractCostWindow.class);
						browseContractCostWindow.initBrowseData(contractCost);
						browseContractCostWindow.setWidth("1000px");
						UI.getCurrent().addWindow(browseContractCostWindow);
					}
				});

				if (costResponse.getStatusName().equals("Unconfirm")) {
					ConfirmButton editButton = new ConfirmButton(StringConstants.Confirm,
							StringConstants.CONFIRM_CONFIRM);
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						ContractCost cc = new ContractCost();
						cc.setId(costResponse.getCostId());

						Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
						ContractCost cost = contractCostService.findById(costResponse.getCostId());
						cost.setStatus(item);
						contractCostService.save(cost);
						refresh(item);

					});
				}

				if (costResponse.getStatusName().equals("Draft")) {
					Button editButton = new Button("Edit");
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						ContractCost contractCost = contractCostService.findById(costResponse.getCostId());
						AddCostWindow addCostWindow = new AddCostWindow(context, costView);
						addCostWindow.initEditData(contractCost, null);
						addCostWindow.setWidth("1200");
						UI.getCurrent().addWindow(addCostWindow);
					});
				}
				// Query 历史流程查询
				if (costResponse.getStatusName().equals("Pending Approval")) {
					Button queryBtn = new Button("Query");
					operationLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener((e) -> {

						List<HistoricProcessInstance> contractHistoricProcessInstances = new ArrayList<>();
						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("CostConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Cost")
								// 数据主键
								.variableValueEquals("eventId", costResponse.getCostId().toString()).list());
						contractHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("ComodityCostConfirm")
								// 数据类型
								.variableValueEquals("eventType", "ComodityCost")
								// 数据主键
								.variableValueEquals("eventId", costResponse.getCostId().toString()).list());
						for (HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances) {
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}

					});
				}

				// 不是cancel状态的显示cancel按钮
				if (!costResponse.getStatusName().equals(StringConstants.Cancel)) {
					costCancel = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						String msg = "";

						ContractCost cc = new ContractCost();
						cc.setId(costResponse.getCostId());
						List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
								.findByContractCost(cc);
						if (!ObjectUtils.isEmpty(invoiceDetailList)) {
							StringBuffer sb = new StringBuffer();

							for (ContractInvoiceDetail detail : invoiceDetailList) {
								ContractInvoice contractInvoice = detail.getContractInvoice();

								if (contractInvoice.getInvoiceStatusId() != null && contractInvoice.getInvoiceStatusId()
										.getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
									continue;
								} else {
									sb.append(sb.toString().equals("") ? "" : ",")
											.append(contractInvoice.getInvoiceRef());
								}
							}

							if (!sb.toString().equals("")) {

								msg = "The Cost associated invoice(" + sb.toString()
										+ ") is not cancelled and can not be cancelled.";
							}
						}

						if (msg.equals("")) {
							Item item = itemService.findById(ItemConstants.ITEM_COST_CANCEL);
							ContractCost cost = contractCostService.findById(costResponse.getCostId());
							cost.setStatus(item);
							contractCostService.save(cost);

							List<Task> taskList = taskService.createTaskQuery()
									.processVariableValueEquals("eventType", "ComodityCost").processVariableValueEquals(
											"eventId", new Integer(costResponse.getCostId()).toString())
									.list();
							for (Task task : taskList) {
								runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
							}

							refresh(item);
						} else {
							NotificationUtil.error(msg);
							return;
						}
					});
				}

				return operationLayout;
			}

		});

		container = new BeanItemContainer<>(CostResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("statusName", StringConstants.Cost_status);
		table.setColumnHeader("costTypeName", StringConstants.Cost_Type);
		table.setColumnHeader("price", StringConstants.PRICE);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("qty", StringConstants.Qty);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("contractRef", StringConstants.Ctr_No);
		table.setColumnHeader("counterCompanyCode", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("applyDate", StringConstants.Apply_date);
		table.setColumnHeader("operationUserName", StringConstants.OPERATION_USER);
		table.setColumnHeader("paymentRoleName", StringConstants.Payment_Role);
		table.setColumnHeader("action", StringConstants.ACTION);

		pageSort();

		return table;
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
		tableExport.initData("Cost Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Cost_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Cost Report", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Cost_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	/**
	 * 修改状态后
	 * 
	 * @param status
	 */
	private void refresh(Item status) {

		for (MenuItem it : statusMenuBar.getItems()) {
			it.setChecked(false);
			if (status.getName().equals(it.getText())) {
				it.setChecked(true);
				costRequest.setStatus(status);
			}
		}

		updateData();
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		List<Item> costStatusList = itemService.findByGroup(ItemConstants.GROUP_COST_STATUS);
		for (Item item : costStatusList) {
			statusMenuBar.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}
		
		addCost = new Button(StringConstants.New_Cost);
		addCost.setIcon(FontAwesome.PLUS);
		addCost.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addCost);

		setCostRequest = new Button(StringConstants.Set_Condition);
		setCostRequest.setIcon(FontAwesome.SEARCH);
		setCostRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setCostRequest);
		
		return mainLayout;
	}

	// 根据状态搜索cost列表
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
			if (status == costRequest.getStatus()) {
				selectedItem.setChecked(false);
				costRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				costRequest.setStatus(status);
			}
			updateData();
		}
	}

	public ErpPagedFilterTable<IndexedContainer> getTable() {
		return table;
	}

	public void setTable(ErpPagedFilterTable<IndexedContainer> table) {
		this.table = table;
	}


}
