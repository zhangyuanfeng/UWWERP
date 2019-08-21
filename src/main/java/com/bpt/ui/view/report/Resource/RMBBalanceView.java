package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.SettlementExport.SettlementExportFilterGenerator;
import com.bpt.ui.view.report.SettlementExport.SettlementExportView;
import com.bpt.ui.view.report.elementvalue.ElementValueWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = RMBBalanceView.RMB_BALANCE_VIEW)
public class RMBBalanceView extends ResourceView implements BaseView {
	private static final long serialVersionUID = 1L;
	public final static String RMB_BALANCE_VIEW = "RMBBalanceView";
	
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	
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
	
	private ErpIndexedContainer container;
	
	@PostConstruct
	public void RMBBalanceView() {
		// 查询处理数据
		ProcessingData(StringConstants.RMBBalanceQuery);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();
		
		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.setSpacing(true);
		actionLayout.addStyleName("erp-pull-right");
		mainLayout.addComponent(actionLayout);
		
		Button refreshBtn = new Button(StringConstants.Refresh);
		actionLayout.addComponent(refreshBtn);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e->{
			container.removeAllItems();
			datas = reportService.findMapObj(StringConstants.RMBBalanceQuery);
			container.addAll(datas);
			pagedFilterTable.refreshRowCache();
		});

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
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		
		tabsMap.put("cn_name", String.class.getName());
		tabsMap.put("qp_month", String.class.getName());
		tabsMap.put("AVG_IMPORT", BigDecimal.class.getName());
		tabsMap.put("MAX_IMPORT", BigDecimal.class.getName());
		tabsMap.put("MIN_IMPORT", BigDecimal.class.getName());
		tabsMap.put("BAL", BigDecimal.class.getName());
		tabsMap.put("SELL", BigDecimal.class.getName());
		tabsMap.put("AVG_SELL", BigDecimal.class.getName());

		headerEndatas.put("cn_name", "货种");
		headerEndatas.put("qp_month", "QP月份");
		headerEndatas.put("AVG_IMPORT", "加权成本");
		headerEndatas.put("MAX_IMPORT", "最高成本");
		headerEndatas.put("MIN_IMPORT", "最低成本");
		headerEndatas.put("BAL", "剩余货量");
		headerEndatas.put("SELL", "已售货量");
		headerEndatas.put("AVG_SELL", "已售货量平均价格");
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
		tableExport.initData("RMB Balance Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "RMB Balance Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("RMB Balance Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "RMB Balance Report.xlsx"));
			downloader.extend(exportBT);
		});
		
		return ActionLayout;
	}
	
	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"9c0765b4-4478-23e7-8868-005056be5fdf");
		filterTable.setSizeFull();

		SettlementExportFilterGenerator settlementExportFilterGenerator = new SettlementExportFilterGenerator();
		settlementExportFilterGenerator.setSelectFilterColumns("cn_name","qp_month");
		filterTable.setFilterGenerator(settlementExportFilterGenerator);
		filterTable.setFilterBarVisible(true);

		for(Entry<String, String> entry:  headerEndatas.entrySet()){
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
	
		container.addAll(datas);
		return filterTable;
	}


	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "RMB Balance Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RMB_BALANCE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
