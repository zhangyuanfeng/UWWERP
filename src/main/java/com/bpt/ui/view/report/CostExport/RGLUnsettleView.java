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
@SpringView(name = RGLUnsettleView.RGLUnsettleVIEW)
public class RGLUnsettleView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RGLUnsettleVIEW = "RGLUnsettleVIEW";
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
		ProcessingData(StringConstants.RGLUnsettleREport);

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
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("issue_weight", BigDecimal.class.getName());
		tabsMap.put("Qty(DMT)", BigDecimal.class.getName());
		tabsMap.put("qp_start_time", Date.class.getName());
		tabsMap.put("qp_end_time", Date.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("Pro_Price", BigDecimal.class.getName());
		tabsMap.put("MTD_Price", BigDecimal.class.getName());
		tabsMap.put("Final_Price", BigDecimal.class.getName());
		tabsMap.put("Est_Final", BigDecimal.class.getName());
		tabsMap.put("finalStatus", String.class.getName());
		tabsMap.put("paAmount", BigDecimal.class.getName());
		tabsMap.put("paStatus", String.class.getName());

		headerEndatas.put("Res_No.", "资源号");
		headerEndatas.put("Crt_Party", "下家");
		headerEndatas.put("Vesl", "船名");
		headerEndatas.put("issue_weight", "WMT");
		headerEndatas.put("Qty(DMT)", "DMT");
		headerEndatas.put("qp_start_time", "QP Start Date");
		headerEndatas.put("qp_end_time", "QP End Date");
		headerEndatas.put("Price", "价格");
		headerEndatas.put("Pro_Price", "首款价格");
		headerEndatas.put("MTD_Price", "MTD价格");
		headerEndatas.put("Final_Price", "预估尾款价格");
		headerEndatas.put("Est_Final", "预估尾款发票金额");
		headerEndatas.put("finalStatus", "尾款发票状态");
		headerEndatas.put("paAmount", "二次发票金额");
		headerEndatas.put("paStatus", "二次发票状态");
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
		tableExport.initData("RGL UnSettle Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "RGL UnSettle Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("RGL UnSettle Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "RGL UnSettle Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"24593299-a4b5-3314-9a79-0894ef04d72b");
		filterTable.setSizeFull();

		ErpFilterGenerator settlementImportFilterGenerator = new ErpFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("Crt_Party");
		
		settlementImportFilterGenerator.setSelectFilterColumns();
		filterTable.setFilterGenerator(settlementImportFilterGenerator);
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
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
		return "RGL UnSettle Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RGLUnsettleVIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
