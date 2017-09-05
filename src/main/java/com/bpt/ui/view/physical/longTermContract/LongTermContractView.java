package com.bpt.ui.view.physical.longTermContract;

import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.ContractStatus;
import com.bpt.entity.LongTermContract;
import com.bpt.service.ContractStatusService;
import com.bpt.service.LongTermContractSearchService;
import com.bpt.service.LongTermContractService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.longTermContract.detail.LongTermContractAddView;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractRequest;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractResponse;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractSearch;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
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

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LongTermContractView.LONGTERMCONTRACT_VIEW)
public class LongTermContractView extends CustomComponent implements BaseView {

	public final static String LONGTERMCONTRACT_VIEW = "longTermContractView";

	private ApplicationContext context;
	private BeanItemContainer<LongTermContractResponse> container;

	private MenuBar status;
	private Button searchBtn;
	private Button addLongTermContract;

	private LongTermContractService longTermContractService;
	private LongTermContractSearchService longTermContractSearchService;
	private ContractStatusService contractStatusService;

	private PagedFilterTable<IndexedContainer> table;
	private TableExport tableExport;

	private LongTermContractRequest longTermContractRequest = new LongTermContractRequest();

	public LongTermContractView(@Autowired ApplicationContext context) {
		this.context = context;

		longTermContractService = context.getBean(LongTermContractService.class);
		longTermContractSearchService = context.getBean(LongTermContractSearchService.class);
		contractStatusService = context.getBean(ContractStatusService.class);

		// longTermContractRequest.setOperator(getCurrentUser());

		initUI();
		initEvent();
	}

