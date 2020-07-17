package com.bpt.ui.view.excel.tradeinfo;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.TradeRecord;
import com.bpt.service.RMBTradeInfoService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.ExtendedBaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.excel.tradeRecord.AddTradeRecordCNWindow;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TradeInfoDailyReport.RMB_TRADEINFO_REPORT)
public class TradeInfoDailyReport extends ExtendedBaseView{

	public final static String RMB_TRADEINFO_REPORT = "RMBTradeInfoReportView";
	
	@Autowired
	private ApplicationContext context;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private BeanItemContainer<TradeInfoResponse> container;
	
	@Autowired
	private RMBTradeInfoService tradeInfoService;
	
	private TableExport tableExport;
	
	@PostConstruct
	public void init() {
		setSizeFull();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		
		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);

		mainLayout.addComponent(buildActionLayout());
		
		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b42904f3-2950-11e7-3268-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("profitCenter","tradeDate", "commodityName","buyer","port");
		
		contractFilterGenerator.setCalFilterColumns("qty","profit");
		
		filterTable.setFilterGenerator(contractFilterGenerator);
		
		container = new BeanItemContainer<TradeInfoResponse>(TradeInfoResponse.class);
		filterTable.setContainerDataSource(container);
		
		filterTable.setColumnHeader("profitCenter", "团队");
		filterTable.setColumnHeader("resourceRef", "资源号");
		filterTable.setColumnHeader("commodityName", "品名");
		filterTable.setColumnHeader("tradeDate", "交易日");
		filterTable.setColumnHeader("buyer", "买家");
		filterTable.setColumnHeader("port", "港口");
		filterTable.setColumnHeader("rmbPrice", "人民币价格");
		filterTable.setColumnHeader("rate", "汇率");
		filterTable.setColumnHeader("usdPrice", "美元价格");
		filterTable.setColumnHeader("importPrice", "进口成本");
		filterTable.setColumnHeader("qty", "交易量");
		filterTable.setColumnHeader("water", "水");
		filterTable.setColumnHeader("profit", "利润");
		filterTable.setColumnHeader("action", "Action");
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TradeInfoResponse elementData = (TradeInfoResponse) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				Integer id =  elementData.getId();
				
				RMBTradeInfo tradeInfo = tradeInfoService.findById(id);
				
				Button editBtn = new Button(StringConstants.EDIT);
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				
				editBtn.addClickListener(e -> {
					TradeInfoEditWindows window = context.getBean(TradeInfoEditWindows.class);
					window.initData(tradeInfo);
					UI.getCurrent().addWindow(window);
					
					window.addCloseListener(e1->{
						refresh();
					});
				});
				
				ConfirmButton cancelBtn = new ConfirmButton(StringConstants.DELETE,
						StringConstants.DELETE);
				cancelBtn.addStyleName("link");
				horLayout.addComponent(cancelBtn);
				cancelBtn.addClickListener(e -> {
					tradeInfoService.delete(tradeInfo);
					refresh();
				});
				return horLayout;
			}
		});
		
		filterTable.setVisibleColumns("profitCenter", "resourceRef", "commodityName", "tradeDate", "buyer",
				"port", "rmbPrice", "rate", "usdPrice", "importPrice", "qty", "water", "profit","action");
		
		return filterTable;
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
		tableExport.initData("RMB Trade Info", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "RMB Trade Info.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("RMB Trade Info", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "RMB Trade Info.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		if (isAccessible()) {
			refresh();
		} else {
			setCompositionRoot(new Label("You have no access to this view."));
		}
	}

	public void refresh() {
		container.removeAllItems();
		List<TradeInfoResponse> respondList = tradeInfoService.queryTradeInfo();
		container.addAll(respondList);
	}
	
	
	@Override
	public String getPathName() {
		return "RMB Trade Data Import ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_EXCEL_O;
	}

	@Override
	public String getViewName() {
		return RMB_TRADEINFO_REPORT;
	}

	@Override
	public String getParentViewName() {
		return ExcelView.EXCEL_VIEW;
	}

}
