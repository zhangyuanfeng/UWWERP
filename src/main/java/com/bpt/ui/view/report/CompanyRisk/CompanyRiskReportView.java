package com.bpt.ui.view.report.CompanyRisk;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ReportComment;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.derivative.DerivativeView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.UpdateFinalInvoiceWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLResponse;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.UpdateReportCommentWindow;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRequest;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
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
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.TextField;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = CompanyRiskReportView.CompanyRiskReportView)
public class CompanyRiskReportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String CompanyRiskReportView = "CompanyRiskReportView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractService contractService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private TableExport tableExport;

	private BeanItemContainer<CompanyRiskResponse> container;

	@Autowired
	private ReportCommentService reportCommentService;
	
	@Autowired
	private com.bpt.service.ContractShipmentEventService contractShipmentEventService;
	
	@PostConstruct
	public void OperationView() {

		// setLocale(new Locale("ENGLISH"));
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
		
		// 查询处理数据
		updateData();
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
		tableExport.initData("Company Risk Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "CompanyRisk_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Company Risk Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "CompanyRisk_Report.xlsx"));
			downloader.extend(exportBT);
		});
		

		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55934d-4178-11e7-8868-115056be5fdf");

		filterTable.setSizeFull();
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns( "company", "regards", "paymentMode","profitCenter","invoiceStatus");
		filterTable.setFilterGenerator(rfg);
		filterTable.setFilterBarVisible(true);
		
		container = new BeanItemContainer<>(CompanyRiskResponse.class);;
		filterTable.setContainerDataSource(container);
		
	
		filterTable.setColumnHeader("resourceRef", "资源号");
		filterTable.setColumnHeader("regards", "Regards As");
		filterTable.setColumnHeader("profitCenter", "Profit Center");
		filterTable.setColumnHeader("ship", "船名");
		filterTable.setColumnHeader("role", "进口/出口");
		filterTable.setColumnHeader("offerParty", "报盘方");
		filterTable.setColumnHeader("offerDate", "报盘日");
		filterTable.setColumnHeader("company", "合同方");
		filterTable.setColumnHeader("signDueDate", "最晚签合同日");
		filterTable.setColumnHeader("signDate", "合同签订日");
		filterTable.setColumnHeader("signdiff", "合同签订时间差(日)");
		filterTable.setColumnHeader("paymentMode", "结算方式");
		filterTable.setColumnHeader("ttDueDate", "最晚TT首款日");
		filterTable.setColumnHeader("lcParty", "信用证方");
		filterTable.setColumnHeader("lcDueDate", "最晚收证日");
		filterTable.setColumnHeader("lcIssueDate", "实际收证日");
		filterTable.setColumnHeader("lcdiff", "收证时间差(日)");
		filterTable.setColumnHeader("paymentParty", "结算方");
		filterTable.setColumnHeader("remain", "未结金额(- is AP)");
		filterTable.setColumnHeader("invoiceRef", "发票号");
		filterTable.setColumnHeader("invoiceStatus", "状态");
		filterTable.setColumnHeader("paymentDueDate", "最晚结算日");
		filterTable.setColumnHeader("paydate", "结算日");
		filterTable.setColumnHeader("paydiff", "结算时间差(日)");
		filterTable.setColumnHeader("obl", "提单回收");

		filterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					CompanyRiskResponse item = (CompanyRiskResponse) event.getItemId();
					Contract contract = contractService.findById(item.getContractId());
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
				}

			}
		});
		
		filterTable.setVisibleColumns("resourceRef", "regards","profitCenter", "ship", "role", "offerParty","offerDate", 
				"company","signDueDate","signDate","signdiff","paymentMode", "ttDueDate", "lcParty", "lcDueDate", "lcIssueDate","lcdiff","paymentParty",
				"remain","invoiceRef", "invoiceStatus","paymentDueDate", "paydate","paydiff","obl");
		
		
		return filterTable;
	}
	

	public void updateData() {
		// 获取所需数据
		List<CompanyRiskResponse> companyRiskResponse = reportService.findCompanyRiskMapObj(StringConstants.CompanyRisk_Report_Query);
		
		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(companyRiskResponse);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Comapny Risk Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return CompanyRiskReportView;
	}

	@Override
	public String getParentViewName() {
		return DerivativeView.DERIVATIVE_VIEW;
	}

}
