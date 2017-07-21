package com.bpt.ui.view.report.WeeklySummary;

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
import org.tepi.filtertable.FilterTable;
import org.tepi.filtertable.FilterTreeTable;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.service.ReportService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.OperationFilterDecorator;
import com.bpt.ui.view.report.OperationFilterGenerator;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.export.TablesExport;
import com.constant.StringConstants;
import com.vaadin.data.Container;
import com.vaadin.data.Property;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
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
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.Reindeer;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = WeeklySummaryView.WEEKLY_SUMMARY_VIEW)
public class WeeklySummaryView extends CustomComponent implements BaseView{
	public final static String WEEKLY_SUMMARY_VIEW = "WeeklySummaryView";

	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	
	private PagedFilterTable<IndexedContainer> pagedFilterTableBuy;
	private PagedFilterTable<IndexedContainer> pagedFilterTableSell;
	
	/**
	 * Buy列名
	 */
//	private List<String> tabsBuy = null;
	/**
	 * Sell列名
	 */
//	private List<String> tabsSell = null;
	/**
	 * 需要传给filterTable.setVisibleColumns的数组
	 */
//	private String[] stringTabs = null;
	private Map<String,Object> tabsBuy=new LinkedHashMap<String,Object>();
	private Map<String,Object> tabsSell=new LinkedHashMap<String,Object>();

	/**
	 * Buy数据集合
	 */
	private List<Map<String, Object>> datasBuy = null;
	/**
	 * Sell数据集合
	 */
	private List<Map<String, Object>> datasSell = null;
	
	private TablesExport tablesExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingDataBuy(StringConstants.WEEKLY_SUMMARY_BUY_Query);
		ProcessingDataSell(StringConstants.WEEKLY_SUMMARY_SELL_Query);

		setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		final TabSheet ts = new TabSheet();
		ts.setStyleName(Reindeer.TABSHEET_MINIMAL);
		ts.setSizeFull();
		mainLayout.addComponent(ts);
		mainLayout.setExpandRatio(ts, 1);

		ts.addTab(buildPagedTableTab(datasBuy,tabsBuy, "Buy"), "WeeklySummaryBuy Report");
		ts.addTab(buildPagedTableTab(datasSell,tabsSell, "Sell"), "WeeklySummarySell Report");
		
		mainLayout.addComponent(buildActionLayout());
		
