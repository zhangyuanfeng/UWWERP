package com.bpt.ui.view.finance.LC.search;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ItemService;
import com.bpt.service.LCSearchService;
import com.bpt.service.LCService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.LC.EditLCWindow;
import com.bpt.ui.view.finance.LC.LCFinanceRefresh;
import com.bpt.ui.view.finance.LC.LCFinanceView;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.ui.view.physical.Contract.LC.LCDecorator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.EnumUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.MenuBar;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCSearch extends CustomComponent implements LCFinanceRefresh {

	private BeanItemContainer<LCPendingUpdateResponse> container;

	private LCPendingUpdateRequest lcPendingUpdateRequest = new LCPendingUpdateRequest();

	@Autowired
	private LCSearchService lcSearchService;

	@Autowired
	private ApplicationContext context;

	@Autowired
	private TaskService taskService;

	@Autowired
	private ItemService itemService;

	@Autowired
	private LCService lcService;

	@Autowired
	private EnumUtil eu;

	private MenuBar statusMenuBar;

	private EditLCWindow editLCWindow;

	private ErpPagedFilterTable<IndexedContainer> table;

	private String imported;

	private TableExport tableExport;

	private final Logger logger = LoggerFactory.getLogger(LCSearch.class);

	public LCSearch(LCFinanceView lcFinanceView, String imported) {
		this.imported = imported;
		lcPendingUpdateRequest.setImported(imported);
	}

	public LCPendingUpdateRequest getLCPendingUpdateRequest() {
		return lcPendingUpdateRequest;
	}

	@PostConstruct
	private void init() {
		initUI();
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

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {

		table = context.getBean(ErpPagedFilterTable.class,
				"53022d2a-896b-11e7-8868-005056be5fdf");

		table.setSizeFull();
		table.setFilterBarVisible(true);

		table.setFilterDecorator(new LCDecorator());
		container = new BeanItemContainer<>(LCPendingUpdateResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.Vessel_Name);
		table.setColumnHeader("blQty", StringConstants.BL_Qty);
		table.setColumnHeader("lcDate", StringConstants.LC_Date);
		if (imported.equals("Import")) {
			table.setColumnHeader("beneficiary", StringConstants.Beneficiary);
		} else {
			table.setColumnHeader("beneficiary", StringConstants.Applicant);
		}
		// table.setColumnHeader("imported", StringConstants.Import_Export);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("issuingBank", StringConstants.Issuing_Bank);
		table.setColumnHeader("advisingBank", StringConstants.Advising_Bank);
		table.setColumnHeader("lcAmount", StringConstants.LC_Amount);
		table.setColumnHeader("lcTol", StringConstants.LC_Tolerance);
		table.setColumnHeader("lcMaxAmount", StringConstants.LC_Amount_Tolerance);
		table.setColumnHeader("lcSettled", StringConstants.Settled_Amount);
		table.setColumnHeader("lcCurrency", StringConstants.LC_Currency);
		table.setColumnHeader("lcType", StringConstants.LC_Type);
		table.setColumnHeader("expiryDate", StringConstants.Expiry_Date);
		table.setColumnHeader("operator", StringConstants.Operater);
		table.setColumnHeader("createTime", StringConstants.Create_Time);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LCPendingUpdateResponse elementData = (LCPendingUpdateResponse) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();
				// 浏览按钮
				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponents(BrowseBtn);
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e -> {
					BrowseLCWindow browseLCWindow = new BrowseLCWindow(context);
					Letterofcredit lc = lcService.findById(elementData.getLcId());
					browseLCWindow.initBrowseData(lc);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				// 编辑按钮
				Button EditBtn = new Button(StringConstants.EDIT);
				horLayout.addComponents(EditBtn);
				EditBtn.addStyleName("link");
				EditBtn.addClickListener(e -> {
					editLCWindow = new EditLCWindow(context, LCSearch.this);
					Letterofcredit lc = lcService.findById(elementData.getLcId());
					editLCWindow.initEditLCData(lc);
					editLCWindow.setWidth("1200");
					UI.getCurrent().addWindow(editLCWindow);
				});

				String status = elementData.getStatusName();
				if(status.equalsIgnoreCase("Issued")||status.equalsIgnoreCase("Expired")) {
					// 编辑按钮
					ConfirmButton CompleteBtn = new ConfirmButton(StringConstants.Complete,"Are sure all the balance of this LC can be completed?");
					horLayout.addComponents(CompleteBtn);
					CompleteBtn.addStyleName("link");
					CompleteBtn.addClickListener(e -> {
						Letterofcredit lc = lcService.findById(elementData.getLcId());
						lc.setStatus(ItemEnum.getInstance().LC_BANK_COMPLETED.getItem());
						lcService.save(lc);
						refreshData(lcPendingUpdateRequest.getStatus());
					});
				}
				
				return horLayout;
			}

		});

		table.setVisibleColumns("lcRef", "resourceRef","vesselName", "blQty", "lcDate", "beneficiary", "statusName", "issuingBank","advisingBank",
				"lcAmount","lcTol","lcMaxAmount", "lcSettled", "lcCurrency", "lcType", "expiryDate", "operator", "createTime", "action");

		return table;
	}

	private CssLayout buildMenuBar() {

		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		List<Item> statusList = new ArrayList<>();
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Pending_Approval));
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Approved));
		statusList.add(itemService.findById(ItemConstants.ITEM_LC_Submited));
		statusList.add(itemService.findById(eu.getId(LCStatus.amend)));
		statusList.add(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
		statusList.add(itemService.findById(eu.getId(LCStatus.AmendReject)));
		statusList.add(itemService.findById(eu.getId(LCStatus.recived)));
		statusList.add(itemService.findById(eu.getId(LCStatus.issued)));
		statusList.add(itemService.findById(eu.getId(LCStatus.Expired)));
		statusList.add(itemService.findById(eu.getId(LCStatus.completed)));
		
		for (Item lcStatus : statusList) {
			statusMenuBar.addItem(lcStatus.getName(), new SearchCommand(lcStatus)).setCheckable(true);
		}

		return mainLayout;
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

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "LC_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	class SearchCommand implements Command {

		private Item item;

		public SearchCommand(Item item) {
			this.item = item;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}

			if (lcPendingUpdateRequest.getStatus() != null
					&& item.getId() == lcPendingUpdateRequest.getStatus().getId()) {
				// 取消选中的状态

				selectedItem.setChecked(false);
				lcPendingUpdateRequest.setStatus(null);
			} else {
				// 按特定状态查询
				selectedItem.setChecked(true);
				lcPendingUpdateRequest.setStatus(item);
			}
			refreshData(lcPendingUpdateRequest.getStatus());
		}
	}

	private void refreshData(Item it) {

		container.removeAllItems();
		// logger.debug("Item:" + it);
		if (it == null) {

			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Pending_Approval));
			List<LCPendingUpdateResponse> lclist = lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest);
			for (LCPendingUpdateResponse pendingLc : lclist) {
				List<Task> taskList = taskService.createTaskQuery().taskDefinitionKeyLike("Update%")
						.processVariableValueEquals("eventType", "LC")
						.processVariableValueEquals("eventId", new Integer(pendingLc.getLcId()).toString()).list();
				if (taskList.size() > 0) {
					container.addBean(pendingLc);
				}
			}

			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Approved));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Submited));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.issued)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
			
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.amend)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
			
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.AmendReject)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.recived)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
			
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.Expired)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.completed)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
			
			lcPendingUpdateRequest.setStatus(null);

			logger.debug("Container:" + container.size());
		} else if (it.getId() == ItemConstants.ITEM_LC_Pending_Approval) {

			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Pending_Approval));
			List<LCPendingUpdateResponse> lclist = lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest);
			for (LCPendingUpdateResponse pendingLc : lclist) {
				List<Task> taskList = taskService.createTaskQuery().taskDefinitionKeyLike("Update%")
						.processVariableValueEquals("eventType", "LC")
						.processVariableValueEquals("eventId", new Integer(pendingLc.getLcId()).toString()).list();
				if (taskList.size() > 0) {
					container.addBean(pendingLc);
				}
			}
		} else if (it.getId() == ItemConstants.ITEM_LC_Approved) {
			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Approved));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == ItemConstants.ITEM_LC_Submited) {
			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Submited));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.issued)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.issued)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.AmendSubmit)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.amend)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.amend)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.AmendReject)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.AmendReject)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.recived)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.recived)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else if (it.getId() == eu.getId(LCStatus.Expired)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.Expired)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		}else if (it.getId() == eu.getId(LCStatus.completed)) {
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.completed)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		} else {
			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Approved));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(ItemConstants.ITEM_LC_Submited));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.issued)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.AmendSubmit)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));

			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.recived)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
			
			lcPendingUpdateRequest.setStatus(itemService.findById(eu.getId(LCStatus.Expired)));
			container.addAll(lcSearchService.findLcPendingUpdateBysql(lcPendingUpdateRequest));
		}

		// order by create time desc
		container.sort(new Object[] { "createTime" }, new boolean[] { false });
	}

	@Override
	public void refresh() {
		refreshData(lcPendingUpdateRequest.getStatus());
	}

}
