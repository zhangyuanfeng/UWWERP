package com.bpt.ui.view.report.CostExport;

import java.math.BigDecimal;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.service.ContractService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = FinalCostView.Final_Cost_VIEW)
public class FinalCostView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String Final_Cost_VIEW = "FinalCostView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;

	private ErpIndexedContainer container;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.FinalCostREport);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());
	

		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");


		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			updateData();
			pagedFilterTable.refreshRowCache();
			pagedFilterTable.refreshFilter();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		datas = reportService.findMapObj(fileName);
		tabsMap.put("BU_SE", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Contract_Type", String.class.getName());
		tabsMap.put("Regard_As", String.class.getName());
		tabsMap.put("Invoice_Party", String.class.getName());
		tabsMap.put("Profit_Center", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("BL_Date", Date.class.getName());
		tabsMap.put("qp_start_time", Date.class.getName());
		tabsMap.put("qp_end_time", Date.class.getName());
		tabsMap.put("PIC", String.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("proMode", String.class.getName());
		tabsMap.put("pa_Inv", BigDecimal.class.getName());
		tabsMap.put("pa_Inv_Status", String.class.getName());
		tabsMap.put("paMode", String.class.getName());
		tabsMap.put("final_Inv", BigDecimal.class.getName());
		tabsMap.put("final_Inv_Status", String.class.getName());
		tabsMap.put("finalMode", String.class.getName());
		tabsMap.put("payment_due_date", Date.class.getName());
		tabsMap.put("pendingDate", BigDecimal.class.getName());
		tabsMap.put("fd_Inv", BigDecimal.class.getName());
		tabsMap.put("fd_Inv_Status", String.class.getName());
		tabsMap.put("laytime_Inv", BigDecimal.class.getName());
		tabsMap.put("laytime_Inv_Status", String.class.getName());
		tabsMap.put("OTHERCOST", BigDecimal.class.getName());
		tabsMap.put("other_Inv_Status", String.class.getName());

		headerEndatas.put("BU_SE", "BU_SE");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Contract_Type", "Contract_Type");
		headerEndatas.put("Profit_Center", "Profit Center");
		headerEndatas.put("Regard_As", "Regard As");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("PIC", "PIC");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("qp_start_time", "QP Start Date");
		headerEndatas.put("qp_end_time", "QP End Date");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("proMode", "Pro PaymentMode");
		headerEndatas.put("pa_Inv", "PA Inv");
		headerEndatas.put("pa_Inv_Status", "PA Status");
		headerEndatas.put("paMode", "PA PaymentMode");
		headerEndatas.put("final_Inv", "Final Inv");
		headerEndatas.put("final_Inv_Status", "Final Status");
		headerEndatas.put("finalMode", "Final PaymentMode");
		headerEndatas.put("payment_due_date", "FI Due Date");
		headerEndatas.put("pendingDate", "FI Pending Days");
		headerEndatas.put("fd_Inv", "FD");
		headerEndatas.put("fd_Inv_Status", "FD Status");
		headerEndatas.put("laytime_Inv", "LAYTIME");
		headerEndatas.put("laytime_Inv_Status", "LAYTIME Status");
		headerEndatas.put("OTHERCOST", "OTHERCOST");
		headerEndatas.put("other_Inv_Status", "Other Cost Status");
	}

	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	@SuppressWarnings({ "serial" })
	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Final Cost Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Final Cost Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Final Cost Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Final Cost Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"14593299-b4b5-11e7-9a79-0894ef04d72b");
		filterTable.setSizeFull();

		ErpFilterGenerator settlementImportFilterGenerator = new ErpFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("Res_No.","Profit_Center","Regard_As",
				"Invoice_Party", "pa_Inv_Status","fd_Inv_Status","Contract_Type",
				"fd_Inv_Status","laytime_Inv_Status","other_Inv_Status");
		settlementImportFilterGenerator.setCalFilterColumns("pa_Inv", "final_Inv", "fd_Inv",
				"laytime_Inv", "OTHERCOST");
		filterTable.setFilterGenerator(settlementImportFilterGenerator);
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		// 格式化ISSUE_DATE日期
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		filterTable.addGeneratedColumn("BL_Date", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Object d = container.getContainerProperty(itemId, columnId).getValue();
				if (d != null) {
					Date elementData = (Date) d;
					return formatter.format(elementData);
				} else {
					return "";
				}
			}
		});
		container.addAll(datas);
		return filterTable;
	}
	

	public void updateData() {
		datas = reportService.findMapObj(StringConstants.FinalCostREport);
		container.removeAllItems();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Final Cost Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return Final_Cost_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
