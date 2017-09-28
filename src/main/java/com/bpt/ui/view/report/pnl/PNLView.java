package com.bpt.ui.view.report.pnl;

import java.math.BigDecimal;
import java.util.ArrayList;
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
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.data.Property;
import com.vaadin.data.util.IndexedContainer;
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
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.CustomTable.ColumnGenerator;

@UIScope
@SpringView(name = PNLView.PNL_VIEW)
public class PNLView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String PNL_VIEW = "PNL View";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;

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
		ProcessingData(StringConstants.PNL_QUERY);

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
		List<Object> temp=new ArrayList<Object>();
		for(Map<String,Object> data:datas){
			if(!temp.contains(data.get("id"))){
				temp.add(data.get("id"));
			}else{
				data.put("buy_sum", null);
			}
		}

		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("ship_name", String.class.getName());
		tabsMap.put("buy_counterparty", String.class.getName());
		tabsMap.put("sell_counterparty", String.class.getName());
		tabsMap.put("buy_bl_weight", BigDecimal.class.getName());
		tabsMap.put("buy_sum", BigDecimal.class.getName());
		tabsMap.put("sell_sum", BigDecimal.class.getName());
		tabsMap.put("buy_pro_amount", BigDecimal.class.getName());
		tabsMap.put("buy_adj_amount", BigDecimal.class.getName());
		tabsMap.put("buy_final_amount", BigDecimal.class.getName());
		tabsMap.put("buy_ap_amount", BigDecimal.class.getName());
		tabsMap.put("buy_p_amount", BigDecimal.class.getName());
		tabsMap.put("buy_s_amount", BigDecimal.class.getName());
		tabsMap.put("buy_sio2_amount", BigDecimal.class.getName());
		tabsMap.put("buy_h2o_amount", BigDecimal.class.getName());
		tabsMap.put("buy_al_amount", BigDecimal.class.getName());
		tabsMap.put("buy_lump_amount", BigDecimal.class.getName());
		tabsMap.put("buy_ni_amount", BigDecimal.class.getName());
		tabsMap.put("buy_size_amount", BigDecimal.class.getName());
		tabsMap.put("buy_fe_amount", BigDecimal.class.getName());
		tabsMap.put("sell_pro_amount", BigDecimal.class.getName());
		tabsMap.put("sell_adj_amount", BigDecimal.class.getName());
		tabsMap.put("sell_final_amount", BigDecimal.class.getName());
		tabsMap.put("sell_ap_amount", BigDecimal.class.getName());
		tabsMap.put("sell_p_amount", BigDecimal.class.getName());
		tabsMap.put("sell_s_amount", BigDecimal.class.getName());
		tabsMap.put("sell_sio2_amount", BigDecimal.class.getName());
		tabsMap.put("sell_h2o_amount", BigDecimal.class.getName());
		tabsMap.put("sell_al_amount", BigDecimal.class.getName());
		tabsMap.put("sell_lump_amount", BigDecimal.class.getName());
		tabsMap.put("sell_ni_amount", BigDecimal.class.getName());
		tabsMap.put("sell_size_amount", BigDecimal.class.getName());
		tabsMap.put("sell_fe_amount", BigDecimal.class.getName());

		headerEndatas.put("resource_ref", "Ref");
		headerEndatas.put("ship_name", "Ship Name");
		headerEndatas.put("buy_counterparty", "Crt Party");
		headerEndatas.put("sell_counterparty", "Regard As");
		headerEndatas.put("buy_bl_weight", "Bl Weight");
		headerEndatas.put("buy_sum", "Crt Amount");
		headerEndatas.put("sell_sum", "Sell Amount");
		headerEndatas.put("buy_pro_amount", "Crt Pro");
		headerEndatas.put("buy_adj_amount", "Crt Adj");
		headerEndatas.put("buy_final_amount", "Crt Final");
		headerEndatas.put("buy_ap_amount", "Crt AP");
		headerEndatas.put("buy_p_amount", "Crt P");
		headerEndatas.put("buy_s_amount", "Crt S");
		headerEndatas.put("buy_sio2_amount", "Crt SiO2");
		headerEndatas.put("buy_h2o_amount", "Crt H2o");
		headerEndatas.put("buy_al_amount", "Crt Al");
		headerEndatas.put("buy_lump_amount", "Crt Lump");
		headerEndatas.put("buy_ni_amount", "Crt Ni");
		headerEndatas.put("buy_size_amount", "Crt Size");
		headerEndatas.put("buy_fe_amount", "Crt Fe");
		headerEndatas.put("sell_pro_amount", "Sell Pro");
		headerEndatas.put("sell_adj_amount", "Sell Adj");
		headerEndatas.put("sell_final_amount", "Sell Final");
		headerEndatas.put("sell_ap_amount", "Sell AP");
		headerEndatas.put("sell_p_amount", "Sell P");
		headerEndatas.put("sell_s_amount", "Sell S");
		headerEndatas.put("sell_sio2_amount", " Sell SiO2");
		headerEndatas.put("sell_h2o_amount", "Sell H2o");
		headerEndatas.put("sell_al_amount", "Sell Al");
		headerEndatas.put("sell_lump_amount", "Sell Lump");
		headerEndatas.put("sell_ni_amount", "Sell Ni");
		headerEndatas.put("sell_size_amount", "Sell Size");
		headerEndatas.put("sell_fe_amount", "Sell Fe");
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
		tableExport.initData("PNL Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "PNL Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("PNL Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "PNL Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked", "serial" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"0f9e4c25-897a-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		// 设置多选查询列
		filterGenerator.setSelectFilterColumns("resource_ref", "ship_name", "buy_counterparty", "sell_counterparty");
		// 设置计算列
		filterGenerator.setCalFilterColumns("buy_sum", "sell_sum");
		// 设置报表标记
		filterGenerator.setReportMark("PNL");
		filterTable.setFilterGenerator(filterGenerator);

		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		// Summary标志
		filterTable.setColumnFooter("resource_ref", "Summary");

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
		return "PNL";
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
