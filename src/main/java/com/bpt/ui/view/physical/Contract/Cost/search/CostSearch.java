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

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.CostSearchService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.BrowseContractCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Cost.CostDecorator;
import com.bpt.ui.view.physical.Contract.Cost.CostView;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.server.FontAwesome;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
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
	private Button costCancel;
	private ErpPagedFilterTable<IndexedContainer> table;
	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems;

	private CostRequest costRequest = new CostRequest();

	public CostSearch(Item costRole, CostView costView) {
		costRequest.setCostRole(costRole);
		this.costView = costView;
	}

	public CostRequest getCostRequest() {
		return costRequest;
	}

	public void updateData() {
		List<CostResponse> costResponses = costSearchService.findCostBySql(costRequest);
		table.setFilterGenerator(costFG(costResponses));
		container.removeAllItems();
		container.addAll(costResponses);
		table.setPageLength(StringConstants.PAGE_LENGTH);
		table.setContainerDataSource(container);
		pageSort();
	}
	public void pageSort() {
		table.setVisibleColumns("statusName", "costTypeName", "price", "amount", "resourceRef",
				"vesselName", "dischargePort", "contractRef", "counterCompanyCode", "applyDate", "operationUserName",
				"paymentRoleName", "action");
	}

	@PostConstruct
	private void init() {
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
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		table = buildPagedFilterTable();
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

	}

	// 可过滤表格
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new ErpPagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");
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

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);

		table.setFilterDecorator(new CostDecorator());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("applyDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				CostResponse costResponse = (CostResponse) itemId;
				if (costResponse.getApplyDate() != null) {
					return new Label(sdf.format(costResponse.getApplyDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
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
						UI.getCurrent().addWindow(browseContractCostWindow);
					}
				});

				if (costResponse.getStatusName().equals("Unconfirm")) {
					Button editButton = new Button("confirm");
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Confirm this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								String msg = "";

								ContractCost cc = new ContractCost();
								cc.setId(costResponse.getCostId());

									Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
									ContractCost cost = contractCostService.findById(costResponse.getCostId());
									cost.setStatus(item);
									contractCostService.save(cost);
									refresh(item);
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);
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
				//Query 历史流程查询
				if(costResponse.getStatusName().equals("Pending Approval")){
					Button queryBtn = new Button("Query");
					operationLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener((e)->{
						
						List<HistoricProcessInstance> contractHistoricProcessInstances = new ArrayList<>();
						contractHistoricProcessInstances.addAll(
								historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("CostConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Cost")
								// 数据主键
								.variableValueEquals("eventId", costResponse.getCostId().toString()).list());
						contractHistoricProcessInstances.addAll(
								historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("ComodityCostConfirm")
								// 数据类型
								.variableValueEquals("eventType", "ComodityCost")
								// 数据主键
								.variableValueEquals("eventId", costResponse.getCostId().toString()).list());
						for(HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances){
							Window window = context.getBean(LogWindow.class, historicProcessInstance);
							UI.getCurrent().addWindow(window);
						}
						
					});
				}

				// 不是cancel状态的显示cancel按钮
				if (!costResponse.getStatusName().equals(StringConstants.Cancel)) {
					costCancel = new Button(StringConstants.Cancel);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Cancel this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								String msg = "";

								ContractCost cc = new ContractCost();
								cc.setId(costResponse.getCostId());
								List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
										.findByContractCost(cc);
								if (!ObjectUtils.isEmpty(invoiceDetailList)) {
									StringBuffer sb = new StringBuffer();

									for (ContractInvoiceDetail detail : invoiceDetailList) {
										ContractInvoice contractInvoice = detail.getContractInvoice();

										if (contractInvoice.getInvoiceStatusId() != null && contractInvoice
												.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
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
											.processVariableValueEquals("eventType", "ComodityCost")
											.processVariableValueEquals("eventId",
													new Integer(costResponse.getCostId()).toString())
											.list();
									for (Task task : taskList) {
										runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
									}

									refresh(item);
								} else {
									NotificationUtil.error(msg);
									return;
								}
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);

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
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.NAMEA_OF_VESSEL);
		table.setColumnHeader("dischargePort", StringConstants.BL_DISCHARGE_PORT);
		table.setColumnHeader("contractRef", StringConstants.Ctr_No);
		table.setColumnHeader("counterCompanyCode", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("applyDate", StringConstants.Apply_date);
		table.setColumnHeader("operationUserName", StringConstants.OPERATION_USER);
		table.setColumnHeader("paymentRoleName", StringConstants.Payment_Role);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序和字段
		pageSort();

		return table;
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

		List<CostResponse> costResponses = costSearchService.findCostBySql(costRequest);
		container.removeAllItems();
		container.addAll(costResponses);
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
	
	//设置过滤器
	public CostFilterGenerator costFG(List<CostResponse> respondCostList){
		CostFilterGenerator cfg=new CostFilterGenerator();
		filterItems=new ArrayList<String>();
		for(CostResponse contract:respondCostList){
			if(contract.getContractRef()!=null&&!"".equals(contract.getContractRef())){
				filterItems.add(contract.getContractRef());
			}
		}
		cfg.setFilterItems(filterItems);
		return cfg;
	}

}
