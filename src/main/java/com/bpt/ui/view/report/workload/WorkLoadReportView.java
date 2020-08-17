package com.bpt.ui.view.report.workload;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.PersonalizeConfigure;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.Index.IndexReportRespond;
import com.bpt.ui.view.report.Index.IndexRequestWindow;
import com.bpt.ui.view.report.Index.IndexView;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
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
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = WorkLoadReportView.WORKLOAD_REPORT_VIEW)
public class WorkLoadReportView extends ExtendedBaseView {
	private static final long serialVersionUID = 1L;
	public final static String WORKLOAD_REPORT_VIEW = "WorkLoadReportView";
	
	@Autowired
	private ReportService reportService;
	
	private TableExport tableExport;
	
	private Button setCondition;
	
	@Autowired
	private ApplicationContext context;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private DateField startDateValue;
	
	private DateField endDateValue;
	
	private Date startDay;
	
	private Date endDay;
	
	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;
	
	private List<Map<String, Object>> tabsDatas = null;
	
	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();


	private ErpIndexedContainer container;
	
	@PostConstruct
	public void init() {
		createUI();
	}
	
	public void createUI() {
		// 查询处理数据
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
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");
		
		startDateValue = new DateField();
		startDateValue.setCaption("From");
		
		mainLayout.addComponent(startDateValue);
		
		endDateValue = new DateField();
		endDateValue.setCaption("To");
		
		mainLayout.addComponent(endDateValue);
		
		setCondition = new Button(StringConstants.Search);
		setCondition.setIcon(FontAwesome.SEARCH);
		setCondition.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setCondition);

		return mainLayout;
	}

	
	private void initEvent() {
		setCondition.addClickListener(e -> {
			
			if(startDateValue.getValue()==null) {
				NotificationUtil.error("From Date cannot be null");
				return ;
			}
			
			startDay = startDateValue.getValue();
			
			if(endDateValue.getValue()!=null) {
				endDay = endDateValue.getValue();
			}else {
				endDay = new Date();
				endDateValue.setValue(endDay);
			}
			
			ProcessingData();
		});
	}
	
	private void ProcessingData() {
		
		datas = reportService.findWorkLoad(startDay,endDay);
		
		container.removeAllItems();
		
		container.addAll(datas);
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
		tableExport.initData("WorkLoad Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "WorkLoad_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("WorkLoad Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "WorkLoad_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"582e321a-a28f-11e7-82318-005056be5fdf");

		filterTable.setSizeFull();
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("userid");
		rfg.setCalFilterColumns("impC", "expC", "expIC","iLC", "eLC", "eiLC", "da","iI", "eI", "eiI");
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
		
		filterTable.setFooterVisible(true);
		// Summary标志
		filterTable.setColumnFooter("userid", "Summary");
		
		tabsMap.put("userid", String.class.getName());
		tabsMap.put("impC", BigDecimal.class.getName());
		tabsMap.put("expC", BigDecimal.class.getName());
		tabsMap.put("expIC", BigDecimal.class.getName());
		tabsMap.put("iLC", BigDecimal.class.getName());
		tabsMap.put("eLC", BigDecimal.class.getName());
		tabsMap.put("eiLC", BigDecimal.class.getName());
		tabsMap.put("da", BigDecimal.class.getName());
		tabsMap.put("iI", BigDecimal.class.getName());
		tabsMap.put("eI", BigDecimal.class.getName());
		tabsMap.put("eiI", BigDecimal.class.getName());
		
		headerEndatas.put("userid", "Name");
		headerEndatas.put("impC", "Import Contract");
		headerEndatas.put("expC", "Export External Contract");
		headerEndatas.put("expIC", "Export Internal Contract");
		headerEndatas.put("iLC", "Import LC");
		headerEndatas.put("eLC", "Export External LC");
		headerEndatas.put("eiLC", "Export Internal LC");
		headerEndatas.put("da", "DA/DP");
		headerEndatas.put("iI", "Import Invoice");
		headerEndatas.put("eI", "Export External Invoice");
		headerEndatas.put("eiI", "Export Internal Invoice");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		return filterTable;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			init();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	
	@Override
	public String getPathName() {
		return "Work Load Report";
	}
	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}
	@Override
	public String getViewName() {
		return WorkLoadReportView.WORKLOAD_REPORT_VIEW;
	}
	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
