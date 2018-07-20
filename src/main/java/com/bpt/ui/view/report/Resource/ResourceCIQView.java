package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.util.Date;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contractresource;

import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRequest;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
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
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = ResourceCIQView.RESOURCECIQ_VIEW)
public class ResourceCIQView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RESOURCECIQ_VIEW = "ResourceCIQView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;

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
	/**
	 * 元素集合
	 */
	private List<Map<String, Object>> elementDatas = null;

	private TableExport tableExport;

	private ResourceReportRespond resourceReportRespond;

	private ErpIndexedContainer container;

	@PostConstruct
	public void OperationView() {
		resourceReportRespond = new ResourceReportRespond();

		// setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();


		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		initEvent();
		setSizeFull();
		setCompositionRoot(mainLayout);
		
		// 查询处理数据
		updateData();
	}


	private void initEvent() {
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

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Resource_CIQReport.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Resource_CIQReport.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String resourceId = (String) item.getItemProperty("SCTRREF").getValue();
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

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55934d-8978-11e7-8868-150336cd5fdf");

		filterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("SELLER", "COST_CONTER", "SCTRREF", "GRADE");
		// rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
	
		tabsMap.put("COST_CONTER", String.class.getName());
		tabsMap.put("SCTRREF", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("COMGROUP", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		tabsMap.put("IS_OLDENDORFF_SHIP", String.class.getName());
		tabsMap.put("VESSELMOV", String.class.getName());
		tabsMap.put("ISSUE_DATE", Date.class.getName());
		tabsMap.put("SELL_Laycan_Date", String.class.getName());
		tabsMap.put("portName", String.class.getName());
		tabsMap.put("SELLER", String.class.getName());
		tabsMap.put("IMPORT_QTY", BigDecimal.class.getName());
		tabsMap.put("FE", BigDecimal.class.getName());
		tabsMap.put("SI", BigDecimal.class.getName());
		tabsMap.put("AL", BigDecimal.class.getName());
		tabsMap.put("P", BigDecimal.class.getName());
		tabsMap.put("S", BigDecimal.class.getName());
		tabsMap.put("Moisture", BigDecimal.class.getName());
		tabsMap.put("ELEMENT_STAGE", String.class.getName());
		tabsMap.put("ciq_fe", BigDecimal.class.getName());
		tabsMap.put("ciq_si", BigDecimal.class.getName());
		tabsMap.put("ciq_al", BigDecimal.class.getName());
		tabsMap.put("ciq_p", BigDecimal.class.getName());
		tabsMap.put("ciq_s", BigDecimal.class.getName());
		tabsMap.put("ciq_h2o", BigDecimal.class.getName());
		tabsMap.put("resouce_month", String.class.getName());

		headerEndatas.put("COST_CONTER", "团队");
		headerEndatas.put("SCTRREF", "资源号");
		headerEndatas.put("GRADE", "品名");
		headerEndatas.put("COMGROUP", "大类");
		headerEndatas.put("IMPORT_QTY", "进口量");
		headerEndatas.put("portName", "船名");
		headerEndatas.put("VESSELMOV", "船动态");
		headerEndatas.put("DISPORT", "卸港");
		headerEndatas.put("ISSUE_DATE", "提单日");
		headerEndatas.put("SELLER", "上家");
		headerEndatas.put("SELL_Laycan_Date", "装期");

		headerEndatas.put("FE", "FE");
		headerEndatas.put("SI", "SI");
		headerEndatas.put("AL", "AL");
		headerEndatas.put("P", "P");
		headerEndatas.put("S", "S");
		headerEndatas.put("Moisture", "H2O");
		headerEndatas.put("ELEMENT_STAGE", "指标阶段");
		headerEndatas.put("ciq_fe", "CIQ FE");
		headerEndatas.put("ciq_si", "CIQ SI");
		headerEndatas.put("ciq_al", "CIQ AL");
		headerEndatas.put("ciq_p", "CIQ P");
		headerEndatas.put("ciq_s", "CIQ S");
		headerEndatas.put("ciq_h2o", "CIQ H2O");
		headerEndatas.put("resouce_month", "资源月份");
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		// 添加自定义列，为了给字段设置颜色，哎哟我去。
		filterTable.addGeneratedColumn("VESSEL_NAME", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Object vesselName = obj.getItemProperty("VESSEL_NAME").getValue();
				Object isOldendorffShip = obj.getItemProperty("IS_OLDENDORFF_SHIP").getValue();
				if (vesselName == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
				if (isOldendorffShip.equals("1")) {
					buffer.append("<font style=\"color:red;\">");
					buffer.append(vesselName);
					buffer.append("</font>");
				} else {
					buffer.append(vesselName);
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

	//	container.addAll(datas);
		return filterTable;
	}

	public void updateData() {
		// 获取所需数据
		datas = reportService.findMapObj(StringConstants.RESOURCE_CIQ_Report_Query);
		elementDatas = reportService.findMapObj(StringConstants.ELEMENT_Report_Query);

		List<Object> tempMap = new ArrayList<Object>();
		Map<String,BigDecimal> importQtyMap = new LinkedHashMap<String,BigDecimal>();
		
		for (Map<String, Object> dMap : datas) {		
			// 遍历元素数据
			for (Map<String, Object> eMap : elementDatas) {
				if (dMap.get("ID").equals(eMap.get("ID"))) {
					if (dMap.get("ID").equals(eMap.get("ID"))) {
						if (eMap.get("CODE") != null && eMap.get("VALUE")!=null) {
							dMap.put(eMap.get("CODE").toString(), new BigDecimal(eMap.get("VALUE").toString()));
							dMap.put("ELEMENT_STAGE", eMap.get("STAGE"));
						}
					}
				}
			}
		}
		
		
		Comparator<Map<String, Object>> comp = (Map<String, Object> a, Map<String, Object> b) -> {
			String aRef = a.get("ID").toString();
			String bRef = b.get("ID").toString();
		    return bRef.compareTo(aRef);
		};
		
		datas.sort(comp);

		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Resource Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RESOURCECIQ_VIEW;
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

	public ResourceReportRespond getResourceReportRespond() {
		return resourceReportRespond;
	}

	public void setResourceReportRespond(ResourceReportRespond resourceReportRespond) {
		this.resourceReportRespond = resourceReportRespond;
	}

}
