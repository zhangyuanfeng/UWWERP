package com.bpt.ui.view.report.FMGRebate;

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
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = FMGRebateReportView.FMGRebateReportView)
public class FMGRebateReportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String FMGRebateReportView = "FMGRebateReportView";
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
		ProcessingData(StringConstants.FMGRebateQuery);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		datas = reportService.findMapObj(fileName);
		tabsMap.put("contractType", String.class.getName());
		tabsMap.put("commodity", String.class.getName());
		tabsMap.put("resourceRef", String.class.getName());
		tabsMap.put("ctrParty", String.class.getName());
		tabsMap.put("regardAs", String.class.getName());
		tabsMap.put("vesl", String.class.getName());
		tabsMap.put("blDate", Date.class.getName());
		tabsMap.put("blQty", BigDecimal.class.getName());
		tabsMap.put("dischargePort", String.class.getName());
		tabsMap.put("finalPrice", BigDecimal.class.getName());
		tabsMap.put("dwt", BigDecimal.class.getName());
		tabsMap.put("rebet", BigDecimal.class.getName());
		tabsMap.put("rebet1", BigDecimal.class.getName());

		headerEndatas.put("contractType", "Contract Type");
		headerEndatas.put("commodity", "Commodity");
		headerEndatas.put("resourceRef", "Res No.");
		headerEndatas.put("ctrParty", "Ctr Party");
		headerEndatas.put("commodity", "Commodity");
		headerEndatas.put("vesl", "Vesl");
		headerEndatas.put("blDate", "BL Date");
		headerEndatas.put("blQty", "BL Qty");
		headerEndatas.put("dwt", "Qty(DMT)");
		headerEndatas.put("dischargePort", "Discharge Port");
		headerEndatas.put("finalPrice", "Final Price");
		headerEndatas.put("rebet", "USD1 Rebate Amt");
		headerEndatas.put("rebet1", "1% Rebate Amt");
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
		tableExport.initData("FMG Rebate Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "FMG Rebate Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("FMG Rebate Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "FMG Rebate Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"c8d2af1e-0d42-11e8-9a79-08941f24d34b");
		filterTable.setSizeFull();

		ErpFilterGenerator settlementImportFilterGenerator = new ErpFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("contractType", "commodity");
		filterTable.setFilterGenerator(settlementImportFilterGenerator);
		
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);

		// 为所有BigDecimal类型的列添加平均值
		for (Entry<String, Object> entry : tabsMap.entrySet()) {
			if (entry.getKey().equalsIgnoreCase("finalPrice"))
				filterTable.addColumnOperation(entry.getKey(), false, false, true, false);
		}
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		container.addAll(datas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "FMG Rebate Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return FMGRebateReportView;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
