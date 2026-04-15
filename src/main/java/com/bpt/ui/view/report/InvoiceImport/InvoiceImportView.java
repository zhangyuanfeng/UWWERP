package com.bpt.ui.view.report.InvoiceImport;

import java.math.BigDecimal;
import java.util.Collection;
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
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property;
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
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = InvoiceImportView.InvoiceImport_VIEW)
public class InvoiceImportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String InvoiceImport_VIEW = "Invoice Report-Import View";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;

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
	private ErpIndexedContainer container;
	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.INVOICE_IMPORT);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();
		
		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e->{
			container.removeAllItems();
			String sql = reportService.getSQL(StringConstants.INVOICE_IMPORT);
			
			sql += " where ( t.trader_id = '" + getCurrentUser().getId() + "' OR "
					+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
					+ " um.team_id = 1 or um.team_id = 3 or um.team_id = t.profit_center_id or team_id = t.cost_center ) )"
					+ " GROUP BY t.invoice_ref";
			datas = reportService.findMapObjBySQL(sql);
			container.addAll(datas);
		});
		mainLayout.addComponent(refreshBtn);

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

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
		String sql = reportService.getSQL(fileName);
		
		sql += " where ( t.trader_id = '" + getCurrentUser().getId() + "' OR "
				+ getCurrentUser().getId() + " in (select um.user_id from user_memeber um WHERE "
				+ " um.team_id = 1 or um.team_id = 3 or um.team_id = t.profit_center_id or team_id = t.cost_center ) )"
				+ " GROUP BY t.invoice_ref";
		datas = reportService.findMapObjBySQL(sql);

		tabsMap.put("Crt_No.", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("Regard_As", String.class.getName());
		tabsMap.put("Invoice_Party", String.class.getName());
		tabsMap.put("Supplier_Inv", String.class.getName());
		tabsMap.put("Commodity_CN", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("BL_Date", Date.class.getName());
		tabsMap.put("BL_Qty", BigDecimal.class.getName());
		tabsMap.put("Price", String.class.getName());
		tabsMap.put("Inv_No.", String.class.getName());
		tabsMap.put("Inv_Type", String.class.getName());
		tabsMap.put("Inv_Date", Date.class.getName());
		tabsMap.put("Status", String.class.getName());
		tabsMap.put("Inv_Value", BigDecimal.class.getName());
		tabsMap.put("Settled_Value", BigDecimal.class.getName());
		tabsMap.put("Settled_Date", String.class.getName());
		tabsMap.put("Payment_Mode", String.class.getName());
		tabsMap.put("Outstanding", BigDecimal.class.getName());
		tabsMap.put("fd_amount", BigDecimal.class.getName());
		tabsMap.put("laytime_amount", BigDecimal.class.getName());
		tabsMap.put("Due_In_Days", Integer.class.getName());

		headerEndatas.put("Crt_No.", "Crt No.");
		headerEndatas.put("Res_No.", "Res No.");
		headerEndatas.put("Crt_Party", "Crt Party");
		headerEndatas.put("Regard_As", "Regard As");
		headerEndatas.put("Invoice_Party", "Invoice Party");
		headerEndatas.put("Supplier_Inv", "Supplier Inv No");
		headerEndatas.put("Commodity_CN", "Commodity CN");
		headerEndatas.put("Commodity", "Commodity");
		headerEndatas.put("Vesl", "Vesl");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("BL_Qty", "BL Qty");
		headerEndatas.put("Price", "Price");
		headerEndatas.put("Inv_No.", "Inv No.");
		headerEndatas.put("Inv_Type", "Inv Type");
		headerEndatas.put("Inv_Date", "Inv Date");
		headerEndatas.put("Status", "Status");
		headerEndatas.put("Inv_Value", "Inv Value");
		headerEndatas.put("Settled_Value", "Settled Value");
		headerEndatas.put("Settled_Date", "Settled Date");
		headerEndatas.put("Payment_Mode", "Payment Mode");
		headerEndatas.put("Outstanding", "Outstanding");
		headerEndatas.put("fd_amount", "FD Value");
		headerEndatas.put("laytime_amount", "LayTime Value");
		headerEndatas.put("Due_In_Days", "Due In Days");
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
				new StreamResource(tableExport, "Invoice Report-Import.xlsx"));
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
					new StreamResource(tableExport, "Invoice Report-Import.xlsx"));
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
						view.setSelectedTab(view.getContractInvoiceView());
					}
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"0f9e4c25-897a-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		InvoiceImportFilterGenerator invoiceImportFilterGenerator = new InvoiceImportFilterGenerator();
		// 设置多选查询列
		invoiceImportFilterGenerator.setSelectFilterColumns("Crt_No.", "Res_No.", "Regard_As", "Commodity_CN", "Commodity");
		// 设置计算列
		invoiceImportFilterGenerator.setCalFilterColumns("Inv_Value", "Outstanding");
		filterTable.setFilterGenerator(invoiceImportFilterGenerator);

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
		filterTable.addGeneratedColumn("Inv_Date", new ColumnGenerator() {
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
		// 格式化Inv_Value
		filterTable.addGeneratedColumn("Inv_Value", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Object value = container.getContainerProperty(itemId, columnId).getValue();
				if (value != null) {
					BigDecimal elementData = (BigDecimal) value;
					return elementData.toString();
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
		return "Invoice Report-Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return InvoiceImport_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

	/**
	 * remove List中的元素
	 * 
	 * @param list
	 * @param target
	 */
	public static void removeList(List<Map<String, Object>> list, Map<String, Object> target) {
		for (int i = list.size() - 1; i >= 0; i--) {
			Map<String, Object> item = list.get(i);
			if (target.equals(item)) {
				list.remove(item);
			}
		}
	}
}
