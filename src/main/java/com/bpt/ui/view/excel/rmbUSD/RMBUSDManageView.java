package com.bpt.ui.view.excel.rmbUSD;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.RMBUSD;
import com.bpt.service.RMBUSDSearchService;
import com.bpt.service.RMBUSDService;
import com.bpt.ui.component.BigDecimalLabel;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDRequest;
import com.bpt.ui.view.excel.rmbUSD.search.RMBUSDResponse;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.addon.charts.Chart;
import com.vaadin.addon.charts.model.AxisTitle;
import com.vaadin.addon.charts.model.AxisType;
import com.vaadin.addon.charts.model.ChartType;
import com.vaadin.addon.charts.model.Configuration;
import com.vaadin.addon.charts.model.DataSeries;
import com.vaadin.addon.charts.model.DataSeriesItem;
import com.vaadin.addon.charts.model.DateTimeLabelFormats;
import com.vaadin.addon.charts.model.HorizontalAlign;
import com.vaadin.addon.charts.model.LayoutDirection;
import com.vaadin.addon.charts.model.Legend;
import com.vaadin.addon.charts.model.PlotOptionsSpline;
import com.vaadin.addon.charts.model.VerticalAlign;
import com.vaadin.addon.charts.model.YAxis;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = RMBUSDManageView.RMB_USD_EXCEL_MANAGE_VIEW)
public class RMBUSDManageView extends CustomComponent implements BaseView {

	public final static String RMB_USD_EXCEL_MANAGE_VIEW = "rmbUSDManageView";
	
	@Autowired
	private RMBUSDSearchService rmbUSDSearchService;
	@Autowired
	private RMBUSDService rmbUSDService;
	
	@Autowired
	private ApplicationContext context;
	
	private RMBUSDRequest request = new RMBUSDRequest();
	
	private Button searchBtn;
	private DateField startDateValue;
	private DateField endDateValue;
	
	private Button addRMBUSD;
	
	private BeanItemContainer<RMBUSDResponse> container;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private VerticalLayout chartTableLayout;
	
	private TableExport tableExport;
	
	private ErpPagedFilterTable<IndexedContainer> filterTable ;
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = buildBarlayout();
		mainLayout.addComponent(barlayout);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		pagedFilterTable = buildPagedFilterTable();
		contentLayout.addComponent(pagedFilterTable);
		contentLayout.setExpandRatio(pagedFilterTable, 1.0f);
		contentLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		contentLayout.setExpandRatio(pagedFilterTable, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());
		