		// setContent(mainLayout);
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理Buy数据
	 */
	@SuppressWarnings("rawtypes")
	private void ProcessingDataBuy(String fileName) {
		// 获取所需数据
		datasBuy = reportService.findMapObj(fileName);
		// 处理数据 获得所有列名
//		tabsBuy = new ArrayList<String>();
//		if (datasBuy != null) {
//			for (Map<String, Object> map : datasBuy) {
//				Iterator<?> iter = map.entrySet().iterator();
//				while (iter.hasNext()) {
//					Map.Entry entry = (Map.Entry) iter.next();
//					Object key = entry.getKey();
//					Object val = entry.getValue();
//					tabsBuy.add(key.toString());
//				}
//				break;
//			}
//		}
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
	@SuppressWarnings("rawtypes")
	private void ProcessingDataSell(String fileName) {
		// 获取所需数据
		datasSell = reportService.findMapObj(fileName);
		// 处理数据 获得所有列名
//		tabsSell = new ArrayList<String>();
//		if (datasSell != null) {
//			for (Map<String, Object> map : datasSell) {
//				Iterator<?> iter = map.entrySet().iterator();
//				while (iter.hasNext()) {
//					Map.Entry entry = (Map.Entry) iter.next();
//					Object key = entry.getKey();
//					Object val = entry.getValue();
//					tabsSell.add(key.toString());
//				}
//				break;
//			}
//		}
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
	private Component buildPagedTableTab(List<Map<String,Object>> datas,Map<String,Object> tabs, String type) {
		/* Create FilterTable */
		PagedFilterTable<IndexedContainer> pagedFilterTable = buildPagedFilterTable(datas,tabs);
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
		
		List<PagedFilterTable<IndexedContainer>> pagedFilterTables= new ArrayList<>();
		pagedFilterTables.add(pagedFilterTableBuy);
		pagedFilterTables.add(pagedFilterTableSell);
		
		tablesExport = context.getBean(TableExport.class);
		tablesExport.initData(tableNames, pagedFilterTables);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tablesExport, "WeeklySummary_Report.xlsx"));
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
			
			List<PagedFilterTable<IndexedContainer>> tables= new ArrayList<>();
			tables.add(pagedFilterTableBuy);
			tables.add(pagedFilterTableSell);
			
			tablesExport.clear();
			tablesExport.initData(names, tables);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tablesExport, "WeeklySummary_Report.xlsx"));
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
			
			List<PagedFilterTable<IndexedContainer>> tables= new ArrayList<>();
			tables.add(pagedFilterTableBuy);
			tables.add(pagedFilterTableSell);
			
			tablesExport.clear();
			tablesExport.initData(names, tables);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tablesExport, "WeeklySummary_Report.xlsx"));
			downloader.extend(exportBT);
		});
		
		return ActionLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable(List<Map<String,Object>> datas,Map<String,Object> tabs) {
		PagedFilterTable<IndexedContainer> filterTable = new PagedFilterTable<IndexedContainer>();
		filterTable.setPageLength(10);
		filterTable.setWidth("100%");

		filterTable.setFilterDecorator(new OperationFilterDecorator());
		filterTable.setFilterGenerator(new OperationFilterGenerator());

		filterTable.setFilterBarVisible(true);

		filterTable.setSelectable(true);
		filterTable.setImmediate(true);
		filterTable.setMultiSelect(true);

		filterTable.setRowHeaderMode(RowHeaderMode.INDEX);

		filterTable.setColumnCollapsingAllowed(true);

		// filterTable.setColumnCollapsed("temp", true);

		filterTable.setColumnReorderingAllowed(true);
		filterTable.setContainerDataSource(buildContainer(datas,tabs));
//		filterTable.setVisibleColumns(stringTabs);

		return filterTable;
	}

	private Component buildButtons(final FilterTable relatedFilterTable) {
		HorizontalLayout buttonLayout = new HorizontalLayout();
		buttonLayout.setHeight(null);
		buttonLayout.setWidth("100%");
		buttonLayout.setSpacing(true);

		Label hideFilters = new Label(StringConstants.Show_Filters);
		hideFilters.setSizeUndefined();
		buttonLayout.addComponent(hideFilters);
		buttonLayout.setComponentAlignment(hideFilters, Alignment.MIDDLE_LEFT);

		for (Object propId : relatedFilterTable.getContainerPropertyIds()) {
			Component t = createToggle(relatedFilterTable, propId);
			buttonLayout.addComponent(t);
			buttonLayout.setComponentAlignment(t, Alignment.MIDDLE_LEFT);
		}

		CheckBox showFilters = new CheckBox(StringConstants.TFBV);
		showFilters.setValue(relatedFilterTable.isFilterBarVisible());
		showFilters.setImmediate(true);
		showFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterBarVisible((Boolean) event.getProperty().getValue());

			}
		});
		buttonLayout.addComponent(showFilters);
		buttonLayout.setComponentAlignment(showFilters, Alignment.MIDDLE_RIGHT);
		buttonLayout.setExpandRatio(showFilters, 1);

		CheckBox wrapFilters = new CheckBox(StringConstants.Wrap_Filter_Fields);
		wrapFilters.setValue(relatedFilterTable.isWrapFilters());
		wrapFilters.setImmediate(true);
		wrapFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setWrapFilters((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(wrapFilters);
		buttonLayout.setComponentAlignment(wrapFilters, Alignment.MIDDLE_RIGHT);

		final Button runNow = new Button(StringConstants.Filter_now);
		runNow.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.runFilters();
			}
		});

		CheckBox runOnDemand = new CheckBox(StringConstants.Filter_lazily);
		runOnDemand.setValue(relatedFilterTable.isFilterOnDemand());
		runNow.setEnabled(relatedFilterTable.isFilterOnDemand());
		runOnDemand.setImmediate(true);
		runOnDemand.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				boolean value = (Boolean) event.getProperty().getValue();
				relatedFilterTable.setFilterOnDemand(value);
				runNow.setEnabled(value);
			}
		});
		buttonLayout.addComponent(runOnDemand);
		buttonLayout.setComponentAlignment(runOnDemand, Alignment.MIDDLE_RIGHT);
		buttonLayout.addComponent(runNow);

		Button setVal = new Button(StringConstants.Set_the_State);
		setVal.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				// relatedFilterTable.setFilterFieldValue("state",
				// State.PROCESSED);
			}
		});
		buttonLayout.addComponent(setVal);

		Button reset = new Button(StringConstants.Reset);
		reset.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.resetFilters();
			}
		});
		buttonLayout.addComponent(reset);

		Button clear = new Button(StringConstants.Clear);
		clear.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.clearFilters();
			}
		});
		buttonLayout.addComponent(clear);

		return buttonLayout;
	}

	private Component buildButtons(final FilterTreeTable relatedFilterTable) {
		HorizontalLayout buttonLayout = new HorizontalLayout();
		buttonLayout.setHeight(null);
		buttonLayout.setWidth("100%");
		buttonLayout.setSpacing(true);

		Label hideFilters = new Label(StringConstants.Show_Filters);
		hideFilters.setSizeUndefined();
		buttonLayout.addComponent(hideFilters);
		buttonLayout.setComponentAlignment(hideFilters, Alignment.MIDDLE_LEFT);

		for (Object propId : relatedFilterTable.getContainerPropertyIds()) {
			Component t = createToggle(relatedFilterTable, propId);
			buttonLayout.addComponent(t);
			buttonLayout.setComponentAlignment(t, Alignment.MIDDLE_LEFT);
		}

		CheckBox showFilters = new CheckBox(StringConstants.TFBV);
		showFilters.setValue(relatedFilterTable.isFilterBarVisible());
		showFilters.setImmediate(true);
		showFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterBarVisible((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(showFilters);
		buttonLayout.setComponentAlignment(showFilters, Alignment.MIDDLE_RIGHT);
		buttonLayout.setExpandRatio(showFilters, 1);

		CheckBox wrapFilters = new CheckBox(StringConstants.Wrap_Filter_Fields);
		wrapFilters.setValue(relatedFilterTable.isWrapFilters());
		wrapFilters.setImmediate(true);
		wrapFilters.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setWrapFilters((Boolean) event.getProperty().getValue());
			}
		});
		buttonLayout.addComponent(wrapFilters);
		buttonLayout.setComponentAlignment(wrapFilters, Alignment.MIDDLE_RIGHT);

		final Button runNow = new Button(StringConstants.Filter_now);
		runNow.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.runFilters();
			}
		});

		CheckBox runOnDemand = new CheckBox(StringConstants.Filter_lazily);
		runOnDemand.setValue(relatedFilterTable.isFilterOnDemand());
		runNow.setEnabled(relatedFilterTable.isFilterOnDemand());
		runOnDemand.setImmediate(true);
		runOnDemand.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				boolean value = (Boolean) event.getProperty().getValue();
				relatedFilterTable.setFilterOnDemand(value);
				runNow.setEnabled(value);
			}
		});
		buttonLayout.addComponent(runOnDemand);
		buttonLayout.setComponentAlignment(runOnDemand, Alignment.MIDDLE_RIGHT);
		buttonLayout.addComponent(runNow);

		Button setVal = new Button(StringConstants.Set_the_State);
		setVal.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				// relatedFilterTable.setFilterFieldValue("state",
				// State.PROCESSED);
			}
		});
		buttonLayout.addComponent(setVal);

		Button reset = new Button(StringConstants.Reset);
		reset.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.resetFilters();
			}
		});
		buttonLayout.addComponent(reset);

		Button clear = new Button(StringConstants.Clear);
		clear.addClickListener(new Button.ClickListener() {

			@Override
			public void buttonClick(ClickEvent event) {
				relatedFilterTable.clearFilters();
			}
		});
		buttonLayout.addComponent(clear);

		return buttonLayout;
	}

	/**
	 * 处理页面数据部分
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private Container buildContainer(List<Map<String,Object>> datas,Map<String,Object> tabsMap) {
		IndexedContainer cont = new IndexedContainer();
		//列名List
		List<String> tabs=new ArrayList<String>();
		//处理列名Map
		Iterator<?> iter = tabsMap.entrySet().iterator();
		while (iter.hasNext()) {
			Map.Entry entry = (Map.Entry) iter.next();
			Object key = entry.getKey();
			Object val = entry.getValue();
			//给列名赋值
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
							if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof BigDecimal|| dMap.get(cp) instanceof BigDecimal) {
								cont.getContainerProperty(i, cp).setValue(new BigDecimal(dMap.get(cp).toString()));
							} else if (dMap.get(cp) instanceof Timestamp) {
								Date d=new Date(((Timestamp) dMap.get(cp)).getTime());
								cont.getContainerProperty(i, cp).setValue(d);
							} else if (dMap.get(cp) instanceof Date) {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
							} else {
								cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
							}
						}
					}
				}
				i++;
			}
		}
		
		
		
//		if (datas != null && datas.size() > 0) {
//			int i = 0;
//			for (Map dMap : datas) {
//				cont.addItem(i);
//				if (tabs != null && tabs.size() > 0) {
//					for (String cp : tabs) {
//						if (dMap.get(cp) != null) {
//							if (dMap.get(cp) instanceof Long || dMap.get(cp) instanceof BigDecimal|| dMap.get(cp) instanceof BigDecimal) {
//								if (cont.getContainerProperty(0, cp) == null) {
//									cont.addContainerProperty(cp, BigDecimal.class, null);
//									cont.getContainerProperty(i, cp).setValue(BigDecimal.valueOf(dMap.get(cp).toString()));
//								} else {
//									cont.getContainerProperty(i, cp).setValue(BigDecimal.valueOf(dMap.get(cp).toString()));
//								}
//							} else if (dMap.get(cp) instanceof Timestamp || dMap.get(cp) instanceof java.sql.Date) {
//								if (cont.getContainerProperty(0, cp) == null) {
//									cont.addContainerProperty(cp, Date.class, null);
//									cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
//								} else {
//									cont.getContainerProperty(i, cp).setValue(dMap.get(cp));
//								}
//							} else {
//								if (cont.getContainerProperty(0, cp) == null) {
//									cont.addContainerProperty(cp, String.class, null);
//									cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
//								} else {
//									cont.getContainerProperty(i, cp).setValue(dMap.get(cp).toString());
//								}
//							}
//						}
//					}
//				}
//				i++;
//			}
//		}
		return cont;
	}

	private Component createToggle(final FilterTable relatedFilterTable, final Object propId) {
		CheckBox toggle = new CheckBox(propId.toString());
		toggle.setValue(relatedFilterTable.isFilterFieldVisible(propId));
		toggle.setImmediate(true);
		toggle.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterFieldVisible(propId, !relatedFilterTable.isFilterFieldVisible(propId));
			}
		});
		return toggle;
	}

	private Component createToggle(final FilterTreeTable relatedFilterTable, final Object propId) {
		CheckBox toggle = new CheckBox(propId.toString());
		toggle.setValue(relatedFilterTable.isFilterFieldVisible(propId));
		toggle.setImmediate(true);
		toggle.addValueChangeListener(new Property.ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				relatedFilterTable.setFilterFieldVisible(propId, !relatedFilterTable.isFilterFieldVisible(propId));
			}
		});
		return toggle;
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