	public void initUI() {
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
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		VerticalLayout table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private VerticalLayout buildTable() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable();
		mainLayout.addComponent(pagedFilterTable);
		return mainLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		table = new PagedFilterTable<IndexedContainer>();
		table.setSizeFull();
		table.setFilterBarVisible(true);
		table.addStyleName("erp-table erp-table-striped");

		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					LongTermContractResponse contractRespond = (LongTermContractResponse) event.getItemId();
					UI.getCurrent().getNavigator().navigateTo(LongTermContractDetail.LONGTERMCONTRACT_DETAIL);
					LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(longTermContractService.findById(contractRespond.getLongTermContractId()));
				}
			}
		});

		table.setSelectable(true);
		table.setImmediate(true);
		table.setMultiSelect(true);

		table.setRowHeaderMode(RowHeaderMode.INDEX);
		table.setColumnReorderingAllowed(true);
		table.setColumnCollapsingAllowed(true);

		List<LongTermContractResponse> responseList = longTermContractSearchService
				.findLongTermContractBySql(longTermContractRequest);

		container = new BeanItemContainer<LongTermContractResponse>(LongTermContractResponse.class);
		container.addAll(responseList);

		table.setContainerDataSource(container);

		table.setColumnHeader("ltContractRef", StringConstants.LongTermContract_ref);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("counterparty", StringConstants.LongTermContract_Counterparty);
		table.setColumnHeader("brokerCompany", StringConstants.LongTermContract_broker);
		table.setColumnHeader("regardAsCompany", StringConstants.LongTermContract_regardAs);
		table.setColumnHeader("counterpartyRef", StringConstants.COUNTERPARY_REF);
		table.setColumnHeader("traderUser", StringConstants.Trader);
		table.setColumnHeader("intBu", StringConstants.Int_BU);
		table.setColumnHeader("quantity", StringConstants.QUANTITY);
		table.setColumnHeader("quantityUnit", StringConstants.Unit);
		table.setColumnHeader("contractDate", StringConstants.LongTermContract_Date);
		table.setColumnHeader("contractExpiredDate", StringConstants.LongTermContractExpired_Date);
		table.setColumnHeader("operatorUser", StringConstants.OPERATION_USER);
		table.setColumnHeader("contractCreateDate", StringConstants.LongTermContract_Date);
		
		table.addGeneratedColumn("ltContractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LongTermContractResponse contractRespond = (LongTermContractResponse) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getLtContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(LongTermContractDetail.LONGTERMCONTRACT_DETAIL);
					LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(longTermContractService.findById(contractRespond.getLongTermContractId()));
				});

				return btnLayout;
			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("contractCreateDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LongTermContractResponse contractRespond = (LongTermContractResponse) itemId;
				if (contractRespond.getContractCreateDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getContractCreateDate()));
			}
		});

		table.addGeneratedColumn("contractDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LongTermContractResponse contractRespond = (LongTermContractResponse) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getContractDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getContractDate()));
			}
		});

		table.addGeneratedColumn("contractExpiredDate", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				LongTermContractResponse contractRespond = (LongTermContractResponse) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (contractRespond.getContractExpiredDate() == null)
					return new Label();
				else
					return new Label(sdf.format(contractRespond.getContractExpiredDate()));
			}
		});

		table.setVisibleColumns("ltContractRef", "statusName", "counterparty", "brokerCompany", "regardAsCompany",
				"counterpartyRef", "traderUser", "intBu", "quantity", "quantityUnit", "contractDate",
				"contractExpiredDate", "operatorUser", "contractCreateDate");

		return table;
	}

	public MessageBox buildDeleteOfferMessageBox(LongTermContractResponse longTermContractResponse) {
		// Offer删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e -> {
			box.close();
			// 删除
			deleteLongTermContract(longTermContractResponse);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	public void deleteLongTermContract(LongTermContractResponse longTermContractResponse) {

		if (longTermContractResponse.getLongTermContractId() != null) {
			LongTermContract contract = longTermContractService
					.findById(longTermContractResponse.getLongTermContractId());

			longTermContractService.delete(contract);
		}

		refresh();
	}

	public void initEvent() {
		addLongTermContract.addClickListener(e -> {
			UI.getCurrent().getNavigator().navigateTo(LongTermContractAddView.LONGTERMCONTRACT_ADD);
		});

		searchBtn.addClickListener(e -> {
			LongTermContractSearch Window = context.getBean(LongTermContractSearch.class);
			Window.setWidth("1000px");
			Window.initData(longTermContractRequest);
			UI.getCurrent().addWindow(Window);
		});
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public void refresh() {
		container.removeAllItems();
		container.addAll(longTermContractSearchService.findLongTermContractBySql(longTermContractRequest));
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Long Term");
		for (ContractStatus contractStatus : contractStatusList) {
			status.addItem(contractStatus.getStatusName().replace("Long Term", "").trim(), new SearchCommand(contractStatus)).setCheckable(true);
		}

		// 按钮
		addLongTermContract = new Button(StringConstants.New_LongTermContract);
		addLongTermContract.setIcon(FontAwesome.PLUS);
		addLongTermContract.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addLongTermContract);

		searchBtn = new Button(StringConstants.Set_Condition);
		searchBtn.setIcon(FontAwesome.SEARCH);
		searchBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(searchBtn);

		return mainLayout;
	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : status.getItems()) {
				item.setChecked(false);
			}
			if (contractStatus.equals(longTermContractRequest.getStatus())) {
				selectedItem.setChecked(false);
				longTermContractRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				longTermContractRequest.setStatus(contractStatus);
			}

			refresh();
		}

	}

	public void updateData(ContractStatus contractStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText().equals(contractStatus.getStatusName().replace("Long Term", "").trim())) {
				selectedItem = item;
			}
			item.setChecked(false);
		}
		
		if (contractStatus == null || contractStatus.getId().equals(longTermContractRequest.getStatus().getId())) {
			selectedItem.setChecked(false);
			longTermContractRequest.setStatus(null);
		} else {
			selectedItem.setChecked(true);
			longTermContractRequest.setStatus(contractStatus);
		}
		
		container.removeAllItems();
		container.addAll(longTermContractSearchService.findLongTermContractBySql(longTermContractRequest));
	}

	public void search(LongTermContractRequest longTermContractRequest) {
		this.longTermContractRequest = longTermContractRequest;
		refresh();
	}

	@Override
	public String getPathName() {
		return "Long Term Contract Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return LONGTERMCONTRACT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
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
		tableExport.initData("LTC Report", table);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "LTC_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("LTC Report", table);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "LTC_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
}
