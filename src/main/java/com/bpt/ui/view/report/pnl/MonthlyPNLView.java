package com.bpt.ui.view.report.pnl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;
import com.bpt.service.ContractresourceService;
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
import com.vaadin.v7.shared.ui.datefield.Resolution;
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
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.VerticalLayout;

@UIScope
@SpringView(name = MonthlyPNLView.PNL_VIEW)
public class MonthlyPNLView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String PNL_VIEW = "Monthly PNL View";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private DateField monthField;
	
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

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());
		
		// 查询处理数据
		ProcessingData(StringConstants.MONTHLY_PNL_QUERY);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		monthField = new DateField();
		monthField.addStyleName("erp-form-control erp-pull-right");
		monthField.setResolution(Resolution.MONTH);
		
		Date date = new Date();
		GregorianCalendar gcLast = (GregorianCalendar) Calendar.getInstance();
		gcLast.setTime(date);
		gcLast.add(Calendar.MONTH, -1);
		gcLast.set(Calendar.DAY_OF_MONTH, 1);
		monthField.setValue(gcLast.getTime());
		
		mainLayout.addComponent(monthField);

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			ProcessingData(StringConstants.MONTHLY_PNL_QUERY);
			pagedFilterTable.refreshRowCache();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}
	
	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		
		Date monthDate = monthField.getValue();
		
		String month = new Integer(monthDate.getMonth()+1).toString();
		
		String year = new Integer(monthDate.getYear()+1900).toString();
		
		datas = reportService.findMonthlyPNL(fileName,month,year);
		for (Map<String, Object> data : datas) {
			
			BigDecimal ex;
			BigDecimal im;
			
			String unit = null;
			
			if(data.get("UNIT")!=null) {
				unit = data.get("UNIT").toString();
			}
			
			if (data.get("Sell_Weight") != null && data.get("BL_Weight") != null) {
				if (data.get("BL_DMT") != null) {
					BigDecimal BL_DMTAmount = new BigDecimal(data.get("BL_DMT").toString());
					BL_DMTAmount = BL_DMTAmount
							.multiply((new BigDecimal(data.get("Sell_Weight").toString()))
									.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP))
							.setScale(2, RoundingMode.HALF_UP);
					data.put("BL_DMT", BL_DMTAmount);
				}
				if (data.get("ImportAmount") != null) {
					BigDecimal immportAmount = new BigDecimal(data.get("ImportAmount").toString());
					immportAmount = immportAmount
							.multiply((new BigDecimal(data.get("Sell_Weight").toString()))
									.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP))
							.setScale(2, RoundingMode.HALF_UP);
					data.put("ImportAmount", immportAmount);
				}
				if (data.get("ImportAmount_Forcast") != null) {
					BigDecimal ImportAmountForcast = new BigDecimal(data.get("ImportAmount_Forcast").toString());
					ImportAmountForcast = ImportAmountForcast
							.multiply((new BigDecimal(data.get("Sell_Weight").toString()))
									.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP))
							.setScale(2, RoundingMode.HALF_UP);
					data.put("ImportAmount_Forcast", ImportAmountForcast);
				}
				if (data.get("Market_Amount") != null) {
					BigDecimal MarketAmount = new BigDecimal(data.get("Market_Amount").toString());
					MarketAmount = MarketAmount
							.multiply((new BigDecimal(data.get("Sell_Weight").toString()))
									.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP))
							.setScale(2, RoundingMode.HALF_UP);
					data.put("Market_Amount", MarketAmount);
				}
				if (data.get("BL_Weight") != null) {
					BigDecimal BL_Amount = new BigDecimal(data.get("Sell_Weight").toString());
					data.put("BL_Weight", BL_Amount);
				}
			}

			if (data.get("ImportAmount") != null && (new BigDecimal(data.get("ImportAmount").toString())).compareTo(new BigDecimal("0")) > 0 &&
					(data.get("BuyQPEnd")== null || ((Date)data.get("BuyQPEnd")).before(new Date()))
			){
				im = new BigDecimal(data.get("ImportAmount").toString());
			}else if(data.get("BL_DMT") != null && (new BigDecimal(data.get("BL_DMT").toString())).compareTo(new BigDecimal("0")) > 0
					&& data.get("BuyMTD") != null && (new BigDecimal(data.get("BuyMTD").toString())).compareTo(new BigDecimal("20")) > 0
			){
				BigDecimal unitPrice = new BigDecimal(0);
				BigDecimal weight = new BigDecimal(0);
				BigDecimal wmtweight = new BigDecimal(0);
				if(data.get("BuyFreight") != null && (new BigDecimal(data.get("BuyFreight").toString())).compareTo(new BigDecimal("0")) > 0) {
					 unitPrice = new BigDecimal(data.get("BuyMTD").toString()).add(new BigDecimal(data.get("BuyFreight").toString()));
				}else {
					 unitPrice = new BigDecimal(data.get("BuyMTD").toString());
				}
				if(	data.get("Sell_Weight") != null && (new BigDecimal(data.get("Sell_Weight").toString())).compareTo(new BigDecimal("0")) > 0) {
					weight = new BigDecimal(data.get("BL_DMT").toString()).multiply((new BigDecimal(data.get("Sell_Weight").toString()))
							.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP));
					
					wmtweight = new BigDecimal(data.get("Sell_Weight").toString());
				}else {
					weight = new BigDecimal(data.get("BL_DMT").toString());
					wmtweight = new BigDecimal(data.get("BL_Weight").toString());
				}
				
				if(unit!=null && unit.equalsIgnoreCase("155")) {
					im = unitPrice.multiply(weight).setScale(2, RoundingMode.HALF_UP);
				}else {
					im = unitPrice.multiply(wmtweight).setScale(2, RoundingMode.HALF_UP);
				}
			} else if (data.get("ImportAmount") != null && (new BigDecimal(data.get("ImportAmount").toString())).compareTo(new BigDecimal("0")) > 0) {
				im = new BigDecimal(data.get("ImportAmount").toString());
			} else if (data.get("ImportAmount_Forcast") != null && (new BigDecimal(data.get("ImportAmount_Forcast").toString())).compareTo(new BigDecimal("0")) > 0) {
				im = new BigDecimal(data.get("ImportAmount_Forcast").toString());
			} else {
				data.put("PNL", null);
				continue;
			}
			
			if (data.get("ExportAmount") != null
					&& (new BigDecimal(data.get("ExportAmount").toString())).compareTo(new BigDecimal("0")) > 0 &&
					(data.get("SellQPEnd")== null || ((Date)data.get("SellQPEnd")).before(new Date()))) {
				ex = new BigDecimal(data.get("ExportAmount").toString());
			} else if(data.get("BL_DMT") != null && (new BigDecimal(data.get("BL_DMT").toString())).compareTo(new BigDecimal("0")) > 0
				&& data.get("SellMTD") != null && (new BigDecimal(data.get("SellMTD").toString())).compareTo(new BigDecimal("20")) > 0
				&& data.get("Sell_Weight") != null && (new BigDecimal(data.get("Sell_Weight").toString())).compareTo(new BigDecimal("0")) > 0) {
				if(unit!=null && unit.equalsIgnoreCase("155")) {
					ex = new BigDecimal(data.get("BL_DMT").toString()).multiply( new BigDecimal(data.get("SellMTD").toString()).multiply((new BigDecimal(data.get("Sell_Weight").toString()))
						.divide(new BigDecimal(data.get("BL_Weight").toString()), 8, RoundingMode.HALF_UP)));
				}else {
					ex = new BigDecimal(data.get("SellMTD").toString()).multiply(new BigDecimal(data.get("Sell_Weight").toString()));
				}
			} else if (data.get("ExportAmount") != null
					&& (new BigDecimal(data.get("ExportAmount").toString())).compareTo(new BigDecimal("0")) > 0) {
				ex = new BigDecimal(data.get("ExportAmount").toString());
			}  else if (data.get("ExportAmount_Forcast") != null && (new BigDecimal(data.get("ExportAmount_Forcast").toString())).compareTo(new BigDecimal("0")) > 0) {
				ex = new BigDecimal(data.get("ExportAmount_Forcast").toString());
			} else if (data.get("Market_Amount") != null) {
				ex = new BigDecimal(data.get("Market_Amount").toString());
			} else {
				data.put("PNL", null);
				continue;
			}

			data.put("PNL", ex.subtract(im));
			
