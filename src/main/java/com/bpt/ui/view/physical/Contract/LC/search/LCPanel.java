package com.bpt.ui.view.physical.Contract.LC.search;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.component.NumberLabel;
import com.bpt.ui.view.physical.Contract.LC.AddLCWindow;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.ui.view.physical.Contract.LC.IssueLCWindow;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.physical.Contract.LC.LCView;
import com.bpt.ui.view.physical.Contract.LC.lcamend.LCAmendWindow;
import com.bpt.util.EnumUtil;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.EnumUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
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
public class LCPanel extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCService lcService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private HistoryService historyService;
	@Autowired
	private EnumUtil eu;
	private BeanItemContainer<LCResponse> container;

	private LCRequest lcRequest = new LCRequest();
	private Button setLCRequest;
	private Button addLC;
	private LCView lcView;
	private MenuBar statusMenuBar;
	private TableExport tableExport;
	private Item lcRole;

	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems;

	private ErpPagedFilterTable<IndexedContainer> table;

	public LCPanel(Item lcRole, LCView lcView) {
		this.lcRole = lcRole;
		this.lcView = lcView;
	}

	public LCRequest getLcRequest() {
		return lcRequest;
	}

	public void updateData() {
		List<LCResponse> lcResponses = lcService.findLCBySql(lcRequest);
		table.setFilterGenerator(lcFG(lcResponses));

		container.removeAllItems();
		container.addAll(lcResponses);

		table.setPageLength(StringConstants.PAGE_LENGTH);
		table.setContainerDataSource(container);
		pageSort();
	}

	public void pageSort() {

		table.setVisibleColumns("lxStatus", "resourceRef", "contractRef", "vesselMovement", "latestLCIssueDate", "lcNo",
				"lcDate", "beneficiary", "counterCompanyCode", "commodity", "settlementTimes", "price", "quantity",
				"amount", "issuingBank", "expiryDate", "dueDate", "documentsPresentationDate", "finaceOperater",
				"group", "keyinDate", "updateDate", "action");

	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initEvent() {
		setLCRequest.addClickListener(e -> {
			Window window = context.getBean(LCRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
		addLC.addClickListener(e -> {
			AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
			addLCWindow.initDate(null);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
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

		mainLayout.addComponent(buildActionLayout());
	}

	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = context.getBean(ErpPagedFilterTable.class, LCResponse.class);
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);
		table.setFilterDecorator(new LCDecorator());

		table.addGeneratedColumn("resourceRef", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				String resourceRef = lc.getResourceRef();
				Matcher m = Pattern.compile("\\/").matcher(resourceRef);
				return new Label(m.replaceAll("\\/ "));
			}
		});

		table.addGeneratedColumn("vesselMovement", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				String[] arr = lc.getVesselMovement().split("\\/");
				StringBuffer vesselMovement = new StringBuffer();
				if (arr.length > 0) {
					Set<String> set = new HashSet<>();
					for (int i = 0; i < arr.length; i++) {
						if (!set.contains(arr[i])) {
							vesselMovement.append(vesselMovement.length() == 0 ? "" : "/ ").append(arr[i]);
						}
					}
				}
				return new Label(vesselMovement.toString());
			}
		});

		table.addGeneratedColumn("latestLCIssueDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				String latestLCIssueDate = lc.getLatestLCIssueDate();
				String txt = "";
				if (!StringUtils.isTrimEmpty(latestLCIssueDate) && latestLCIssueDate.length() > 2) {
					String preName = latestLCIssueDate.substring(0, 2);
					String lastName = latestLCIssueDate.substring(2, latestLCIssueDate.length());

					if (preName.equals("LD")) {
						txt = lastName + " days after B/L Issue Date";
					} else if (preName.equals("CD")) {
						txt = lastName + " days after Contract Date";
					} else if (preName.equals("DD")) {
						txt = "Determine the date " + lastName;
					} else if (preName.equals("BD")) {
						txt = lastName + " days before Laycan Start";
					} else if (preName.equals("SD")) {
						txt = lastName + " days after Vessel Pass SG";
					} else if (preName.equals("DC")) {
						txt = lastName + " days after Custom Declaration";
					}
				}
				return new Label(txt);
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("lcDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				if (lc.getLcDate() != null) {
					return new Label(sdf.format(lc.getLcDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				return new NumberLabel(lc.getPrice());

			}
		});

		table.addGeneratedColumn("quantity", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				return new NumberLabel(lc.getQuantity());

			}
		});

		table.addGeneratedColumn("amount", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				return new NumberLabel(lc.getAmount());

			}
		});

		table.addGeneratedColumn("keyinDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				if (lc.getKeyinDate() != null) {
					return new Label(sdf.format(lc.getKeyinDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("updateDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				if (lc.getKeyinDate() != null) {
					return new Label(sdf.format(lc.getUpdateDate()));
				} else {
					return new Label();
				}
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LCResponse lc = (LCResponse) itemId;
				Letterofcredit elementData = lcService.findById(lc.getLcId());

				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				if (elementData.getStatus() != null) {
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_DRAFT
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_Rejected
							|| elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
						Button EditBtn = new Button(StringConstants.EDIT);
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link erp-txt-blue");
						EditBtn.addClickListener(e -> {
							AddLCWindow addLCWindow = new AddLCWindow(context, lcView);
							addLCWindow.initEditLCData(elementData, null);
							addLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(addLCWindow);
						});
					}

					// Query 历史流程审批
					if (elementData.getStatus().getName().equals("Pending Approval")) {
						Button queryBtn = new Button("Query");
						horLayout.addComponent(queryBtn);
						queryBtn.addStyleName("link erp-txt-blue");
						queryBtn.addClickListener((e) -> {
							List<HistoricProcessInstance> lcHistoricProcessInstances = historyService
									.createHistoricProcessInstanceQuery()
									// 流程定义名称
									.processDefinitionKey("LCConfirm")
									// 数据类型
									.variableValueEquals("eventType", "LC")
									// 数据主键
									.variableValueEquals("eventId", lc.getLcId().toString()).list();

							for (HistoricProcessInstance historicProcessInstance : lcHistoricProcessInstances) {
								Window window = context.getBean(LogWindow.class, historicProcessInstance);
								UI.getCurrent().addWindow(window);
							}

						});
					}

					if (elementData.getStatus().getId() == ItemConstants.ITEM_Bank_Issued) {
						Button amendBtn = new Button(StringConstants.Amend);
						amendBtn.addStyleName("link erp-txt-blue");
						horLayout.addComponents(amendBtn);
						if (elementData.getStatus() != null) {
							if (elementData.getStatus().getName().startsWith("Issued"))
								amendBtn.setVisible(true);
							else
								amendBtn.setVisible(false);
						} else
							amendBtn.setVisible(false);
						amendBtn.addClickListener(e -> {
							LCAmendWindow window = context.getBean(LCAmendWindow.class, lcView);
							window.initEditLCData(elementData, null);
							UI.getCurrent().addWindow(window);
						});
					}
					if (elementData.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
						Button EditBtn = new Button(StringConstants.Request_Issue);
						horLayout.addComponents(EditBtn);
						EditBtn.addStyleName("link erp-txt-blue");
						EditBtn.addClickListener(e -> {
							IssueLCWindow issueLCWindow = new IssueLCWindow(context, lcView);
							issueLCWindow.initBrowseData(elementData);
							issueLCWindow.setWidth("1200");
							UI.getCurrent().addWindow(issueLCWindow);
						});
					}
				}
				return horLayout;
			}
		});

		container = new BeanItemContainer<>(LCResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("lxStatus", StringConstants.STATUS);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCEE);

		table.setColumnHeader("vesselMovement", StringConstants.Vessel_Movement);
		table.setColumnHeader("latestLCIssueDate", StringConstants.LATEST_LC_ISSUE_DATE);

		table.setColumnHeader("lcNo", StringConstants.LC_No);
		table.setColumnHeader("lcDate", StringConstants.LC_Date);
		if (lcRole.getId() == ItemConstants.ITEM_LC_IMPORT) {
			table.setColumnHeader("beneficiary", StringConstants.Beneficiary);
			table.setColumnHeader("counterCompanyCode", StringConstants.COUNTER_PARTY);
		} else {
			table.setColumnHeader("counterCompanyCode", StringConstants.Beneficiary);
			table.setColumnHeader("beneficiary", StringConstants.COUNTER_PARTY);
		}
		table.setColumnHeader("commodity", StringConstants.COMMODITY);
		table.setColumnHeader("settlementTimes", StringConstants.Settlement_Times);
		table.setColumnHeader("price", StringConstants.LC_Price);
		table.setColumnHeader("quantity", StringConstants.LC_Quantity);
		table.setColumnHeader("amount", StringConstants.LC_Amount);
		table.setColumnHeader("issuingBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("expiryDate", StringConstants.Expiry_Date);
		table.setColumnHeader("dueDate", StringConstants.Due_Date);
		table.setColumnHeader("documentsPresentationDate", StringConstants.Documents_presentation_date);
		table.setColumnHeader("finaceOperater", StringConstants.FinanceOperater);
		table.setColumnHeader("group", StringConstants.Group);
		table.setColumnHeader("keyinDate", StringConstants.Keyin_Date);
		table.setColumnHeader("updateDate", StringConstants.Update_Date);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setColumnWidth("vesselMovement", 230);

		pageSort();

		table.setVisibleColumns("lxStatus", "resourceRef", "contractRef", "vesselMovement", "latestLCIssueDate", "lcNo",
				"lcDate", "beneficiary", "counterCompanyCode", "commodity", "settlementTimes", "price", "quantity",
				"amount", "issuingBank", "expiryDate", "dueDate", "documentsPresentationDate", "finaceOperater",
				"group", "keyinDate", "updateDate", "action");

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
		tableExport.initData("LC Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "LC_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("LC Report", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "LC_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		if (lcRole != null) {
			if (lcRole.getId() == ItemConstants.ITEM_LC_IMPORT) {
				lcRequest.setLcstatus("Import");
				List<Item> statusList = new ArrayList<>();
				statusList.add(itemService.findById(eu.getId(LCStatus.Draft)));
				statusList.add(itemService.findById(eu.getId(LCStatus.pendingApproval)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Approval)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Rejected)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Submit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.bankReject)));
				statusList.add(itemService.findById(eu.getId(LCStatus.issued)));
				statusList.add(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Expired)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Cancel)));
				for (Item lcStatus : statusList) {
					statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
				}
			}
			if (lcRole.getId() == ItemConstants.ITEM_LC_EXPORT) {
				lcRequest.setLcstatus("Export");
				List<Item> statusList = new ArrayList<>();
				statusList.add(itemService.findById(eu.getId(LCStatus.Draft)));
				statusList.add(itemService.findById(eu.getId(LCStatus.recived)));
				statusList.add(itemService.findById(eu.getId(LCStatus.issued)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Submit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Expired)));
				statusList.add(itemService.findById(eu.getId(LCStatus.Cancel)));

				for (Item lcStatus : statusList) {
					statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
				}
			}
		}
		lcRequest.setLcRole(lcRole);
		addLC = new Button(StringConstants.New_LC);
		addLC.setIcon(FontAwesome.PLUS);
		addLC.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addLC);

		setLCRequest = new Button(StringConstants.Set_Condition);
		setLCRequest.setIcon(FontAwesome.SEARCH);
		setLCRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setLCRequest);
		return mainLayout;

	}

	// 根据状态搜索lc列表
	class SearchCommand implements Command {
		private Item lcStatus;

		public SearchCommand(Item lcStatus) {
			this.lcStatus = lcStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}
			if (lcStatus == lcRequest.getStatus()) {
				selectedItem.setChecked(false);
				lcRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				lcRequest.setStatus(lcStatus);
			}
			updateData();
		}

	}

	// 设置过滤器
	public LCFilterGenerator lcFG(List<LCResponse> respondLCList) {
		LCFilterGenerator lfg = new LCFilterGenerator();
		filterItems = new ArrayList<String>();
		for (LCResponse contract : respondLCList) {
			if (contract.getContractRef() != null && !"".equals(contract.getContractRef())) {
				filterItems.add(contract.getContractRef());
			}
		}
		lfg.setFilterItems(filterItems);
		return lfg;
	}
}
