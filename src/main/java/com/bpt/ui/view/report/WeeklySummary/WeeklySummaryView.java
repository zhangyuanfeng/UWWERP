package com.bpt.ui.view.report.WeeklySummary;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.ErpPagedFilterTablesExport;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.export.TablesExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.themes.Reindeer;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = WeeklySummaryView.WEEKLY_SUMMARY_VIEW)
public class WeeklySummaryView extends CustomComponent implements BaseView {
	public final static String WEEKLY_SUMMARY_VIEW = "WeeklySummaryView";

	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTableBuy;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTableSell;

	private Map<String, Object> tabsBuy = new LinkedHashMap<String, Object>();
	private Map<String, Object> tabsSell = new LinkedHashMap<String, Object>();

	/**
	 * Buy数据集合
	 */
	private List<Map<String, Object>> datasBuy = null;
	/**
	 * Sell数据集合
	 */
	private List<Map<String, Object>> datasSell = null;

	private ErpPagedFilterTablesExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingDataBuy(StringConstants.WEEKLY_SUMMARY_BUY_Query);
		ProcessingDataSell(StringConstants.WEEKLY_SUMMARY_SELL_Query);
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		final TabSheet ts = new TabSheet();
		ts.setStyleName(Reindeer.TABSHEET_MINIMAL);
		ts.setSizeFull();
		mainLayout.addComponent(ts);
		mainLayout.setExpandRatio(ts, 1);

		ts.addTab(buildPagedTableTab(datasBuy, tabsBuy, "Buy"), "WeeklySummaryBuy Report");
		ts.addTab(buildPagedTableTab(datasSell, tabsSell, "Sell"), "WeeklySummarySell Report");

		mainLayout.addComponent(buildActionLayout());

		// setContent(mainLayout);
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理Buy数据
	 */
	private void ProcessingDataBuy(String fileName) {
		// 获取所需数据
		datasBuy = reportService.findMapObj(fileName);
		// 处理数据 获得所有列名
		tabsBuy.put("RESOURCE_REF", String.class.getName());
		tabsBuy.put("SELLER", String.class.getName());
		tabsBuy.put("CONTRACT_TYPE", String.class.getName());
		tabsBuy.put("CONTRACT_DATE", Date.class.getName());
		tabsBuy.put("VESSEL_NAME", String.class.getName());
		tabsBuy.put("GRADE", String.class.getName());
		tabsBuy.put("PRICE_SHORT_FORM", String.class.getName());
		tabsBuy.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsBuy.put("CONTRACT_MAN", String.class.getName());
	}

	/**
	 * 查询和处理Sell数据
	 */
	private void ProcessingDataSell(String fileName) {
		// 获取所需数据
		datasSell = reportService.findMapObj(fileName);
		// 处理数据 获得所有列名
		tabsSell.put("RESOURCE_REF", String.class.getName());
		tabsSell.put("BUYER", String.class.getName());
		tabsSell.put("CONTRACT_DATE", Date.class.getName());
		tabsSell.put("VESSEL_NAME", String.class.getName());
		tabsSell.put("GRADE", String.class.getName());
		tabsSell.put("PRICE_SHORT_FORM", String.class.getName());
		tabsSell.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsSell.put("CONTRACT_MAN", String.class.getName());
	}

	/**
	 * 分页
	 * 
	 * @return
	 */
	private Component buildPagedTableTab(List<Map<String, Object>> datas, Map<String, Object> tabs, String type) {
		/* Create FilterTable */
		String tableCode = "";
		if (!type.equals("Sell"))
			tableCode = "7baf4942-8977-11e7-8868-005056be5fdf";
		else
			tableCode = "7f3dc91d-8977-11e7-8868-005056be5fdf";

		ErpPagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable(datas, tabs, tableCode);
		if (!type.equals("Sell"))
			pagedFilterTableBuy = pagedFilterTable;
		else
			pagedFilterTableSell = pagedFilterTable;

		final VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		// 取消最下面的Show Filters
		// mainLayout.addComponent(buildButtons(pagedFilterTable));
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

		List<String> tableNames = new ArrayList<>();
		tableNames.add("WeeklySummaryBuy Report");
		tableNames.add("WeeklySummarySell Report");

		List<ErpPagedFilterTable<IndexedContainer>> pagedFilterTables = new ArrayList<>();
		pagedFilterTables.add(pagedFilterTableBuy);
		pagedFilterTables.add(pagedFilterTableSell);

		tableExport = context.getBean(ErpPagedFilterTablesExport.class);

		tableExport.initData(tableNames, pagedFilterTables);
		

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "WeeklySummary_Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTableBuy.addValueChangeListener(e -> {
			
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			List<String> names = new ArrayList<>();
			tableNames.add("WeeklySummaryBuy Report");
			tableNames.add("WeeklySummarySell Report");

			List<ErpPagedFilterTable<IndexedContainer>> tables = new ArrayList<>();
			tables.add(pagedFilterTableBuy);
			tables.add(pagedFilterTableSell);

			tableExport.clear();
			tableExport.initData(tableNames, pagedFilterTables);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "WeeklySummary_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTableSell.addValueChangeListener(e -> {
			
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			List<String> names = new ArrayList<>();
			tableNames.add("WeeklySummaryBuy Report");
			tableNames.add("WeeklySummarySell Report");

			List<ErpPagedFilterTable<IndexedContainer>> tables = new ArrayList<>();
			tables.add(pagedFilterTableBuy);
			tables.add(pagedFilterTableSell);

			tableExport.clear();
			tableExport.initData(tableNames, pagedFilterTables);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "WeeklySummary_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(List<Map<String, Object>> datas,
			Map<String, Object> tabsMap, String tableCode) {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class, tableCode);

		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("RESOURCE_REF");
		filterTable.setFilterGenerator(erpFilterGenerator);

		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		container.addAll(datas);

		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "WeeklySummary Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return WEEKLY_SUMMARY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
