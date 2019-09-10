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
@SpringView(name = InvoiceOverDueView.InvoiceOverDueView)
public class InvoiceOverDueView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String InvoiceOverDueView = "InvoiceOverDueView";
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
		ProcessingData(StringConstants.InvoiceOverDue);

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

		tabsMap.put("team_name", String.class.getName());
		tabsMap.put("company_name", String.class.getName());
		tabsMap.put("FI_AP", BigDecimal.class.getName());
		tabsMap.put("FI_AR", BigDecimal.class.getName());
		tabsMap.put("DN_AP", BigDecimal.class.getName());
		tabsMap.put("DN_AR", BigDecimal.class.getName());
		tabsMap.put("CN_AP", BigDecimal.class.getName());
		tabsMap.put("CN_AR", BigDecimal.class.getName());
		tabsMap.put("FA_AP", BigDecimal.class.getName());
		tabsMap.put("FA_AR", BigDecimal.class.getName());
		tabsMap.put("CI_AP", BigDecimal.class.getName());
		tabsMap.put("CI_AR", BigDecimal.class.getName());
		tabsMap.put("LT_AP", BigDecimal.class.getName());
		tabsMap.put("LT_AR", BigDecimal.class.getName());
		tabsMap.put("F_AP", BigDecimal.class.getName());
		tabsMap.put("F_AR", BigDecimal.class.getName());
		tabsMap.put("TOTAL_SCORE", BigDecimal.class.getName());
		

		headerEndatas.put("team_name", "Profit Center");
		headerEndatas.put("company_name", "Company");
		headerEndatas.put("FI_AP", "FI_AP");
		headerEndatas.put("FI_AR", "FI_AR");
		headerEndatas.put("DN_AP", "DN_AP");
		headerEndatas.put("DN_AR", "DN_AR");
		headerEndatas.put("CN_AP", "CN_AP");
		headerEndatas.put("CN_AR", "CN_AR");
		headerEndatas.put("FA_AP", "FA_AP");
		headerEndatas.put("FA_AR", "FA_AR");
		headerEndatas.put("CI_AP", "CI_AP");
		headerEndatas.put("CI_AR", "CI_AR");
		headerEndatas.put("LT_AP", "LT_AP");
		headerEndatas.put("LT_AR", "LT_AR");
		headerEndatas.put("F_AP", "F_AP");
		headerEndatas.put("F_AR", "F_AR");
		headerEndatas.put("TOTAL_SCORE", "TOTAL_SCORE");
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
		tableExport.initData("Invoice Over Due Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "Invoice Over Due.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Invoice Over Due Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "Invoice Over Due.xlsx"));
			downloader.extend(exportBT);
		});

		
		return ActionLayout;
	}

	@SuppressWarnings({ "unchecked"})
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"c36368db-c5c3-11e7-8fad-00ff8261ec34");
		filterTable.setSizeFull();
		ErpFilterGenerator filterGenerator = new ErpFilterGenerator();
		// 设置多选查询列uy
		filterGenerator.setSelectFilterColumns("team_name","company_name");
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
		return "InvoiceOverDueView";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return InvoiceOverDueView;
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
