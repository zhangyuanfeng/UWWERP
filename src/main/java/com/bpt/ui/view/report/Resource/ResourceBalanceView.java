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
import com.bpt.entity.ReportComment;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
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
import com.bpt.util.NotificationUtil;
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
import com.vaadin.ui.TextField;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = ResourceBalanceView.RESOURCEBALANCE_VIEW)
public class ResourceBalanceView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RESOURCEBALANCE_VIEW = "ResourceBalanceView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ReportCommentService reportCommentService;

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
		tableExport.initData("Resource QP Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Resource_QPReport.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Resource QP Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Resource_QPReport.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"rr5415234d-1448-23e7-8868-150336cd5fdf");

		filterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("profit_center", "description");
		// rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
	
		tabsMap.put("id", Integer.class.getName());
		tabsMap.put("profit_center", String.class.getName());
		tabsMap.put("contract_id", String.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("role", String.class.getName());
		tabsMap.put("ship", String.class.getName());
		tabsMap.put("company_name", String.class.getName());
		tabsMap.put("company_name_cn", String.class.getName());
		tabsMap.put("cn_name", String.class.getName());
		tabsMap.put("description", String.class.getName());
		tabsMap.put("issue_date", Date.class.getName());
		tabsMap.put("weight", BigDecimal.class.getName());
		tabsMap.put("price_short_form", String.class.getName());
		tabsMap.put("qp_start_time", Date.class.getName());
		tabsMap.put("qp_end_time", Date.class.getName());
		tabsMap.put("Outstanding", BigDecimal.class.getName());
		tabsMap.put("payAmount", BigDecimal.class.getName());
		tabsMap.put("comments", String.class.getName());

		headerEndatas.put("profit_center", "团队");
		headerEndatas.put("contract_id", "合同号");
		headerEndatas.put("resource_ref", "资源号");
		headerEndatas.put("cn_name", "品名");
		headerEndatas.put("description", "大类");
		headerEndatas.put("issue_date", "提单日");
		headerEndatas.put("weight", "数量");
		headerEndatas.put("role", "买卖");
		headerEndatas.put("ship", "船名");
		headerEndatas.put("company_name", "对手方");
		headerEndatas.put("company_name_cn", "RegardAs");
		headerEndatas.put("price_short_form", "价格");
		headerEndatas.put("qp_start_time", "QP Start");
		headerEndatas.put("qp_end_time", "QP End");
		headerEndatas.put("Outstanding", "预估应收款");
		headerEndatas.put("payAmount", "已收款");
		headerEndatas.put("comments", "备注");
		
		filterTable.addGeneratedColumn("comments", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Item obj = (Item) source.getItem(itemId);
				String key_comment = (String) obj.getItemProperty("comments").getValue();
				if(key_comment == null){
					key_comment = "";
				}
				
				TextField button = new TextField();
				button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "Resource Balance Report";
					String resourceId = ((Integer) obj.getItemProperty("id").getValue()).toString();
					
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, resourceId);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(resourceId);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					obj.getItemProperty("comments").setValue(button.getValue());
					NotificationUtil.success("Report Comment Update Success.");
				});
				return button;
			}
		});

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

	//	container.addAll(datas);
		return filterTable;
	}

	public void updateData() {
		// 获取所需数据
		datas = reportService.findMapObj(StringConstants.RESOURCE_QP_Balance_Query);

		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Resource Balance Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RESOURCEBALANCE_VIEW;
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
