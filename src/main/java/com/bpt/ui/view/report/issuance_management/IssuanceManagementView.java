package com.bpt.ui.view.report.issuance_management;

import java.math.BigDecimal;
import java.util.Date;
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
import com.bpt.ui.component.CustFileDownloader;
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
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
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
@SpringView(name = IssuanceManagementView.ISSUANCE_MANAGEMENT_VIEW)
public class IssuanceManagementView extends CustomComponent implements BaseView {
	public final static String ISSUANCE_MANAGEMENT_VIEW = "L/C Management View";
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


	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.ISSUANCE_MANAGEMENT_Query);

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
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		tabsMap.put("due_date", Date.class.getName());
		tabsMap.put("request_latest_issue_date", Date.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("bene", String.class.getName());
		tabsMap.put("price", String.class.getName());
		tabsMap.put("amount", BigDecimal.class.getName());
		tabsMap.put("tolerance", String.class.getName());
		tabsMap.put("vessel_mov", String.class.getName());
		tabsMap.put("vessel_name", String.class.getName());
		tabsMap.put("quantity", BigDecimal.class.getName());
		tabsMap.put("userid", String.class.getName());
		tabsMap.put("buyer", String.class.getName());
		tabsMap.put("issuingBank", String.class.getName());
		tabsMap.put("status", String.class.getName());
		
		headerEndatas.put("request_latest_issue_date", "L/C REQUEST LATEST ISSUE DATE");
		headerEndatas.put("due_date", "L/C DUE DATE");
		headerEndatas.put("resource_ref", "RESOURCES REF");
		headerEndatas.put("bene", "L/C BENEFICIARY");
		headerEndatas.put("price", "PRICE");
		headerEndatas.put("amount", "AMOUNT");
		headerEndatas.put("tolerance", "L/C TOLERANCE");
		headerEndatas.put("vessel_mov", "VSL NAME");
		headerEndatas.put("vessel_name", "VSL MOVEMENT");
		headerEndatas.put("quantity", "QUANTITY");
		headerEndatas.put("userid", "OPERATOR");
		headerEndatas.put("buyer", "BUYER");
		headerEndatas.put("issuingBank", "BANK");
		headerEndatas.put("status", "L/C STATUS");
		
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
		tableExport.initData("B/L Issuance Management", pagedFilterTable);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(new StreamResource(tableExport, "B/L Issuance Management.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("B/L Issuance Management", pagedFilterTable);

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "B/L Issuance Management.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("resource_ref").getValue();
					Contract contract = contractService.findByContractId(contractId);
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

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b80a9deb-8979-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		ErpFilterGenerator blFilterGenerator = new ErpFilterGenerator();
		blFilterGenerator.setSelectFilterColumns("resource_ref","buyer","userid","vessel_name", "issuingBank","status");
		filterTable.setFilterGenerator(blFilterGenerator);
		ErpIndexedContainer container = new ErpIndexedContainer(tabsMap);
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
		return "B/L Issuance Management";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return ISSUANCE_MANAGEMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
