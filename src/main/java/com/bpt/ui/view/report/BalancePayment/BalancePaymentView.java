package com.bpt.ui.view.report.BalancePayment;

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
@SpringView(name = BalancePaymentView.BALANCEPAYMENT_VIEW)
public class BalancePaymentView extends CustomComponent implements BaseView {
	public final static String BALANCEPAYMENT_VIEW = "BalancePaymentView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	
	private PagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	// private List<String> tabs = null;
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	/**
	 * 需要传给filterTable.setVisibleColumns的数组
	 */
	private String[] stringTabs = null;

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;
	
	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.BALANCE_PAYMENT_Query);

		setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		final TabSheet ts = new TabSheet();
		ts.setStyleName(Reindeer.TABSHEET_MINIMAL);
		ts.setSizeFull();
		mainLayout.addComponent(ts);
		mainLayout.setExpandRatio(ts, 1);

		ts.addTab(buildPagedTableTab(), "BalancePayment Report");
		
		mainLayout.addComponent(buildActionLayout());
		
		// setContent(mainLayout);
		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理数据
	 */
	@SuppressWarnings("rawtypes")
	private void ProcessingData(String fileName) {
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		// 处理数据 获得所有列名
		// tabs = new ArrayList<String>();
		// if (datas != null) {
		// for (Map<String, Object> map : datas) {
		// Iterator<?> iter = map.entrySet().iterator();
		// while (iter.hasNext()) {
		// Map.Entry entry = (Map.Entry) iter.next();
		// Object key = entry.getKey();
		// Object val = entry.getValue();
		// tabs.add(key.toString());
		// }
		// break;
		// }
		// }
		// 需要传给filterTable.setVisibleColumns的数组
		// if (tabs != null && tabs.size() > 0) {
		// stringTabs = (String[]) tabs.toArray(new String[tabs.size()]);
		// }
		tabsMap.put("RESOURCE_REF", String.class.getName());
		tabsMap.put("IMPORT&EXPORT", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("ISSUE_DATE", Date.class.getName());
		tabsMap.put("ISSUE_WEIGHT", BigDecimal.class.getName());
		tabsMap.put("BALANCE_PAYMENT", BigDecimal.class.getName());
		tabsMap.put("STATE_DESCRIPTION", String.class.getName());
		tabsMap.put("Demurrage_Dispatch_Amount", BigDecimal.class.getName());
		tabsMap.put("Demurrage_Dispatch_STATE", String.class.getName());
		tabsMap.put("Settlement_Party", String.class.getName());
		tabsMap.put("Price_Short_Form", String.class.getName());
		tabsMap.put("Provisional_Unit_Price", String.class.getName());
		tabsMap.put("REMARK", String.class.getName());
		tabsMap.put("Operation_User", String.class.getName());
		tabsMap.put("DISPORT", String.class.getName());
		tabsMap.put("DISPORT_AGENT", String.class.getName());
	}

	/**
	 * 分页
	 * 
	 * @return
	 */
	private Component buildPagedTableTab() {
		/* Create FilterTable */
		pagedFilterTable = buildPagedFilterTable();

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
		
		tableExport = context.getBean(TableExport.class);
		tableExport.initData("BalancePayment Report", pagedFilterTable);
		
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "BalancePayment_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();
			
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");
			
			tableExport.clear();
			tableExport.initData("BalancePayment Report", pagedFilterTable);
			
			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "BalancePayment_Report.xlsx"));
			downloader.extend(exportBT);
		});
		
		return ActionLayout;
	}

	private PagedFilterTable<IndexedContainer> buildPagedFilterTable() {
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
		filterTable.setContainerDataSource(buildContainer());
		// filterTable.setVisibleColumns(stringTabs);

		return filterTable;
	}



	/**
	 * 处理页面数据部分
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private Container buildContainer() {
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
						}
					}
				}
				i++;
			}
		}
		return cont;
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
		return StringConstants.BalancePayment_Report;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return BALANCEPAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
