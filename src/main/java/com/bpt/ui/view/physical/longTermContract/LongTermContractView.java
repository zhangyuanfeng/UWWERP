package com.bpt.ui.view.physical.longTermContract;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.ContractStatus;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.ContractStatusService;
import com.bpt.service.LongTermContractSearchService;
import com.bpt.service.LongTermContractService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.longTermContract.detail.LongTermContractAddView;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractRequest;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractResponse;
import com.bpt.ui.view.physical.longTermContract.search.LongTermContractSearch;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LongTermContractView.LONGTERMCONTRACT_VIEW)
public class LongTermContractView extends ExtendedBaseView {

	public final static String LONGTERMCONTRACT_VIEW = "longTermContractView";
	@Autowired
	private ApplicationContext context;
	private BeanItemContainer<LongTermContractResponse> container;

	private MenuBar status;
	private Button searchBtn;
	private Button addLongTermContract;
	@Autowired
	private LongTermContractService longTermContractService;
	@Autowired
	private LongTermContractSearchService longTermContractSearchService;
	@Autowired
	private ContractStatusService contractStatusService;

	private ErpPagedFilterTable<IndexedContainer> table;
	private TableExport tableExport;

	private LongTermContractRequest longTermContractRequest = new LongTermContractRequest();
	private MainMenu mainMenu;
	
	@PostConstruct
	private void initView() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		longTermContractRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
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


		// 数据表
		table = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> table = context.getBean(ErpPagedFilterTable.class, "27a1a241-8976-11e7-8868-005056be5fdf");
		table.setSizeFull();
		table.setFilterBarVisible(true);
		// 可以继承来扩展
		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("ltContractRef");
		table.setFilterGenerator(erpFilterGenerator);
		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					LongTermContractResponse contractRespond = (LongTermContractResponse) event.getItemId();
					UI.getCurrent().getNavigator().navigateTo(LongTermContractDetail.LONGTERMCONTRACT_DETAIL);
					LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator()
							.getCurrentView();
					view.initData(longTermContractService.findById(contractRespond.getLongTermContractId()));
				}
			}
		});

		container = new BeanItemContainer<LongTermContractResponse>(LongTermContractResponse.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("ltContractRef", StringConstants.LongTermContract_ref);
		table.setColumnHeader("role", StringConstants.Contract_Role);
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
		table.setColumnHeader("contractCreateDate", StringConstants.LongTermContractCreate_Date);
		table.setColumnHeader("additionalRemarks", StringConstants.Additional_Remarks);

		table.addGeneratedColumn("ltContractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				LongTermContractResponse contractRespond = (LongTermContractResponse) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getLtContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(LongTermContractDetail.LONGTERMCONTRACT_DETAIL);
					LongTermContractDetail view = (LongTermContractDetail) UI.getCurrent().getNavigator()
							.getCurrentView();
					view.initData(longTermContractService.findById(contractRespond.getLongTermContractId()));
				});

				return btnLayout;
			}
		});

		table.setVisibleColumns("ltContractRef","role", "statusName", "counterparty", "brokerCompany", "regardAsCompany",
				"counterpartyRef", "traderUser", "intBu", "quantity", "quantityUnit", "contractDate",
				"contractExpiredDate", "operatorUser", "contractCreateDate", "additionalRemarks");

		return table;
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
		if (isAccessible()) {
			refresh();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	public void refresh() {
		container.removeAllItems();
		longTermContractRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());	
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
			status.addItem(contractStatus.getStatusName().replace("Long Term", "").trim(),
					new SearchCommand(contractStatus)).setCheckable(true);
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

		if (contractStatus == null ||longTermContractRequest.getStatus()==null|| contractStatus.getId().equals(longTermContractRequest.getStatus().getId())) {
			selectedItem.setChecked(false);
			longTermContractRequest.setStatus(null);
		} else {
			selectedItem.setChecked(true);
			longTermContractRequest.setStatus(contractStatus);
		}

		refresh();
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
