package com.bpt.ui.view.report.OutstandingPayment;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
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
import com.bpt.entity.ReportComment;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.remindtask.RemindTaskResponse;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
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
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = OutstandingTTPaymentView.OutstandingTTPayment_VIEW)
public class OutstandingTTPaymentView extends CustomComponent implements BaseView  {
	public final static String OutstandingTTPayment_VIEW = "OutstandingTTPaymentView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ReportCommentService reportCommentService;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	/**
	 * 英文标题集合
	 */
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();
	
	private ErpIndexedContainer container;
	
	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();

	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;
	
	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.OUTSTANDING_TTPAYMENT_Query);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);
		mainLayout.addComponent(buildActionLayout());

		// setContent(mainLayout);
		setSizeFull();
		setCompositionRoot(mainLayout);
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	
	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		// 获取所需数据
		String sql = reportService.getSQL(fileName);
		
		datas = reportService.findMapObjBySQL(sql);
		// 处理数据 获得所有列名

		
		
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
		tableExport.initData("OutStanding TT Inovice Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "OutStandingTTInovice_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("OutStanding TT Inovice Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "OutStandingTTInovice_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"7ba6c66a-8eef-12e7-8468-005356115fdf");
		filterTable.setFilterBarVisible(true);
		filterTable.setSizeFull();

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("team_name", "resource_ref","Crt_Type", "company_name","company_name_cn");
		erpFilterGenerator.setCalFilterColumns("amount");
		filterTable.setFilterGenerator(erpFilterGenerator);
		filterTable.setFilterBarVisible(true);
		filterTable.setFooterVisible(true);
		
		tabsMap.put("team_name", String.class.getName());
		tabsMap.put("role", String.class.getName());
		tabsMap.put("Crt_Type", String.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("company_name_cn", String.class.getName());
		tabsMap.put("company_name", String.class.getName());
		tabsMap.put("ship", String.class.getName());
		tabsMap.put("issue_date", Date.class.getName());
		tabsMap.put("userid", String.class.getName());
		tabsMap.put("invoice_ref", String.class.getName());
		tabsMap.put("amount", BigDecimal.class.getName());
		tabsMap.put("payment_status", String.class.getName());
		tabsMap.put("name", String.class.getName());
		tabsMap.put("invoice_date", Date.class.getName());
		tabsMap.put("payment_due_date", Date.class.getName());
		tabsMap.put("qp_start_time", Date.class.getName());
		tabsMap.put("qp_end_time", Date.class.getName());
		tabsMap.put("update_time", Date.class.getName());
		tabsMap.put("description", String.class.getName());
		tabsMap.put("comments", String.class.getName());
		
		headerEndatas.put("team_name", "Profit Center");
		headerEndatas.put("role", "Buy/Sell");
		headerEndatas.put("Crt_Type", "Crt Type");
		headerEndatas.put("resource_ref", "Resource Ref");
		headerEndatas.put("company_name_cn", "Regards As");
		headerEndatas.put("company_name", "Invoice Party");
		headerEndatas.put("ship", "Vesl");
		headerEndatas.put("issue_date", "BL Date");
		headerEndatas.put("userid","PIC");
		headerEndatas.put("invoice_ref","Invoice Ref");
		headerEndatas.put("amount", "Invoice Amount");
		headerEndatas.put("payment_status", "Payment Status");
		headerEndatas.put("name", "Invoice Type");
		headerEndatas.put("invoice_date","Invoice Date");
		headerEndatas.put("payment_due_date", "Payment Due Date");
		headerEndatas.put("qp_start_time", "QP Start");
		headerEndatas.put("qp_end_time", "QP End");
		headerEndatas.put("update_time", "Est Payment Due Date");
		headerEndatas.put("description", "Commodity Group");
		headerEndatas.put("comments", "Comment");

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container); 
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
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
					String reportName = "UnSettle TTInvoice";
					String invoiceRef = (String) obj.getItemProperty("invoice_ref").getValue();
					
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, invoiceRef);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(invoiceRef);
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
		
		// 添加自定义列，为了给字段设置颜色，哎哟我去。
		filterTable.addGeneratedColumn("update_time", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Date updateTime = (Date) obj.getItemProperty("update_time").getValue();
				String description = (String) obj.getItemProperty("description").getValue();
				String invoiceType = (String) obj.getItemProperty("name").getValue();
				if (updateTime == null) {
					return null;
				}
				
				int dayadd = 0;
				
				if(description == null) {
					dayadd = 0 ; 
				}else if(description.equalsIgnoreCase("VALE巴西")||
						description.equalsIgnoreCase("BHP澳洲")) {
					dayadd = 30 ; 
				}else if(description.equalsIgnoreCase("ATLAS澳洲")||
						description.equalsIgnoreCase("CSN巴西")||
						description.equalsIgnoreCase("印尼铁矿")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 0 ; 
					}else {
						dayadd = 30 ; 
					}
				}else if(description.equalsIgnoreCase("力拓澳洲")) {
					dayadd = 7 ; 
				}else if(description.equalsIgnoreCase("南非KBH")||
						description.equalsIgnoreCase("卡拉拉澳洲")||
						description.equalsIgnoreCase("印度球团")||
						description.equalsIgnoreCase("铬矿")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 0 ; 
					}else {
						dayadd = 7 ; 
					}
				}else if(description.equalsIgnoreCase("PMI澳洲")||
						description.equalsIgnoreCase("磁铁矿")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 0 ; 
					}else {
						dayadd = 9 ; 
					}
				}else if(description.equalsIgnoreCase("英美资源")||
						description.equalsIgnoreCase("煤炭")||
						description.equalsIgnoreCase("印度粉块")||
						description.equalsIgnoreCase("乌克兰铁矿")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 0 ; 
					}else {
						dayadd = 10 ; 
					}
				}else if(description.equalsIgnoreCase("智利铁矿")||
						description.equalsIgnoreCase("PMC南非")||
						description.equalsIgnoreCase("锰矿")||
						description.equalsIgnoreCase("sedibeng南非")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 0 ; 
					}else {
						dayadd = 14 ; 
					}
				}else if(description.equalsIgnoreCase("托克巴西")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 7 ; 
					}else {
						dayadd = 5 ; 
					}
				}else if(description.equalsIgnoreCase("加拿大铁矿")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 14 ; 
					}else {
						dayadd = 9 ; 
					}
				}else if(description.equalsIgnoreCase("FMG澳洲")) {
					if(invoiceType.equalsIgnoreCase("Adjustment Invoice")) {
						dayadd = 20 ; 
					}else {
						dayadd = 14 ; 
					}
				}else if(description.equalsIgnoreCase("ROY澳洲")) {
					dayadd = 20 ; 
				}
				
				Calendar c = Calendar.getInstance();
				c.setTime(updateTime);
				c.add(Calendar.DATE, dayadd);  // number of days to add
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				return sdf.format(c.getTime());
			}
		});

		// 以后就这样更新数据
		container.addAll(datas);
		return filterTable;
	}


	@Override
	public String getPathName() {
		return StringConstants.OUTTTPAYMENT_REPORT;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return OutstandingTTPayment_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
