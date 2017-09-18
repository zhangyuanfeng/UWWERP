package com.bpt.ui.view.report.SettlementExport;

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
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.util.IndexedContainer;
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
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;

@UIScope
@SpringView(name = SettlementExportView.Settlement_Export_VIEW)
public class SettlementExportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String Settlement_Export_VIEW = "Settlement Report-Export";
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


	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.Settlement_EXPORT);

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
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		tabsMap.put("Crt_No.", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("Invoice_Party", String.class.getName());
		tabsMap.put("Commodity_CN", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("BL_Date", Date.class.getName());
		tabsMap.put("BL_Qty", BigDecimal.class.getName());
		tabsMap.put("Qty(DMT)", BigDecimal.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("Outstanding", BigDecimal.class.getName());
		tabsMap.put("Pro_Value", BigDecimal.class.getName());
		tabsMap.put("Pro_Value_Status", String.class.getName());
		tabsMap.put("Adj_Value", BigDecimal.class.getName());
		tabsMap.put("Adj_Value_Status", String.class.getName());
		tabsMap.put("Final_Value", BigDecimal.class.getName());
		tabsMap.put("Final_Value_Status", String.class.getName());
		tabsMap.put("Commodity_Cost", String.class.getName());
		tabsMap.put("CommCost_Item", String.class.getName());
		tabsMap.put("Uninvoiced_CommCost", BigDecimal.class.getName());
		tabsMap.put("Uninvoiced_CommCost_Item", String.class.getName());
		tabsMap.put("Other_Cost_Value", String.class.getName());
		tabsMap.put("OtherCost_Item", String.class.getName());
		tabsMap.put("Uninvoiced_Cost", BigDecimal.class.getName());
		tabsMap.put("Uninvoiced_Cost_Item", String.class.getName());

		headerEndatas.put("Crt_No.", "Crt No.");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Crt_Party", "Crt Party");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("Commodity_CN", "Commodity CN");
		headerEndatas.put("Commodity", "Commodity");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("BL_Qty", "BL Qty");
		headerEndatas.put("Qty(DMT)","Qty(DMT)");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("Outstanding", "Outstanding");
		headerEndatas.put("Pro_Value", "Pro Value");
		headerEndatas.put("Pro_Value_Status", "Pro Value Status");
		headerEndatas.put("Adj_Value", "Adj Value");
		headerEndatas.put("Adj_Value_Status", "Adj Value Status");
		headerEndatas.put("Final_Value", "Final Value");
		headerEndatas.put("Final_Value_Status", "Final Value Status");
		headerEndatas.put("Commodity_Cost", "Commodity Cost");
		headerEndatas.put("CommCost_Item", "CommCost Item");
		headerEndatas.put("Uninvoiced_CommCost", "Uninvoiced CommCost");
		headerEndatas.put("Uninvoiced_CommCost_Item", "Uninvoiced CommCost Item");
		headerEndatas.put("Other_Cost_Value", "Other Cost Value");
		headerEndatas.put("OtherCost_Item", "OtherCost Item");
		headerEndatas.put("Uninvoiced_Cost", "Uninvoiced Cost");
		headerEndatas.put("Uninvoiced_Cost_Item", "Uninvoiced Cost Item");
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
		tableExport.initData("Resource Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Settlement Report-Export.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "Settlement Report-Export.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"9c0765b4-8978-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();

		SettlementExportFilterGenerator settlementExportFilterGenerator = new SettlementExportFilterGenerator();
		settlementExportFilterGenerator.setSelectFilterColumns("Crt_No.", "Res_No.","Commodity_CN","Commodity");
		filterTable.setFilterGenerator(settlementExportFilterGenerator);
		filterTable.setFilterBarVisible(true);

		for(Entry<String, String> entry:  headerEndatas.entrySet()){
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		
		// 格式化ISSUE_DATE日期
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		filterTable.addGeneratedColumn("BL_Date", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {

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


	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Settlement Report-Export";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return Settlement_Export_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
