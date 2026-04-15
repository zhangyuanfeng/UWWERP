package com.bpt.ui.view.report.vesselMovement;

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

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ReportComment;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.UpdateFinalInvoiceWindow;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLResponse;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.UpdateReportCommentWindow;
import com.bpt.ui.view.report.Resource.ResourceFilterGenerator;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRequest;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.BeanItemContainer;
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
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.TextField;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@UIScope
@SpringView(name = VesselLaycanReportView.VesselLaytime_VIEW)
public class VesselLaycanReportView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String VesselLaytime_VIEW = "VesselLaytimeView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	
	private MenuBar statusMenuBar;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private String searchStatus;

	private TableExport tableExport;

	private BeanItemContainer<VesselLaycanResponse> container;

	@Autowired
	private ReportCommentService reportCommentService;
	
	@PostConstruct
	public void OperationView() {

		// setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();
		
		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);
		
		searchStatus = "Pending";

		for (MenuItem it : statusMenuBar.getItems()) {
			if(it.getText().equalsIgnoreCase(searchStatus)){
				it.setChecked(true);
			}else{
				it.setChecked(false);
			}
		}
		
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
		tableExport.initData("Vessel Laycan Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "VesselLaycan_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();
			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Vessel Laycan Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "VesselLaycan_Report.xlsx"));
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
				"ef55934d-4178-11e7-8868-115056be5fdf");

		filterTable.setSizeFull();
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns( "costCenter", "seller", "buyer");
		filterTable.setFilterGenerator(rfg);
		filterTable.setFilterBarVisible(true);
		
		container = new BeanItemContainer<>(VesselLaycanResponse.class);;
		filterTable.setContainerDataSource(container);
		
	
		filterTable.setColumnHeader("costCenter", "团队");
		filterTable.setColumnHeader("seller", "上家");
		filterTable.setColumnHeader("priceTerm", "上家PriceTerm");
		filterTable.setColumnHeader("buyer", "下家");
		filterTable.setColumnHeader("resouceMonth", "资源月份");
		filterTable.setColumnHeader("sctrref", "资源号");
		filterTable.setColumnHeader("vesselName", "船名");
		filterTable.setColumnHeader("owner", "船东");
		filterTable.setColumnHeader("broker", "broker");
		filterTable.setColumnHeader("disport", "实际卸港");
		filterTable.setColumnHeader("nor", "NOR");
		filterTable.setColumnHeader("sellerlaytime", "下家Laytime");
		filterTable.setColumnHeader("sellerfd", "下家运费差");
		filterTable.setColumnHeader("buyerlaytime", "上家Laytime");
		filterTable.setColumnHeader("buyerfd", "上家运费差");
		filterTable.setColumnHeader("keyComment", "Comment");
		filterTable.setColumnHeader("action", "Action");
		
		filterTable.addGeneratedColumn("keyComment", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				VesselLaycanResponse  item = (VesselLaycanResponse) itemId;;
				String key_comment = item.getKeyComment();
				if(key_comment == null){
					key_comment = "";
				}
				TextField button = new TextField();
				button.setValue(key_comment);
//				button.addStyleName("link erp-txt-blue");
				button.addValueChangeListener(e -> {
					String reportName = "Vessel Laycan";
					String SCTRREF = item.getSctrref();
					String BUYER = item.getBuyer();
					String keyName = SCTRREF+BUYER;
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, keyName);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(keyName);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					item.setKeyComment(button.getValue());
					NotificationUtil.success("Report Comment Update Success.");
				});
				return button;
			}
		});
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				VesselLaycanResponse  item = (VesselLaycanResponse) itemId;;
				String key_comment = item.getKeyCompleted();
				if(key_comment == null){
					Button button = new Button("Confirm");
					button.addClickListener(e -> {
						String reportName = "Vessel Laycan Completed";
						String SCTRREF = item.getSctrref();
						String BUYER = item.getBuyer();
						String keyName = SCTRREF+BUYER;
						ReportComment reportComment = new ReportComment();
						List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, keyName);
						if(reportComments.size()>0){
							reportComment = reportComments.get(0);
						}
						if(reportComment.getId() ==null){
							reportComment = new ReportComment(); 
							reportComment.setKeyName(keyName);
							reportComment.setReportName(reportName);
						}
						reportComment.setKeyComment("Completed");
						reportComment.setKeyDate(new Date());
						reportCommentService.save(reportComment);
						updateData();
						NotificationUtil.success("Laycan Confirmed Success.");
					});
					return button;
				}else{
					return null;
				}
			}
		});
		
		filterTable.setVisibleColumns("costCenter", "seller","priceTerm", "buyer", "resouceMonth", "sctrref","vesselName", "owner","broker",
				"disport", "nor","sellerlaytime", "buyerlaytime", "keyComment","action");
		
		return filterTable;
	}
	
	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		statusMenuBar.addItem("Pending", new SearchCommand("Pending")).setCheckable(true);
		statusMenuBar.addItem("Confirmed", new SearchCommand("Confirmed")).setCheckable(true);
		statusMenuBar.addItem("All", new SearchCommand("All")).setCheckable(true);

		return mainLayout;
	}

	class SearchCommand implements Command {
		private String status;

		public SearchCommand(String status) {
			this.status = status;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				if(it.getText().equalsIgnoreCase(status)){
					it.setChecked(true);
				}else{
					it.setChecked(false);
				}
			}
			
			searchStatus = status;

			updateData();
		}

	}
	
	public void updateData() {
		// 获取所需数据
		List<VesselLaycanResponse> vesselLaycanResponse = reportService.findLaycanMapObj(StringConstants.VESSELLAYTIME_Report_Query,searchStatus);
		
		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(vesselLaycanResponse);
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "Vessel Laycan Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return VesselLaytime_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}

}
