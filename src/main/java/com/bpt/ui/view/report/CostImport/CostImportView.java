package com.bpt.ui.view.report.CostImport;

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
import com.bpt.service.ContractService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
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
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = CostImportView.Cost_Import_VIEW)
public class CostImportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String Cost_Import_VIEW = "Cost Report-Import";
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
		ProcessingData(StringConstants.Cost_IMPORT);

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
	}

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		datas = reportService.findMapObj(fileName);
		tabsMap.put("Crt_No.", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("Regard_As", String.class.getName());
		tabsMap.put("Invoice_Party", String.class.getName());
		tabsMap.put("Commodity_CN", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("BL_Date", Date.class.getName());
		tabsMap.put("BL_Qty", BigDecimal.class.getName());
		tabsMap.put("Qty(DMT)", BigDecimal.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("PrePaid_Inv", BigDecimal.class.getName());
		tabsMap.put("PrePaid_Inv_Status", String.class.getName());
		tabsMap.put("pro_Inv", BigDecimal.class.getName());
		tabsMap.put("pro_Inv_Status", String.class.getName());
		tabsMap.put("pa_Inv", BigDecimal.class.getName());
		tabsMap.put("pa_Inv_Status", String.class.getName());
		tabsMap.put("pa_LC", String.class.getName());
		tabsMap.put("pa_REAL", String.class.getName());
		tabsMap.put("final_Inv", BigDecimal.class.getName());
		tabsMap.put("final_Inv_Status", String.class.getName());
		tabsMap.put("final_LC", String.class.getName());
		tabsMap.put("final_REAL", String.class.getName());
		tabsMap.put("fd_Inv", BigDecimal.class.getName());
		tabsMap.put("fd_Inv_Status", String.class.getName());
		tabsMap.put("laytime_Inv", BigDecimal.class.getName());
		tabsMap.put("laytime_Inv_Status", String.class.getName());
		tabsMap.put("OTHERCOST", BigDecimal.class.getName());
		tabsMap.put("Unsettled_Cost", BigDecimal.class.getName());
		tabsMap.put("TotalSettled_Value", BigDecimal.class.getName());
		tabsMap.put("Outstanding", BigDecimal.class.getName());
		tabsMap.put("QPStartTime", Date.class.getName());
		tabsMap.put("QPEndTime", Date.class.getName());
		tabsMap.put("importInvWarning", String.class.getName());
		tabsMap.put("importInvDueDate", String.class.getName());

		headerEndatas.put("Crt_No.", "Crt No.");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Crt_Party", "Crt Party");
		headerEndatas.put("Regard_As", "Regard As");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("Commodity_CN", "Commodity CN");
		headerEndatas.put("Commodity", "Commodity");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("BL_Qty", "BL Qty");
		headerEndatas.put("Qty(DMT)", "Qty(DMT)");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("PrePaid_Inv", "PrePaid Inv");
		headerEndatas.put("PrePaid_Inv_Status", "PrePaid Status");
		headerEndatas.put("pro_Inv", "Pro Inv");
		headerEndatas.put("pro_Inv_Status", "Pro Status");
		headerEndatas.put("pa_Inv", "PA Inv");
		headerEndatas.put("pa_Inv_Status", "PA Status");
		headerEndatas.put("pa_LC", "PA信用证");
		headerEndatas.put("pa_REAL", "PA付款");
		headerEndatas.put("final_LC", "尾款信用证");
		headerEndatas.put("final_REAL", "尾款付款");
		headerEndatas.put("final_Inv", "Final Inv");
		headerEndatas.put("final_Inv_Status", "Final Status");
		headerEndatas.put("fd_Inv", "FD");
		headerEndatas.put("fd_Inv_Status", "FD Status");
		headerEndatas.put("laytime_Inv", "LAYTIME");
		headerEndatas.put("laytime_Inv_Status", "LAYTIME Status");
		headerEndatas.put("OTHERCOST", "OTHERCOST");
		headerEndatas.put("Unsettled_Cost", "Unsettled other Cost");
		headerEndatas.put("TotalSettled_Value", "TotalSettled Value");
		headerEndatas.put("Outstanding", "Outstanding");
		headerEndatas.put("QPStartTime", "QPStartTime");
		headerEndatas.put("QPEndTime", "QPEndTime");
		headerEndatas.put("importInvWarning", "Import Inv Warning");
		headerEndatas.put("importInvDueDate", "Import Inv Due Date");
	}

	/**
	 * 导出按钮
	 * 
	 * @return
	 */
	@SuppressWarnings({ "serial" })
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

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Cost Report-Import.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Cost Report-Import.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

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
				"8600f9f8-b4b5-11e7-9a79-0894ef04d72b");
		filterTable.setSizeFull();

		ErpFilterGenerator settlementImportFilterGenerator = new ErpFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("Crt_No.", "Res_No.", "Crt_Party", "Regard_As",
				"Invoice_Party", "Commodity_CN", "Commodity","pro_Inv_Status","pa_Inv_Status","final_Inv_Status",
				"fd_Inv_Status","fd_Inv_Status","laytime_Inv_Status");
		settlementImportFilterGenerator.setCalFilterColumns("PrePaid_Inv", "pro_Inv", "pa_Inv", "final_Inv", "fd_Inv",
				"laytime_Inv", "OTHERCOST", "Unsettled_Cost", "TotalSettled_Value", "Outstanding");
		filterTable.setFilterGenerator(settlementImportFilterGenerator);

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		// Summary标志
		filterTable.setColumnFooter("Crt_No.", "Summary");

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
		return "Cost Report-Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return Cost_Import_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
