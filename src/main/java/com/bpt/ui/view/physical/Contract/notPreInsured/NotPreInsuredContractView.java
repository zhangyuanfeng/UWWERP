package com.bpt.ui.view.physical.Contract.notPreInsured;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractCopyWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRequest;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.SearchContractWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.amend.AmendContractEditWindow;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = NotPreInsuredContractView.NOT_PRE_INSURED_CONTRACT_VIEW)
// public class ContractView extends CustomComponent implements BaseView {
public class NotPreInsuredContractView extends ExtendedBaseView {
	public final static String NOT_PRE_INSURED_CONTRACT_VIEW = "notPreInsuredContract";

	private BeanItemContainer<ContractRespond> container;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private com.bpt.service.ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractresourcePriceService contractresourcePriceService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;
	@Autowired
	private HistoryService historyService;

	private MenuBar status;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractRequest contractRequest;
	private ContractRespond contractRespond = new ContractRespond();

	private Button searchBtn;
	private Button addContractBtn;

	private TableExport tableExport;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private MainMenu mainMenu;
	
	@PostConstruct
	private void initView() {
		contractRespond.setCurrentUserId(getCurrentUser().getId());
		mainMenu = (MainMenu) UI.getCurrent().getData();
		init();
		initEvent();
	}

	public void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);

		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	public void initEvent() {
		// 搜索按钮点击事件
		searchBtn.addClickListener(e -> {
			SearchContractWindow window = context.getBean(SearchContractWindow.class);
			window.initData(contractRespond);
			UI.getCurrent().addWindow(window);
		});
/*		// 新增合同按妞点击事件
		addContractBtn.addClickListener((e) -> {
			UI.getCurrent().getNavigator().navigateTo(ContractDetailAddView.CONTRACT_ADD);
		});
*/	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"92622997-46e5-4d92-89ce-f4ffd450b2df");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					ContractRespond contractRespond = (ContractRespond) event.getItemId();

					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));

				}

			}
		});

		filterTable.setFilterDecorator(new PaymentDecorator());
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();

		contractFilterGenerator.setSelectFilterColumns("profitCenter", "commodity", "commodityNameCn");

		filterTable.setFilterGenerator(contractFilterGenerator);

		container = new BeanItemContainer<ContractRespond>(ContractRespond.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		filterTable.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		filterTable.setColumnHeader("statusName", StringConstants.Contract_Status);
		filterTable.setColumnHeader("statusId", StringConstants.Contract_Status_id);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("roleName", StringConstants.Contract_Role);
		filterTable.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		filterTable.setColumnHeader("regardAs", StringConstants.Regard_as_Counterpart);
		filterTable.setColumnHeader("broker", StringConstants.BROKER);
		filterTable.setColumnHeader("contractType", StringConstants.Contract_Type);
		filterTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		filterTable.setColumnHeader("commodityNameCn", StringConstants.Commodity_CN);
		filterTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		filterTable.setColumnHeader("laycan", StringConstants.LAYCAN);
		filterTable.setColumnHeader("price", StringConstants.PRICE);
		filterTable.setColumnHeader("lastLC", StringConstants.LATEST_LC_DATE);
		filterTable.setColumnHeader("updateTime", StringConstants.UPDATE_TIME);
		filterTable.setColumnHeader("createDate", StringConstants.CREATE_DATE);
		filterTable.setColumnHeader("contractDate", StringConstants.Contract_Date);
		filterTable.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("updateDate", StringConstants.update_time);
		filterTable.setColumnHeader("teamName", StringConstants.TEAM_NAME);
		filterTable.setColumnHeader("rmbSales", StringConstants.RMB_SALES);
		filterTable.setColumnHeader("action", StringConstants.ACTION);

		filterTable.addGeneratedColumn("shipName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				String shipName = contractRespond.getShipName();
				if (shipName == null || shipName.isEmpty())
					return null;

				StringBuffer buffer = new StringBuffer();

				String[] ships = shipName.split("/");
				for (int i = 0; i < ships.length; i++) {
					String ship = ships[i];
					String[] shipInfo = ship.split("#");
					if (ship.contains("#")){
						if(shipInfo[1].equals("1")) {
							buffer.append("<font style=\"color:red;\">");
							buffer.append(shipInfo[0]);
							buffer.append("</font>");
						}else{
							buffer.append(shipInfo[0]);
						}
					} else {
						buffer.append(shipInfo[0]);
					}

					if (i < (ships.length - 1)) {
						buffer.append("/");
					}
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
				});

				return btnLayout;
			}
		});

		filterTable.addGeneratedColumn("lastLC", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Contract contract = contractService.findById(contractRespond.getContractId());
				String paymentDueDatevalue = contract.getPaymentDueDate();
				if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
					return new Label("Unfilled", ContentMode.HTML);
				else {
					String preName = paymentDueDatevalue.substring(0, 2);
					String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();
					String txt = "";
					/*
					 * if (preName.equals("LD")) { txt = lastName + " days after B/L Issue Date"; }
					 * else if (preName.equals("CD")) { txt = lastName +
					 * " days after Contract Date"; } else if (preName.equals("DD")) { txt =
					 * "Determine the date " + lastName; } else if (preName.equals("BD")) { txt =
					 * lastName + " days before Laycan Start"; } else if (preName.equals("SD")) {
					 * txt = lastName + " days after Vessel Pass SG"; } else if
					 * (preName.equals("DC")) { txt = lastName + " days after Custom Declaration"; }
					 */
					if (preName.startsWith("LD")) {
						// after B/L Issue，取最早提单事件日期后几天

						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndEventIdOrderByEventTime(contract, eventType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("CD")) {
						// after Contract，取合同签订日期后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(contract.getContractDate());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = format.format(lastTime.getTime());
							}
						} else {
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(contract.getContractDate());
							lastTime.add(Calendar.DAY_OF_YEAR, 0);
							txt = format.format(lastTime.getTime());
						}
					} else if (preName.startsWith("DD")) {
						// Determine the date，取准确日期
						txt = lastName;

					} else if (preName.startsWith("BD")) {
						// days before Laycan Start
						Integer lastDay = 0;
						if (!lastName.equals("")) {
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0 && contractRespond.getLaycanFromDate()!=null) {
								Calendar date = Calendar.getInstance();
								date.setTime(contractRespond.getLaycanFromDate());
								date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
								txt = format.format(date.getTime());
							}
						} else  if(contractRespond.getLaycanFromDate()!=null){
							Calendar date = Calendar.getInstance();
							date.setTime(contractRespond.getLaycanFromDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
							txt = format.format(date.getTime());
						}
					} else if (preName.startsWith("VN")) {
						// after B/L Issue，取最早提单事件日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = format.format(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("SD")) {
						// after Vessel Pass SG，取经过新加坡的船移动事件后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("DC")) {
						// after Custom Declaration，取报关事件后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndEventIdOrderByEventTime(contract, eventType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {

							Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}

						}
					}
					return new Label(txt, ContentMode.HTML);
				}
			}
		});

		filterTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();

				if (contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractConfirmed
						|| contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractSigned
						|| contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractFulfill) {

					Button AmendBtn = new Button("Amend");
					horLayout.addComponent(AmendBtn);
					AmendBtn.addStyleName("link erp-txt-blue");
					AmendBtn.addClickListener(e -> {
						AmendContractEditWindow window = context.getBean(AmendContractEditWindow.class);

						Contract contract = contractService.findById(contractRespond.getContractId());
						window.initData(contract);
						window.setWidth("1200px");
						UI.getCurrent().addWindow(window);
					});

				}
				/* 复制合同 */
				Button copyBtn = new Button(StringConstants.COPY);
				horLayout.addComponent(copyBtn);
				copyBtn.addStyleName("link erp-txt-blue");
				copyBtn.addClickListener(e -> {
					Window window = context.getBean(ContractCopyWindow.class, contractRespond);
					UI.getCurrent().addWindow(window);
				});

				// Query 查询历史审批流程
				if (contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractPosted) {
					Button queryBtn = new Button("Query");
					horLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener((e) -> {
						List<HistoricProcessInstance> contractHistoricProcessInstances = historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("ContractConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Contract")
								// 数据主键
								.variableValueEquals("eventId", contractRespond.getContractId().toString()).list();

						List<HistoricProcessInstance> contractRGLHistoricProcessInstances = historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("RGLContractConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Contract")
								// 数据主键
								.variableValueEquals("eventId", contractRespond.getContractId().toString()).list();

						if (contractHistoricProcessInstances.size() > 0) {
							for (HistoricProcessInstance historicProcessInstance : contractHistoricProcessInstances) {
								Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
								UI.getCurrent().addWindow(window);
							}
						} else {
							for (HistoricProcessInstance historicProcessInstance : contractRGLHistoricProcessInstances) {
								Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
								UI.getCurrent().addWindow(window);
							}

						}

					});

				}

				/* 取消合同 */
				if (contractRespond.getStatusId() == ItemConstants.CONTRACT_STATUS_ContractFulfill) {

				}
				return horLayout;
			}
		});
		
		filterTable.setVisibleColumns("contractRef", "profitCenter", "statusName", "contractResourceRef", "regardAs",
				"roleName", "shipName", "counterParty", "broker", "contractType", "commodity", "commodityNameCn",
				"quantity", "laycan", "price", "lastLC", "createDate", "contractDate", "operationUser", "updateDate",
				"teamName", "rmbSales", "action");
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			refresh();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	public void refresh() {
		container.removeAllItems();
		contractRespond.setCompanyTeamId(mainMenu.getCompanyTeamId());		
		List<ContractRespond> respondOfferList = contractRequest.queryNotPreInsuredContract(contractRespond);
		container.addAll(respondOfferList);
	}
		

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		
		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Contract");
		for (ContractStatus contractStatus : contractStatusList) {
			String newName = contractStatus.getStatusName().substring(9);
			status.addItem(newName, new SearchCommand(contractStatus)).setCheckable(true);
		}
		
/*
		addContractBtn = new Button(StringConstants.ADD_CONTRACT);
		addContractBtn.setIcon(FontAwesome.PLUS);
		addContractBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addContractBtn);
*/
		searchBtn = new Button("Set Condition");
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData(contractStatus);
		}

	}

	@Override
	public String getPathName() {
		return "Not Pre-insured Contract Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return NOT_PRE_INSURED_CONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void updateData(ContractStatus contractStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText()!=null && contractStatus.getStatusName()!=null 
					&& (item.getText().equals(contractStatus.getStatusName().substring(9)) || StringUtils.equals(contractStatus.getStatusName(), "Not pre-insured"))) {
				selectedItem = item;
			}
			item.setChecked(false);
		}
		if (contractStatus == null || contractStatus.getStatusName().equals(contractRespond.getStatusName())) {
			selectedItem.setChecked(false);
			contractRespond.setStatusName(null);
		} else {
			selectedItem.setChecked(true);
			contractRespond.setStatusName(contractStatus.getStatusName());
		}
		refresh();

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
		tableExport.initData("Contract Report", pagedFilterTable);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Contract_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Contract Report", pagedFilterTable);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Contract_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	

	

}
