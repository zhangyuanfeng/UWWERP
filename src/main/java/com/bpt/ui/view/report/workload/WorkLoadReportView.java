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
import com.bpt.ui.view.report.Index.IndexReportRespond;
import com.bpt.ui.view.report.Index.IndexRequestWindow;
import com.bpt.ui.view.report.Index.IndexView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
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
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = WorkLoadReportView.WORKLOAD_REPORT_VIEW)
public class WorkLoadReportView extends CustomComponent implements BaseView{
	private static final long serialVersionUID = 1L;
	public final static String WORKLOAD_REPORT_VIEW = "WorkLoadReportView";
	
	@Autowired
	private ReportService reportService;
	
	private TableExport tableExport;
	
	private Button setCondition;
	
	@Autowired
	private ApplicationContext context;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	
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
	private Map<String, Object> tabsMap = null;

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	private ErpIndexedContainer container;
	
	@PostConstruct
	public void OperationView() {
		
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
			Window window = context.getBean(IndexRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}
	
	private void ProcessingData() {
		
		datas = reportService.findWorkLoad(startDay,endDay);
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
				"586ece6a-a28f-11e7-8868-005056be5fdf");

		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		
		// 为所有BigDecimal类型的列添加平均值
		for (Entry<String, Object> entry : tabsMap.entrySet()) {
			if (entry.getValue().equals(BigDecimal.class.getName()))
				filterTable.addColumnOperation(entry.getKey(), false, false, true, false);
		}

		PersonalizeConfigure personalizeConfigure = new PersonalizeConfigure();
		personalizeConfigure.setPattern("#,##0.0#");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		container.addAll(tabsDatas);
		return filterTable;
	}
	
	@Override
	public String getPathName() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public FontAwesome getPathIcon() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String getViewName() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String getParentViewName() {
		// TODO Auto-generated method stub
		return null;
	}
}
