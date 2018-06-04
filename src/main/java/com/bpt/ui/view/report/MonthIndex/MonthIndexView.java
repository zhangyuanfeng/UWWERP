package com.bpt.ui.view.report.MonthIndex;

import java.math.BigDecimal;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Item;
import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.PriceIndex;
import com.bpt.service.PersonalizeColumnService;
import com.bpt.service.PersonalizeTableService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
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
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = MonthIndexView.MONTH_INDEX_VIEW)
public class MonthIndexView extends CustomComponent implements BaseView {

	/**
	 * 586ece6a-a28f-11e7-8868-005056be5fdf
	 */
	private static final long serialVersionUID = 1L;
	public final static String MONTH_INDEX_VIEW = "MonthIndexView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private PersonalizeTableService personalizeTableService;
	@Autowired
	private PersonalizeColumnService personalizeColumnService;
	@Autowired
	private ApplicationContext context;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	private final Logger logger = LoggerFactory.getLogger(MonthIndexView.class);

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = null;

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	private List<Map<String, Object>> tabsDatas = null;

	private TableExport tableExport;
	private Button setCondition;

	private MonthIndexReportRespond indexReportRespond;

	private ErpIndexedContainer container;

	@PostConstruct
	public void OperationView() {

		indexReportRespond = new MonthIndexReportRespond();
		GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
		gcLast.setTime(new Date());
		gcLast.add(Calendar.MONTH, 0);
		gcLast.set(Calendar.DAY_OF_MONTH, 1);
		indexReportRespond.setEndDate(gcLast.getTime());
		gcLast.add(Calendar.MONTH, -12);
		SimpleDateFormat formater = new SimpleDateFormat("ddmmyyyy");
		try {
			indexReportRespond.setStartDate(formater.parse("01012016"));
		}catch (ParseException e) {
			indexReportRespond.setStartDate(gcLast.getTime());
		}
//		indexReportRespond.setIndexDesc("TSI");
		createUI();
	}

	public void createUI() {
		// 查询处理数据
		ProcessingData();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		initEvent();
		setSizeFull();
		setCompositionRoot(mainLayout);

	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		setCondition = new Button(StringConstants.Set_Condition);
		setCondition.setIcon(FontAwesome.SEARCH);
		setCondition.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setCondition);

		return mainLayout;
	}

	private void initEvent() {
		setCondition.addClickListener(e -> {
			Window window = context.getBean(MonthIndexRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData() {
		// 获取所需数据
		datas = reportService.findIndexObj(StringConstants.MONTH_INDEX_QUERY, indexReportRespond);
		Item gourpid = new Item();
		gourpid.setId(14);
		List<PriceIndex> tabsList = null;
		tabsMap = new LinkedHashMap<String, Object>();
		tabsMap.put("element_date", String.class.getName());
		if (indexReportRespond.getIndexDesc() != null && !"".equals(indexReportRespond.getIndexDesc())) {
			tabsList = priceIndexService.findByComponentTypeAndComponentDesc(gourpid,
					indexReportRespond.getIndexDesc());
		} else {
			// 配置表
			PersonalizeTable personalizeTable = personalizeTableService
					.findByCode("ebe5b924-07ea-11e8-9a79-0894ef04d72b");
			List<PersonalizeColumn> personalizeColumn = null;
			if (personalizeTable != null) {
				personalizeColumn = personalizeColumnService.findByPersonalizeTable(personalizeTable);
			}
			if (personalizeColumn != null) {
				for (PersonalizeColumn p : personalizeColumn) {
					if (!"element_date".equals(p.getName().toString())) {
						tabsMap.put(p.getName().toString(), BigDecimal.class.getName());
					}
				}
			} else {
				tabsList = priceIndexService.findByComponentType(gourpid);
			}
		}
		if (tabsList != null) {
			for (PriceIndex index : tabsList) {
				tabsMap.put(index.getComponentCode(), BigDecimal.class.getName());
			}
		}
		headerEndatas.put("element_date", "Date");

		tabsDatas = new ArrayList<Map<String, Object>>();
		List<Object> elementDateList = new ArrayList<Object>();
		for (Map<String, Object> data : datas) {
			if (!elementDateList.contains(data.get("element_date"))) {
				Map<String, Object> putMap = new HashMap<String, Object>();
				elementDateList.add(data.get("element_date"));
				putMap.put("element_date", data.get("element_date"));
				putMap.put(data.get("index_code").toString(), data.get("element_value"));
				tabsDatas.add(putMap);
			} else {
				for (Map<String, Object> tabsData : tabsDatas) {
					if (data.get("element_date").equals(tabsData.get("element_date"))) {
						tabsData.put(data.get("index_code").toString(), data.get("element_value"));
					}
				}
			}

		}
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
		tableExport.initData("Month Index Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Month_Index_Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Month Index Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Month_Index_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ebe5b924-07ea-11e8-9a79-0894ef04d72b");

		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		// 为所有BigDecimal类型的列添加平均值
		for (Entry<String, Object> entry : tabsMap.entrySet()) {
			if (entry.getValue().equals(BigDecimal.class.getName()))
				filterTable.addColumnOperation(entry.getKey(), false, false, true, false);
		}

		PersonalizeConfigure personalizeConfigure = new PersonalizeConfigure();
		personalizeConfigure.setPattern("#,##0.0#");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

		container.addAll(tabsDatas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Month Index Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return MONTH_INDEX_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

	public MonthIndexReportRespond getIndexReportRespond() {
		return indexReportRespond;
	}

	public void setIndexReportRespond(MonthIndexReportRespond indexReportRespond) {
		this.indexReportRespond = indexReportRespond;
	}

}
