package com.bpt.ui.view.report.trReport;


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

import com.bpt.entity.ContractPayment;
import com.bpt.entity.PersonalizeConfigure;
import com.bpt.entity.ReportComment;
import com.bpt.entity.TrustReceipt;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.excel.ExcelView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.ui.view.finance.payment.UpdatePayMentWindow;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.vesselMovement.VesselLaycanResponse;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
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
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = TRReportView.TRReportView)
public class TRReportView extends CustomComponent implements BaseView{
	private static final long serialVersionUID = 1L;
	public final static String TRReportView = "TRReportView";
	
	@Autowired
	private ReportService reportService;
	@Autowired
	private TrustReceiptService trService;
	@Autowired
	private ApplicationContext context;
	
	@Autowired
	private ReportCommentService reportCommentService;
	
	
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

	private ErpIndexedContainer container;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	@PostConstruct
	public void TRReportView() {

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

		setSizeFull();
		setCompositionRoot(mainLayout);
		
		// 查询处理数据
		updateData();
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
		tableExport.initData("TR Data Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "TRReportView.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("TR Data Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "TRReportView.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
	
	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55234d-52514-33e7-8868-115056be5fdf");

		filterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns( "bank_name");
		// rfg.setFilterItems(filterItems);
		filterTable.setFilterGenerator(rfg);

		filterTable.setFilterBarVisible(true);
			
		tabsMap.put("id", Integer.class.getName());
		tabsMap.put("bank_name", String.class.getName());
		tabsMap.put("vessl", String.class.getName());
		tabsMap.put("tr_expire_type", String.class.getName());
		tabsMap.put("event_date", Date.class.getName());
		tabsMap.put("tr_expire_days", Integer.class.getName());
		tabsMap.put("tr_date", Date.class.getName());
		tabsMap.put("tr_expire_date", String.class.getName());
		tabsMap.put("expire_date", Date.class.getName());
		tabsMap.put("comment", String.class.getName());
		tabsMap.put("action", String.class.getName());

		headerEndatas.put("id", "id");
		headerEndatas.put("bank_name", "银行");
		headerEndatas.put("vessl", "Vessl");
		headerEndatas.put("tr_expire_type", "DueDate类型");
		headerEndatas.put("event_date", "DueDate计算起点");
		headerEndatas.put("tr_expire_days", "DueDate天数");
		headerEndatas.put("tr_date", "TR Taken");
		headerEndatas.put("tr_expire_date", "Max Tenor");
		headerEndatas.put("expire_date", "Max Tenor Date");
		headerEndatas.put("comment", "Comment");
		headerEndatas.put("action", "Action");
		
		filterTable.addGeneratedColumn("comment", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Item obj = (Item) source.getItem(itemId);
				String key_comment = (String) obj.getItemProperty("comment").getValue();
				String key_Name = obj.getItemProperty("id").getValue().toString();
				
				if(key_comment == null){
					key_comment = "";
				}
				
				TextField button = new TextField();
				button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "TR Report";
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, key_Name);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(key_Name);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					NotificationUtil.success("Report Comment Update Success.");
					obj.getItemProperty("comment").setValue(button.getValue());
				});
				return button;
			}
		});
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Item obj = (Item) source.getItem(itemId);
				Integer key_Name = (Integer) obj.getItemProperty("id").getValue();
							
				Button editBtn = new Button("Update");
				editBtn.addStyleName("link");
				editBtn.addClickListener(e -> {
					ContractPayment payment = new ContractPayment();
					payment.setId(key_Name);
					TrustReceipt tr = trService.findByContractPayment(payment);
					UpdatePayMentWindow window = context.getBean(UpdatePayMentWindow.class);
					window.initData(tr);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);				
					window.addCloseListener(e1->{
						updateData();
					});
				});
				
				return editBtn;
			}
		});
			
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		filterTable.setVisibleColumns("bank_name","vessl","tr_expire_type","event_date","tr_expire_days","tr_date","tr_expire_date","expire_date","comment","action");

		return filterTable;
	}
	
	public void updateData() {
		// 获取所需数据
		datas = reportService.findMapObj(StringConstants.TRDUEDATE_Report_Query);

		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		//每次进入的时候刷新数据
		updateData();
	}

	@Override
	public String getPathName() {
		return "TR DUEDATE Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return TRReportView;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
}
