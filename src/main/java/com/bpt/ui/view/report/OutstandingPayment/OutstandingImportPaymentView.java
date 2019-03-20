package com.bpt.ui.view.report.OutstandingPayment;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;
import com.bpt.entity.Contract;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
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
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = OutstandingImportPaymentView.OUTIMPORTPAYMENT_VIEW)
public class OutstandingImportPaymentView extends CustomComponent implements BaseView {
	public final static String OUTIMPORTPAYMENT_VIEW = "OutImportPaymentView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private ErpIndexedContainer container;
	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.OUTIMPORT_PAYMENT_Query);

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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		// 获取所需数据
		String sql = reportService.getSQL(fileName);
		
		sql += " and ( c.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = c.profit_center_id or team_id = c.cost_center ) )";
		datas = reportService.findMapObjBySQL(sql);
		// 处理数据 获得所有列名
		tabsMap.put("CONTRACTREF", String.class.getName());
		tabsMap.put("RESOURCEREF", String.class.getName());
		tabsMap.put("COMPANYNAME", String.class.getName());
		tabsMap.put("COMMODITYNAME", String.class.getName());
		tabsMap.put("QTY", BigDecimal.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("PROPRICE", BigDecimal.class.getName());
		tabsMap.put("PROAMOUNT", BigDecimal.class.getName());
		tabsMap.put("PAYMENTDUE", String.class.getName());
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
		tableExport.initData("OutStanding Import Payment Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "OutStandingImportPayment_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("OutStanding Import Payment Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "OutStandingImportPayment_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("CONTRACTREF").getValue();
					Contract contract = contractService.findByContractId(contractId);
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
					view.setSelectedTab(view.getLcSheet());
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"7ba6c66a-8eef-11e7-8868-005056be5fdf");
		filterTable.setFilterBarVisible(true);
		filterTable.setSizeFull();

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("CONTRACTREF", "RESOURCEREF","COMMODITYNAME");
		filterTable.setFilterGenerator(erpFilterGenerator);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		// 以后就这样更新数据
		container.addAll(datas);
		return filterTable;
	}


	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return StringConstants.OUTIMPORTPAYMENT_REPORT;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return OUTIMPORTPAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
