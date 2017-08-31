package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.util.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.ReportService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.Container;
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
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.CustomTable.ColumnGenerator;

@UIScope
@SpringView(name = ResourceView.RESOURCE_VIEW)
public class ResourceView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RESOURCE_VIEW = "ResourceView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;

	private PagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, Object> headerEndatas = new LinkedHashMap<String, Object>();
	
	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	/**
	 * 元素集合
	 */
	private List<Map<String, Object>> elementDatas = null;
	/**
	 * BUY对应SELL集合
	 */
	private List<Map<String, Object>> sellDatas = null;
	/**
	 * BUY对应PORT集合
	 */
	private List<Map<String, Object>> portDatas = null;

	private TableExport tableExport;
	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems = new ArrayList<String>();
	
	private IndexedContainer cont;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.Resource_Report_Query);

//		setLocale(new Locale("ENGLISH"));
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
		elementDatas = reportService.findMapObj(StringConstants.ELEMENT_Report_Query);
		sellDatas = reportService.findMapObj(StringConstants.RESOURCE_BUYTOSELL_Report_Query);
		portDatas = reportService.findMapObj(StringConstants.RESOURCE_PORT_Report_Query);
		tabsMap.put("COST_CONTER", String.class.getName());
		tabsMap.put("SCTRREF", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("COMGROUP", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("DWT", String.class.getName());
		tabsMap.put("ISSUE_DATE", Date.class.getName());
		tabsMap.put("SELL_Laycan_Date", String.class.getName());
		tabsMap.put("DISPORT", String.class.getName());
		tabsMap.put("SELLER", String.class.getName());
		tabsMap.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("BUY_PRICE_SHORT_FORM", String.class.getName());
		tabsMap.put("BUY_Adjustment_Unit_Price", String.class.getName());
		tabsMap.put("SELLER", String.class.getName());
		tabsMap.put("BUYER", String.class.getName());
		tabsMap.put("EXPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("SELL_PRICE_SHORT_FORM", String.class.getName());
		tabsMap.put("FE", BigDecimal.class.getName());
		tabsMap.put("SI", BigDecimal.class.getName());
		tabsMap.put("AL", BigDecimal.class.getName());
		tabsMap.put("P", BigDecimal.class.getName());
		tabsMap.put("S", BigDecimal.class.getName());
		tabsMap.put("H2O", BigDecimal.class.getName());
		
		headerEndatas.put("COST_CONTER", "Porfit Center");
		headerEndatas.put("BUYER", "Sell To");
		headerEndatas.put("SCTRREF", "Resource Ref.");
		headerEndatas.put("GRADE", "Resource Name");
		headerEndatas.put("COMGROUP", "Resource Group");
		headerEndatas.put("IMPORT_QTY", "Import Qty");
		headerEndatas.put("VESSEL_NAME", "Vessel Name");
		headerEndatas.put("DWT", "Vessel DWT");
		headerEndatas.put("DISPORT", "Disport");
		headerEndatas.put("ISSUE_DATE", "BL Date");
		headerEndatas.put("BUY_PRICE_SHORT_FORM", "Buy Price");
		headerEndatas.put("BUY_Adjustment_Unit_Price", "Buy Unit Price");
		headerEndatas.put("SELLER", "Buy From");
		headerEndatas.put("EXPORT_QTY", "Export Qty");
		headerEndatas.put("SELL_Laycan_Date", "Laycan");
		headerEndatas.put("SELL_PRICE_SHORT_FORM", "Sell Price");
		headerEndatas.put("FE", "FE");
		headerEndatas.put("SI", "SI");
		headerEndatas.put("AL", "AL");
		headerEndatas.put("P", "P");
		headerEndatas.put("S", "S");
		headerEndatas.put("H2O", "H2O");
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

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Resource_Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Resource_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		Container con = buildContainer();
		filterTable.setSizeFull();
		filterTable.addStyleName("erp-table erp-table-striped");
//		filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);
		filterTable.setColumnReorderingAllowed(true);
		filterTable.setColumnCollapsingAllowed(true);

		filterTable.setContainerDataSource(con);
				
		Iterator<?> iter = tabsMap.entrySet().iterator();
		while (iter.hasNext()) {
			Map.Entry entry = (Map.Entry) iter.next();
			Object key = entry.getKey();
			Object val = entry.getValue();
			
			if(headerEndatas.get(key.toString())!=null)
				filterTable.setColumnHeader(key.toString(), headerEndatas.get(key.toString()).toString());

		}
		//格式化ISSUE_DATE日期
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		filterTable.addGeneratedColumn("ISSUE_DATE", new ColumnGenerator() {
			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				
				Object d=cont.getContainerProperty(itemId, columnId).getValue();
				if(d!=null){
					Date elementData = (Date) d;
					return formatter.format(elementData);
				}else{
					return "";
				}
			}
		});
		
		return filterTable;
	}

	/**
	 * 处理页面数据部分
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private Container buildContainer() {
		cont = new IndexedContainer();
		// 列名List
		List<String> tabs = new ArrayList<String>();
		// 处理列名Map
		Iterator<?> iter = tabsMap.entrySet().iterator();
		while (iter.hasNext()) {
			Map.Entry entry = (Map.Entry) iter.next();
			Object key = entry.getKey();
			Object val = entry.getValue();
			// 给列名赋值
			try {
				cont.addContainerProperty(key.toString(), Class.forName(val.toString()), null);
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
			tabs.add(key.toString());
		}
		List<Object> tempMap=new ArrayList<Object>();
		if (datas != null && datas.size() > 0) {
			int i = 0;
			for (Map<String, Object> dMap : datas) {
				// 遍历元素数据
				for (Map<String, Object> eMap : elementDatas) {
					if (dMap.get("ID").equals(eMap.get("ID"))) {
						dMap.putAll(eMap);
						//removeList(elementDatas, eMap);
						break;
					}
				}
				// 遍历BUYTOSELL数据
				for (Map<String, Object> eMap : sellDatas) {
					if (dMap.get("ID").equals(eMap.get("s_cpidTocsid"))) {
						if(tempMap.contains(dMap.get("ID"))){
							dMap.put("IMPORT_QTY", null);
						}
						dMap.putAll(eMap);
						removeList(sellDatas, eMap);
						tempMap.add(dMap.get("ID"));
						break;
					}
				}
				// 遍历PORT数据
				for (Map<String, Object> eMap : portDatas) {
					if (dMap.get("ID").equals(eMap.get("PORT_ID"))) {
						dMap.putAll(eMap);
						removeList(portDatas, eMap);
						break;
					}
				}
				cont.addItem(i);
				if (tabs != null && tabs.size() > 0) {
					for (String cp : tabs) {
						if (dMap.get(cp) != null) {
							if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof Double
									|| dMap.get(cp) instanceof BigDecimal) {
								cont.getContainerProperty(i, cp).setValue(new BigDecimal(dMap.get(cp).toString()));
							} else if (dMap.get(cp) instanceof Timestamp) {
								java.sql.Date d = new java.sql.Date(((Timestamp) dMap.get(cp)).getTime());
								cont.getContainerProperty(i, cp).setValue(d);
							} else if (dMap.get(cp) instanceof Date) {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
							} else {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
							}
							if("SCTRREF".equals(cp)){
								this.filterItems.add(dMap.get(cp).toString());
							}
						}
					}
				}
				i++;
			}
		}
		return cont;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Resource Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RESOURCE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

	/**
	 * remove List中的元素
	 * 
	 * @param list
	 * @param target
	 */
	public static void removeList(List<Map<String, Object>> list, Map<String, Object> target) {
		for (int i = list.size() - 1; i >= 0; i--) {
			Map<String, Object> item = list.get(i);
			if (target.equals(item)) {
				list.remove(item);
			}
		}
	}
}
