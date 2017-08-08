package com.bpt.ui.view.report.Inventory;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
import com.vaadin.data.Property.ReadOnlyException;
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
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.themes.Reindeer;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = InventoryView.INVENTORY_VIEW)
public class InventoryView extends CustomComponent implements BaseView {
	public final static String INVENTORY_VIEW = "InventoryView";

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
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	
	private TableExport tableExport;
	/**
	 * 给过滤器传参
	 */
	private List<String> filterItems = new ArrayList<String>();

	@PostConstruct
	public void OperationView() throws ReadOnlyException, UnsupportedEncodingException {
		// 查询处理数据
		ProcessingData(StringConstants.Inventory_Report_Query);

		setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());
		
		// setContent(mainLayout);
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		tabsMap.put("BUY_REF", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("QUALITY", String.class.getName());
		tabsMap.put("FE", BigDecimal.class.getName());
		tabsMap.put("SI", BigDecimal.class.getName());
		tabsMap.put("AL", BigDecimal.class.getName());
		tabsMap.put("P", BigDecimal.class.getName());
		tabsMap.put("S", BigDecimal.class.getName());
		tabsMap.put("H2O", BigDecimal.class.getName());
		tabsMap.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("BALANCE_QTY", BigDecimal.class.getName());
		tabsMap.put("DISPORT", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("SHIP_DYNAMIC", String.class.getName());
		tabsMap.put("BUY_CONTRACT", String.class.getName());
		tabsMap.put("BUY_LC", String.class.getName());
		tabsMap.put("SELL_REF", String.class.getName());
		tabsMap.put("SELL_CONTRACT", String.class.getName());
		tabsMap.put("SELL_LC", String.class.getName());
		tabsMap.put("BUY_PRICE_SHORT_FORM", String.class.getName());
		tabsMap.put("SELL_PRICE_SHORT_FORM", String.class.getName());
	}

	/**
	 * 分页
	 * 
	 * @return
	 * @throws UnsupportedEncodingException
	 * @throws ReadOnlyException
	 */
	private Component buildPagedTableTab() throws ReadOnlyException, UnsupportedEncodingException {
		pagedFilterTable = buildPagedFilterTable();

		final VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		return mainLayout;
	}
	
	/**
	 * 导出按钮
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
		tableExport.initData("Inventory Report", pagedFilterTable);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Inventory_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();
			
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");
			
			tableExport.clear();
			tableExport.initData("Inventory Report", pagedFilterTable);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Inventory_Report.xlsx"));
			downloader.extend(exportBT);
		});
		
		return ActionLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable()
			throws ReadOnlyException, UnsupportedEncodingException {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.addStyleName("erp-table erp-table-striped");
		Container con = buildContainer();

//		filterTable.setFilterDecorator(new InventoryFilterDecorator());
		InventoryFilterGenerator ifg = new InventoryFilterGenerator();
		ifg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(ifg);
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);

		filterTable.setColumnCollapsingAllowed(true);

		filterTable.setColumnReorderingAllowed(true);
		filterTable.setContainerDataSource(con);

		return filterTable;
	}



	/**
	 * 处理页面数据部分
	 * 
	 * @return
	 * @throws UnsupportedEncodingException
	 * @throws ReadOnlyException
	 */
	@SuppressWarnings("unchecked")
	private Container buildContainer() throws ReadOnlyException, UnsupportedEncodingException {
		IndexedContainer cont = new IndexedContainer();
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
		if (datas != null && datas.size() > 0) {
			int i = 0;
			for (Map dMap : datas) {
				cont.addItem(i);
				if (tabs != null && tabs.size() > 0) {
					for (String cp : tabs) {
						if (dMap.get(cp) != null) {
							if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof Double
									|| dMap.get(cp) instanceof BigDecimal) {
								cont.getContainerProperty(i, cp).setValue(new BigDecimal(dMap.get(cp).toString()));
							} else if (dMap.get(cp) instanceof Timestamp) {
								Date d=new Date(((Timestamp) dMap.get(cp)).getTime());
								cont.getContainerProperty(i, cp).setValue(d);
							} else if (dMap.get(cp) instanceof Date) {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
							} else {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
							}
							if("BUY_REF".equals(cp)){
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
		return "Inventory Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return INVENTORY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