//			BigDecimal importPrice = new BigDecimal(data.get("BuyMTD").toString());
//			BigDecimal exportPrice = new BigDecimal(data.get("SellMTD").toString());
//			BigDecimal sellWeight = new BigDecimal(data.get("Sell_Weight").toString());
//			BigDecimal importAmount = importPrice.multiply(sellWeight);
//			BigDecimal exportAmount = exportPrice.multiply(sellWeight);
//			
//			data.put("ImportAmount", importAmount);
//			data.put("ExportAmount", exportAmount);
//			data.put("PNL", exportAmount.subtract(importAmount));
		}
		container.removeAllItems();
		container.addAll(datas);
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
		tableExport.initData("Monthly PNL Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Monthly PNL Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Monthly PNL Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Monthly PNL Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String resourceId = (String) item.getItemProperty("resource_ref").getValue();
					Contractresource contractresouce = contractresourceService.findByResourceRef(resourceId);
					if (contractresouce.getContract().getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					}
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"798e420f-4f72-11e8-9959-0894ef052003");
		filterTable.setSizeFull();
		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		// 设置多选查询列
		filterGenerator.setSelectFilterColumns("resource_ref", "ship_name", "Regard_As", "Sell_To");
		// 设置计算列
		filterGenerator.setCalFilterColumns("ImportAmount", "ExportAmount", "PNL");
		filterTable.setFilterGenerator(filterGenerator);

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		// Summary标志
		filterTable.setColumnFooter("resource_ref", "Summary");

		tabsMap.put("COST_CONTER", String.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("ship_name", String.class.getName());
		tabsMap.put("Regard_As", String.class.getName());
		tabsMap.put("BL_Weight", BigDecimal.class.getName());
		tabsMap.put("BL_DMT", BigDecimal.class.getName());
		tabsMap.put("BL_DATE", Date.class.getName());
		tabsMap.put("FE", BigDecimal.class.getName());
		tabsMap.put("Buy_Price", String.class.getName());
		tabsMap.put("Sell_To", String.class.getName());
		tabsMap.put("Sell_Weight", BigDecimal.class.getName());
		tabsMap.put("Sell_Price", String.class.getName());
		tabsMap.put("BuyMTD", BigDecimal.class.getName());
		tabsMap.put("SellMTD", BigDecimal.class.getName());
		tabsMap.put("BuyQPStart", Date.class.getName());
		tabsMap.put("BuyQPEnd", Date.class.getName());
		tabsMap.put("SellQPStart", Date.class.getName());
		tabsMap.put("SellQPEnd", Date.class.getName());
		tabsMap.put("ImportAmount", BigDecimal.class.getName());
		tabsMap.put("ExportAmount", BigDecimal.class.getName());
		tabsMap.put("PNL", BigDecimal.class.getName());
		tabsMap.put("CommodityName", String.class.getName());
		tabsMap.put("CommodityDescription", String.class.getName());
		tabsMap.put("LoadMoisture", BigDecimal.class.getName());

		headerEndatas.put("COST_CONTER", "团队");
		headerEndatas.put("resource_ref", "Ref");
		headerEndatas.put("ship_name", "Ship Name");
		headerEndatas.put("Regard_As", "Buy From");
		headerEndatas.put("BL_Weight", "BL Weight");
		headerEndatas.put("BL_DMT", "BL DMT");
		headerEndatas.put("BL_Date", "BL Date");
		headerEndatas.put("FE", "FE");
		headerEndatas.put("Buy_Price", "Buy Price");
		headerEndatas.put("Sell_To", "Sell To");
		headerEndatas.put("Sell_Weight", "Sell Weight");
		headerEndatas.put("Sell_Price", "Sell Price");
		headerEndatas.put("BuyMTD", "Buy Price-MTD");
		headerEndatas.put("SellMTD", "Sell Price-MTD");
		headerEndatas.put("BuyQPStart", "QP Start-Buy");
		headerEndatas.put("BuyQPEnd", "QP End-Buy");
		headerEndatas.put("SellQPStart", "QP Start-Sell");
		headerEndatas.put("SellQPEnd", "QP End-Sell");
		headerEndatas.put("ImportAmount", "ImportAmount");
		headerEndatas.put("ExportAmount", "ExportAmount");
		headerEndatas.put("PNL", "PNL");
		headerEndatas.put("CommodityName", "Resource Name");
		headerEndatas.put("CommodityDescription", "Resource Group");
		headerEndatas.put("LoadMoisture", "H2O");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}		
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Monthly PNL";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return PNL_VIEW;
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
