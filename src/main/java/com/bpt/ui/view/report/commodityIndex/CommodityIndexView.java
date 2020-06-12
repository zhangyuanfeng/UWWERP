package com.bpt.ui.view.report.commodityIndex;

import java.math.BigDecimal;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.entity.PersonalizeColumn;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.PersonalizeTable;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.PersonalizeColumnService;
import com.bpt.service.PersonalizeTableService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.PriceIndexUserService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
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
@SpringView(name = CommodityIndexView.COMMODITYINDEX_VIEW)
public class CommodityIndexView extends CustomComponent implements BaseView {

	/**
	 * 586ece6a-a28f-11e7-8868-005056be5fdf
	 */
	private static final long serialVersionUID = 1L;
	public final static String COMMODITYINDEX_VIEW = "CommoidtyIndexView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private PriceIndexService priceIndexService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PersonalizeTableService personalizeTableService;
	@Autowired
	private PersonalizeColumnService personalizeColumnService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private PriceIndexUserService priceIndexUserService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private List<Commodity> commodityList;
	
	private List<String> commodityCodeList;

	private final Logger logger = LoggerFactory.getLogger(CommodityIndexView.class);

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

	private ErpIndexedContainer container;

	@PostConstruct
	public void OperationView() {
		commodityList = new Vector();
		createUI();
	}

	public void createUI() {
		// 查询处理数据
		//commodityList = commodityService.findByCountryId(48);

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
			Window window = context.getBean(CommodityIndexRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData() {
		
		commodityCodeList = reportService.findCommodityIndexDesc(commodityList);
		// 获取所需数据
		datas = reportService.findCommodityIndexObj(commodityList);
		
		Item gourpid = new Item();
		gourpid.setId(14);
		
		tabsMap = new LinkedHashMap<String, Object>();
		tabsMap.put("index_name", String.class.getName());
				

		for (Commodity com : commodityList) {
			tabsMap.put(com.getCnName()+" Min", String.class.getName());
			tabsMap.put(com.getCnName()+" Max", String.class.getName());
			tabsMap.put(com.getCnName()+" Tyical", String.class.getName());
			tabsMap.put(com.getCnName()+" Load", BigDecimal.class.getName());
			tabsMap.put(com.getCnName()+" CIQ", BigDecimal.class.getName());
		}
		
		tabsDatas = new ArrayList<Map<String, Object>>();
		
		for(String index:commodityCodeList) {
			Map<String, Object> putMap = new HashMap<String, Object>();
			putMap.put("index_name", index);
			tabsDatas.add(putMap);
		}
		
		for (Map<String, Object> data : datas) {
			for (Map<String, Object> tabsData : tabsDatas) {
				if(tabsData.get("index_name").equals(data.get("index_code"))) {
					tabsData.put(data.get("cn_name")+" Min", data.get("min_value"));
					tabsData.put(data.get("cn_name")+" Min", data.get("max_value"));
					tabsData.put(data.get("cn_name")+" Tyical", data.get("standard_value"));
					tabsData.put(data.get("cn_name")+" Load", data.get("lp_value"));
					tabsData.put(data.get("cn_name")+" CIQ", data.get("dp_value"));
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
		tableExport.initData("Commodity Index Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Commodity_Index_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Commodity Index Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Commodity_Index_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"586ece6a-a28f-11e7-8868-005056be5fdf");

		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(false);
		filterTable.setFooterVisible(false);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		container.addAll(tabsDatas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Commodity Index Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return COMMODITYINDEX_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

	

	public List<Commodity> getCommodityList() {
		return commodityList;
	}

	public void setCommodityList(List<Commodity> commodityList) {
		this.commodityList = commodityList;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
