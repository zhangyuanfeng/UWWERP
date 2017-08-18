package com.bpt.ui.view.report.InvoiceExport;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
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
@SpringView(name = InvoiceImportView.InvoiceImport_VIEW)
public class InvoiceImportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String InvoiceImport_VIEW = "Invoice Report-Import View";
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

	private TableExport tableExport;
	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems = new ArrayList<String>();
	
	private IndexedContainer cont;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.INVOICE_IMPORT);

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
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("Inv_No.", String.class.getName());
		tabsMap.put("Inv_Type", String.class.getName());
		tabsMap.put("Inv_Date", Date.class.getName());
		tabsMap.put("Status", String.class.getName());
		tabsMap.put("Inv_Value", BigDecimal.class.getName());
		tabsMap.put("Settled_Value", BigDecimal.class.getName());
		tabsMap.put("Settled_Date", String.class.getName());
		tabsMap.put("Outstanding", BigDecimal.class.getName());
		
		headerEndatas.put("Crt_No.", "Crt No.");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Crt_Party", "Crt Party");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("Commodity_CN", "Commodity CN");
		headerEndatas.put("Commodity", "Commodity");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("BL_Qty", "BL Qty");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("Inv_No.", "Inv No.");
		headerEndatas.put("Inv_Type", "Inv Type");
		headerEndatas.put("Inv_Date", "Inv Date");
		headerEndatas.put("Status", "Status");
		headerEndatas.put("Inv_Value", "Inv Value");
		headerEndatas.put("Settled_Value", "Settled Value");
		headerEndatas.put("Settled_Date", "Settled Date");
		headerEndatas.put("Outstanding", "Outstanding");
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

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Invoice Report-Import.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Invoice Report-Import.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		Container con = buildContainer();
		filterTable.setSizeFull();
		filterTable.addStyleName("erp-table erp-table-striped");
		InvoiceImportFilterGenerator rfg = new InvoiceImportFilterGenerator();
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
		filterTable.addGeneratedColumn("BL_Date", new ColumnGenerator() {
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
		filterTable.addGeneratedColumn("Inv_Date", new ColumnGenerator() {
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
							if("Res_No.".equals(cp)){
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
		return "Invoice Report-Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return InvoiceImport_VIEW;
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
