package com.bpt.ui.view.report.SettlementImport;

import java.math.BigDecimal;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.elementvalue.ElementValueWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = SettlementImportView.Settlement_Import_VIEW)
public class SettlementImportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String Settlement_Import_VIEW = "Settlement Report-Import";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;

	private ErpIndexedContainer container;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.Settlement_IMPORT);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		HorizontalLayout actionLayout = new HorizontalLayout();
		actionLayout.setSpacing(true);
		actionLayout.addStyleName("erp-pull-right");
		mainLayout.addComponent(actionLayout);

		Button elementValueBtn = new Button(StringConstants.ELEMENT_VALUE);
		actionLayout.addComponent(elementValueBtn);
		elementValueBtn.addStyleName("erp-btn erp-primary");
		elementValueBtn.addClickListener((e) -> {
			Window window = context.getBean(ElementValueWindow.class);
			UI.getCurrent().addWindow(window);
		});

		Button refreshBtn = new Button(StringConstants.Refresh);
		actionLayout.addComponent(refreshBtn);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary");
		refreshBtn.addClickListener(e -> {
			container.removeAllItems();
			datas = reportService.findMapObj(StringConstants.Settlement_IMPORT);
			container.addAll(datas);
			pagedFilterTable.refreshRowCache();
			
		});

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		tabsMap.put("Crt_No.", String.class.getName());
		tabsMap.put("Crt_Type", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Profit_Center", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("regardAs", String.class.getName());
		tabsMap.put("Invoice_Party", String.class.getName());
		tabsMap.put("Commodity_CN", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("BL_Date", Date.class.getName());
		tabsMap.put("BL_Qty", BigDecimal.class.getName());
		tabsMap.put("Qty(DMT)", BigDecimal.class.getName());
		tabsMap.put("Fe", BigDecimal.class.getName());
		tabsMap.put("H2O", BigDecimal.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("MAX_LC", BigDecimal.class.getName());
		tabsMap.put("LC_Expired", Date.class.getName());
		tabsMap.put("Pro_Price", BigDecimal.class.getName());
		tabsMap.put("MTD_Price", BigDecimal.class.getName());
		tabsMap.put("Final_Price", BigDecimal.class.getName());
		tabsMap.put("Settled_Value", BigDecimal.class.getName());
		tabsMap.put("Est_Outstanding", BigDecimal.class.getName());
		tabsMap.put("Est_PA", BigDecimal.class.getName());
		tabsMap.put("LC_OutSide_Amount", BigDecimal.class.getName());
		tabsMap.put("Est_Price", BigDecimal.class.getName());
		tabsMap.put("qp_start_time", Date.class.getName());
		tabsMap.put("qp_end_time", Date.class.getName());
		tabsMap.put("nor_date", Date.class.getName());
		tabsMap.put("Inovice", String.class.getName());
		tabsMap.put("InoviceStatus", String.class.getName());
		tabsMap.put("InoviceAmount", String.class.getName());

		headerEndatas.put("Crt_No.", "Crt No.");
		headerEndatas.put("Crt_Type", "Crt Type");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Profit_Center", "Profit Center");
		headerEndatas.put("Crt_Party", "Crt Party");
		headerEndatas.put("regardAs", "regardAs");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("Commodity_CN", "Commodity CN");
		headerEndatas.put("Commodity", "Commodity");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("BL_Qty", "BL Qty");
		headerEndatas.put("Qty(DMT)", "Qty(DMT)");
		headerEndatas.put("Fe", "Fe");
		headerEndatas.put("H2O", "H2O");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("MAX_LC", "MAX LC Value");
		headerEndatas.put("LC_Expired", "LC Expired");
		headerEndatas.put("Pro_Price", "Pro Price");
		headerEndatas.put("MTD_Price", "MTD Price");
		headerEndatas.put("Final_Price", "Final Price");
		headerEndatas.put("Settled_Value", "Settled Value");
		headerEndatas.put("Est_Outstanding", "Est Outstanding");
		headerEndatas.put("Est_PA", "Est PA Value");
		headerEndatas.put("LC_OutSide_Amount", "LC OutSide Amount");
		headerEndatas.put("Est_Price", "Est Price");
		headerEndatas.put("qp_start_time", "QP Start Date");
		headerEndatas.put("qp_end_time", "QP End Date");
		headerEndatas.put("nor_date", "Nor Date");
		headerEndatas.put("Inovice", "Inovice");
		headerEndatas.put("InoviceStatus", "Inovice Status");
		headerEndatas.put("InoviceAmount", "Inovice Amount");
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
		tableExport.initData("Resource Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Settlement Report-Import.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "Settlement Report-Import.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractid = (String) item.getItemProperty("Crt_No.").getValue();
					Contract contract = contractService.findByContractId(contractid);
					if (contract.getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contract);
					}
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"64da5589-8978-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();

		SettlementImportFilterGenerator settlementImportFilterGenerator = new SettlementImportFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("Crt_No.","Commodity_CN", "Commodity","Profit_Center","regardAs","Invoice_Party");
		filterTable.setFilterGenerator(settlementImportFilterGenerator);

		filterTable.setFilterBarVisible(true);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		// 格式化ISSUE_DATE日期
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		filterTable.addGeneratedColumn("BL_Date", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Object d = container.getContainerProperty(itemId, columnId).getValue();
				if (d != null) {
					Date elementData = (Date) d;
					return formatter.format(elementData);
				} else {
					return "";
				}
			}
		});
		container.addAll(datas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Settlement Report-Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return Settlement_Import_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
