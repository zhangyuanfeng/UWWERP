package com.bpt.ui.view.report.RiskResource;

import java.math.BigDecimal;
import java.util.ArrayList;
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
import com.bpt.entity.Contractresource;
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
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@UIScope
@SpringView(name = RiskResourceView.RiskResourceView)
public class RiskResourceView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RiskResourceView = "RiskResourceView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ApplicationContext context;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private ErpIndexedContainer container;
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
	private List<Map<String, Object>> sellDatas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.RiskResource);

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

		tabsMap.put("ContractId", String.class.getName());
		tabsMap.put("Department", String.class.getName());
		tabsMap.put("ResourceRef", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("Buy", String.class.getName());
		tabsMap.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("SellQty", BigDecimal.class.getName());
		tabsMap.put("ResourceName", String.class.getName());
		tabsMap.put("ResourceGrp", String.class.getName());
		tabsMap.put("Disport", String.class.getName());
		tabsMap.put("Laycan_Date", String.class.getName());
		tabsMap.put("VesselMov", String.class.getName());
		tabsMap.put("BuyPrice", BigDecimal.class.getName());
		tabsMap.put("MktPrice", BigDecimal.class.getName());
		tabsMap.put("RMBPrice", BigDecimal.class.getName());
		tabsMap.put("Sell", String.class.getName());
		tabsMap.put("SellPrice", String.class.getName());
		tabsMap.put("SellLC", String.class.getName());
		tabsMap.put("BuyPriceForm", String.class.getName());
		tabsMap.put("SellPriceForm", String.class.getName());
		

		headerEndatas.put("ContractId", "合同号");
		headerEndatas.put("Department", "部门");
		headerEndatas.put("Buy", "上家");
		headerEndatas.put("ResourceRef", "资源号");
		headerEndatas.put("ResourceName", "品名");
		headerEndatas.put("VESSEL_NAME", "船名");
		headerEndatas.put("VesselMov", "船动态");
		headerEndatas.put("ResourceGrp", "资源类型");
		headerEndatas.put("Laycan_Date", "船期");
		headerEndatas.put("BuyPrice", "采购价");
		headerEndatas.put("MktPrice", "市值");
		headerEndatas.put("RMBPrice", "人民币市值");
		headerEndatas.put("SellLC", "下家开证");
		headerEndatas.put("SellPrice", "销售价");
		headerEndatas.put("BuyPriceForm", "定价模式_S");
		headerEndatas.put("SellPriceForm", "定价模式_B");
		headerEndatas.put("Sell", "下家");
		headerEndatas.put("SellQty", "可销售量");
		headerEndatas.put("Disport", "卸港");
		headerEndatas.put("IMPORT_QTY", "总量");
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
		tableExport.initData("Contract Execute Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Contract Execute Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Contract Execute Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "Contract Execute Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractid = (String) item.getItemProperty("ContractId").getValue();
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

	@SuppressWarnings({ "unchecked"})
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"c36368db-c5c3-11e7-8fad-00ff8261ec34");
		filterTable.setSizeFull();
		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		// 设置多选查询列
		filterGenerator.setSelectFilterColumns("ResourceRef", "Buy", "VESSEL_NAME", "Sell");
		filterTable.setFilterGenerator(filterGenerator);
		filterTable.setFilterBarVisible(true);
		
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
		return "RiskResource";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RiskResourceView;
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
