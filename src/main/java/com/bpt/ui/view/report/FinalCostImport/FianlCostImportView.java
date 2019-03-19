package com.bpt.ui.view.report.FinalCostImport;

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
@SpringView(name = FianlCostImportView.FianlCost_Import_VIEW)
public class FianlCostImportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String FianlCost_Import_VIEW = "FianlCost Report-Import";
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
		ProcessingData(StringConstants.FinalCost_IMPORT);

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
		
		for (Map<String, Object> data : datas) {
			BigDecimal ex = new BigDecimal("0");
			BigDecimal im;
			if(data.get("Role").toString().equals("1")){
				im = new BigDecimal(data.get("Total").toString());
				String ref = data.get("Res_No.").toString();
				for (Map<String, Object> data2 : datas) {
					if(data.get("Role").toString().equals("2")&&data.get("Res_No.").toString().equals(ref)){
						ex = ex.add(new BigDecimal(data2.get("Total").toString()));
					}
				}
				if(ex.compareTo(new BigDecimal("0"))>0){
					data.put("PNL", ex.subtract(im));
				}
			}
		}
		tabsMap.put("Latest_Time", Date.class.getName());
		tabsMap.put("Crt_No.", String.class.getName());
		tabsMap.put("Res_No.", String.class.getName());
		tabsMap.put("Crt_Party", String.class.getName());
		tabsMap.put("Commodity", String.class.getName());
		tabsMap.put("Vesl", String.class.getName());
		tabsMap.put("pro_Inv", BigDecimal.class.getName());
		//tabsMap.put("pro_Bal", String.class.getName());
		tabsMap.put("pa_Inv", BigDecimal.class.getName());
		tabsMap.put("pa_Bal", BigDecimal.class.getName());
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
		tabsMap.put("other_Inv_Status", String.class.getName());
		tabsMap.put("fianl_unit", String.class.getName());
		tabsMap.put("PNL", BigDecimal.class.getName());

		headerEndatas.put("Latest_Time", "最新变动日期");
		headerEndatas.put("Crt_No.", "合同号");
		headerEndatas.put("Res_No.", "资源号");
		headerEndatas.put("Crt_Party", "进口卖方");
		headerEndatas.put("Commodity", "品种");
		headerEndatas.put("Vesl", "船名");
		headerEndatas.put("pro_Inv", "首款总货值");
		headerEndatas.put("pa_Inv", "PA总货值");
		headerEndatas.put("pa_Bal", "PA发票金额");
		headerEndatas.put("pa_LC", "PA信用证");
		headerEndatas.put("pa_REAL", "PA付款");
		headerEndatas.put("final_LC", "尾款信用证");
		headerEndatas.put("final_REAL", "尾款付款");
		headerEndatas.put("final_Inv", "尾款总货值");
		headerEndatas.put("final_Bal", "尾款发票金额");
		headerEndatas.put("fd_Inv", "运费差");
		headerEndatas.put("fd_Inv_Status", "运费差状态");
		headerEndatas.put("laytime_Inv", "滞速遣");
		headerEndatas.put("laytime_Inv_Status", "滞速遣状态");
		headerEndatas.put("OTHERCOST", "其他费用");
		headerEndatas.put("other_Inv_Status", "其他费用状态");
		headerEndatas.put("fianl_unit", "尾款单价");
		headerEndatas.put("PNL", "PNL");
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

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Final Cost Report-Import.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Final Cost Report-Import.xlsx"));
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
				"c8d2af1e-0d42-11e8-9a79-0894ef04d72b");
		filterTable.setSizeFull();

		ErpFilterGenerator settlementImportFilterGenerator = new ErpFilterGenerator();
		settlementImportFilterGenerator.setSelectFilterColumns("Crt_No.", "Res_No.", "Crt_Party","Commodity");
		filterTable.setFilterGenerator(settlementImportFilterGenerator);

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		container.addAll(datas);
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Final Cost Report-Import";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return FianlCost_Import_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