		// 图
		chartTableLayout = new VerticalLayout();
		mainLayout.addComponent(chartTableLayout);
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private CssLayout buildBarlayout() {
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		
		HorizontalLayout layout = new HorizontalLayout();
		barlayout.addComponent(layout);
		barlayout.setStyleName("erp-primary erp-pull-left");
		
		// 按照起止时间段搜索
		Label dateLabel = new Label("Date:");
		dateLabel.setStyleName("erp-form-label");
		layout.addComponent(dateLabel);
		startDateValue = new DateField();
		startDateValue.setResolution(Resolution.DAY);
		startDateValue.addStyleName("erp-form-control");
		startDateValue.setWidth("120px");
		startDateValue.setDateFormat("yyyy-MM-dd");
		layout.addComponent(startDateValue);
		
		Label toLabel = new Label("--");
		toLabel.setStyleName("erp-form-label ");
		layout.addComponent(toLabel);

		endDateValue = new DateField();
		endDateValue.setResolution(Resolution.DAY);
		endDateValue.addStyleName("erp-form-control");
		endDateValue.setWidth("120px");
		endDateValue.setDateFormat("yyyy-MM-dd");
		layout.addComponent(endDateValue);
		
		//Search
		searchBtn = new Button("Search");
		searchBtn.setWidth("120px");
		searchBtn.addStyleName("erp-form-control");
		layout.addComponent(searchBtn);
		
		addRMBUSD = new Button("Add RMB-USD");
		addRMBUSD.setIcon(FontAwesome.PLUS);
		addRMBUSD.addStyleName("erp-btn erp-primary erp-pull-right");
		barlayout.addComponent(addRMBUSD);

		return barlayout;
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		filterTable = 
				context.getBean(ErpPagedFilterTable.class, "80cf7404-b55f-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.setWidth("100%");
		filterTable.setHeight("500px");;

		container = new BeanItemContainer<RMBUSDResponse>(RMBUSDResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("date", "日期");
		filterTable.setColumnHeader("buyingRate", "现汇买入价");
		filterTable.setColumnHeader("sellingRate", "现汇卖出价");
		filterTable.setColumnHeader("middleRate", "中间价");
		filterTable.setColumnHeader("variety", "变化");
		filterTable.setColumnHeader("safeMiddleRate", "外管局中间价");
		filterTable.setColumnHeader("safeVariety", "变化");
		filterTable.setColumnHeader("action", "操作");
		
		filterTable.addGeneratedColumn("variety", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				if (elementData.getVariety() == null) 
					return operationLayout;
				
				Label label = new Label();
				label.setContentMode(ContentMode.HTML);
				label.setWidth("20px");
				if (elementData.getVariety().compareTo(new BigDecimal(0)) > 0)
					label.setValue("<span class=\"erp-txt-green\">↑</span>");
				else if (elementData.getVariety().compareTo(new BigDecimal(0)) < 0)
					label.setValue("<span class=\"erp-txt-red\">↓</span>");
				else 
					label.setValue("<span class=\"erp-txt-orange\">→</span>");
				
				BigDecimalLabel dataLabel = new BigDecimalLabel(elementData.getVariety(), 2, true);
				
				operationLayout.addComponents(label, dataLabel);
						
				return operationLayout;
			}
		});
		
		filterTable.addGeneratedColumn("safeVariety", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				
				if (elementData.getSafeVariety() == null) 
					return operationLayout;
				
				Label label = new Label();
				label.setContentMode(ContentMode.HTML);
				label.setWidth("20px");
				if (elementData.getSafeVariety().compareTo(new BigDecimal(0)) > 0)
					label.setValue("<span class=\"erp-txt-green\">↑</span>");
				else if (elementData.getSafeVariety().compareTo(new BigDecimal(0)) < 0)
					label.setValue("<span class=\"erp-txt-red\">↓</span>");
				else 
					label.setValue("<span class=\"erp-txt-orange\">→</span>");
				
				BigDecimalLabel dataLabel = new BigDecimalLabel(elementData.getSafeVariety(), 2, true);
				
				operationLayout.addComponents(label, dataLabel);
						
				return operationLayout;
			}
		});
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				RMBUSDResponse elementData = (RMBUSDResponse) itemId;
				
				HorizontalLayout operationLayout = new HorizontalLayout();
				
				Button editButton = new Button(StringConstants.EDIT);
				operationLayout.addComponents(editButton);
				
				editButton.setStyleName("link erp-txt-blue");
				
				editButton.addClickListener(e -> {
					
					RMBUSDEditView editView = new RMBUSDEditView(context);
					editView.initData(rmbUSDService.findById(elementData.getId()));
					editView.setWidth("400px");
					UI.getCurrent().addWindow(editView);
				});
				
				return operationLayout;
			}
		});

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		filterTable.addColumnOperation("buyingRate", false, false, true, false);
		filterTable.addColumnOperation("sellingRate", false, false, true, false);
		filterTable.addColumnOperation("middleRate", false, false, true, false);
		filterTable.addColumnOperation("safeMiddleRate", false, false, true, false);
		
		filterTable.setVisibleColumns("date", "buyingRate", "sellingRate", "middleRate", "variety", "safeMiddleRate", "safeVariety", "action");
		
		return filterTable;
	}

	private Chart varietyChart(){
		Chart chart = new Chart();
		chart.setHeight("450px");
		chart.setWidth("70%");
		
		Configuration configuration = chart.getConfiguration();
        configuration.getChart().setType(ChartType.LINE);
        configuration.getChart().setMarginRight(130);
        configuration.getChart().setMarginBottom(25);
        
        configuration.getTitle().setText("");
        
        configuration.getxAxis().setType(AxisType.DATETIME);
        configuration.getxAxis().setMinRange(24*3600*1000);
        configuration.getxAxis().setDateTimeLabelFormats(new DateTimeLabelFormats("%b", "%Y"));

        DataSeries ls = new DataSeries();
        ls.setPlotOptions(new PlotOptionsSpline());
        ls.setName("中间价");
        
        DataSeries safeLs = new DataSeries();
        safeLs.setPlotOptions(new PlotOptionsSpline());
        safeLs.setName("外管局中间价");
        
        List<RMBUSDResponse> rmbUSDList = rmbUSDSearchService.findRMBUSDBySql(request);
        
        BigDecimal min = null;
        for (RMBUSDResponse response : rmbUSDList) {
        	DataSeriesItem item = new DataSeriesItem(response.getDate(), response.getMiddleRate());
            ls.add(item);
            
            DataSeriesItem safeItem = new DataSeriesItem(response.getDate(), response.getSafeMiddleRate());
            safeLs.add(safeItem);
            
            if (min == null) {
            	min = response.getMiddleRate();
            }
            
            if (min.compareTo(response.getMiddleRate()) > 0)
            	min = response.getMiddleRate();
            
            if (min.compareTo(response.getSafeMiddleRate()) > 0)
            	min = response.getSafeMiddleRate();
        }

        configuration.addSeries(ls);  
        configuration.addSeries(safeLs);  
        
        if (min != null) {
        	 YAxis yAxis = configuration.getyAxis();
             yAxis.setTitle(new AxisTitle(""));
             yAxis.setMin(min.setScale(-2, BigDecimal.ROUND_DOWN).intValue());
             yAxis.setStartOnTick(false);
             yAxis.setShowFirstLabel(false);
        }
        
        Legend legend = configuration.getLegend();
        legend.setLayout(LayoutDirection.VERTICAL);
        legend.setAlign(HorizontalAlign.RIGHT);
        legend.setVerticalAlign(VerticalAlign.TOP);
        legend.setX(-10d);
        legend.setY(100d);
        legend.setBorderWidth(0);
        
		return chart;
	}

	private void initEvent() {
		searchBtn.addClickListener(e -> {
			if(startDateValue.getValue() == null)
				request.setDateStart(null);
			else
				request.setDateStart(startDateValue.getValue());
			
			if(endDateValue.getValue() == null)
				request.setDateEnd(null);
			else
				request.setDateEnd(endDateValue.getValue());
			
			// 搜索结果列表
			updateRMBUSD();
		});
		
		addRMBUSD.addClickListener(e -> {
			RMBUSDEditView editView = new RMBUSDEditView(context);
			editView.initData(new RMBUSD());
			editView.setWidth("400px");
			UI.getCurrent().addWindow(editView);
		});
	}
	
	public void updateRMBUSD(){
		container.removeAllItems();
		
		List<RMBUSDResponse> rmbUSDList = rmbUSDSearchService.findRMBUSDBySql(request);
		
		int i = 0;
		for (RMBUSDResponse response : rmbUSDList) {
			if (i == 0) {
				i ++;
				continue;
			}
			
			RMBUSDResponse tmp = rmbUSDList.get(i - 1);
			
			if (response.getMiddleRate() != null && tmp.getMiddleRate() != null) {
				BigDecimal variety = response.getMiddleRate().subtract(tmp.getMiddleRate());
				response.setVariety(variety);
			}
			
			if (response.getSafeMiddleRate() != null && tmp.getSafeMiddleRate() != null) {
				BigDecimal safeVariety = response.getSafeMiddleRate().subtract(tmp.getSafeMiddleRate());
				response.setSafeVariety(safeVariety);
			}
			
			i ++;
		}
		
		container.addAll(rmbUSDList);
		
		chartTableLayout.removeAllComponents();
		
		Chart varietyChart = varietyChart();
		chartTableLayout.addComponent(varietyChart);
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
		tableExport.initData("RMBUSD Report", filterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "RMBUSD_Report.xlsx"));
		xlsxDownloader.extend(export);

		filterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("RMBUSD Report", filterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "RMBUSD_Report.xlsx"));
			downloader.extend(exportBT);
		});


		return ActionLayout;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		updateRMBUSD();
	}

	@Override
	public String getPathName() {
		return "RMB-USD data list";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return RMB_USD_EXCEL_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
