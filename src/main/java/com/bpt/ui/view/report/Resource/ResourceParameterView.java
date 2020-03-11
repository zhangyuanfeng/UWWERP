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
@SpringView(name = ResourceParameterView.RESOURCEPARAMETER_VIEW)
public class ResourceParameterView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RESOURCEPARAMETER_VIEW = "ResourceParameterView";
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
	/**
	 * 指标集合
	 */
	private List<Map<String, Object>> paramenterDatas = null;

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
		
		// 查询处理数据
		updateData();
		
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		initEvent();
		setSizeFull();
		setCompositionRoot(mainLayout);
		

		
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
		tableExport.initData("Resource Paramenter Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Resource_PARAMETERReport.xlsx"));
		xlsxDownloader.extend(export);
		
		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource Paramenter Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Resource_PARAMETERReport.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"aefwr4d-8978-11e7-8868-araw36cd5fdf");

		filterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("SELLER", "COST_CONTER", "resource_ref", "GRADE");
		// rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
	
		return filterTable;
	}

	public void updateData() {
		
		paramenterDatas = reportService.findMapObj(StringConstants.RESOURCE_IRONPARAMETER_Report_Query);
		
		String sql = "select cr.id,cr.resource_ref,com.cn_name GRADE,cr.ship VESSEL_NAME,company.company_name SELLER,company_team.team_name COST_CONTER,";
		
		tabsMap.clear();
		
		tabsMap.put("COST_CONTER", String.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("GRADE", String.class.getName());
		tabsMap.put("SELLER", String.class.getName());
		tabsMap.put("VESSEL_NAME", String.class.getName());
		
		headerEndatas.clear();

		headerEndatas.put("COST_CONTER", "团队");
		headerEndatas.put("resource_ref", "资源号");
		headerEndatas.put("GRADE", "品名");
		headerEndatas.put("SELLER", "上家");
		headerEndatas.put("VESSEL_NAME", "船名");
		
		for (Map<String, Object> pMap : paramenterDatas) {		
			String pName = pMap.get("name").toString();		
			sql = sql + " Max(IF(a.name = '"+pName+"',a.value,null)) AS '"+pName+"' ,";
			
			tabsMap.put(pName, BigDecimal.class.getName());
			headerEndatas.put(pName, pName);
		}
		
		container = new ErpIndexedContainer(tabsMap);
		
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			pagedFilterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

		pagedFilterTable.setContainerDataSource(container);
		
		//这样就去掉可最后一个逗号
		sql = sql.substring(0,sql.length() -1);
		
		sql = sql + "from contractresource cr  "+
				" LEFT JOIN contract c on cr.contract_id = c.id   "+
				" LEFT JOIN company ON company.id = c.counterparty_id "+
				" LEFT JOIN company_team ON company_team.id = c.profit_center_id "+
				" LEFT JOIN contract_status cs on cs.id = c.status_id  "+
				" LEFT JOIN commodity com on com.id = cr.commodity_id  "+
				" LEFT JOIN (select contractresource_id,CONCAT(stage,' ',index_code) name,id,ROUND(AVG(value),4) value from   "+
				" (select contractresource_id,price_index.index_code,price_index.id,price_index.index_type_id,`value`,  "+
				" CASE WHEN component_value_stage like '%Load%' then 'Load' ELSE  "+
				" CASE WHEN component_value_stage like '%Disport%' then 'CIQ' END END stage  "+
				" from resource_component  "+
				" LEFT JOIN price_index on resource_component.component_id = price_index.id  "+
				" WHERE (component_value_stage like '%Load%' OR component_value_stage like '%Disport%') "+
				" AND component_id not in (4,8,15,16) and contractresource_id is not null and value is not null and value > 0) rc  "+
				" GROUP BY contractresource_id,index_code,stage) a on a.contractresource_id = cr.id "+
				" WHERE cs.active_resource_flag != -1 and com.group_id in (23,24,25) "+
				" and c.role_id = 1 and a.id is not null Group by cr.id " ;
		
		datas = reportService.findMapObjBySQL(sql);
			
		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Resource Parameter Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RESOURCEPARAMETER_VIEW;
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
