package com.bpt.ui.view.report.remindtask;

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
import com.bpt.entity.ReportComment;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.UpdateFinalInvoiceWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.UpdateRmbSalesWindow;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.ui.view.report.vesselMovement.VesselLaycanResponse;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.BeanItemContainer;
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
import com.vaadin.ui.TextField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = RemindTaskView.REMIND_TASK_VIEW)
public class RemindTaskView extends CustomComponent implements BaseView {

	public final static String REMIND_TASK_VIEW = "Remind Task View";

	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ReportCommentService reportCommentService;

	private BeanItemContainer<RemindTaskResponse> container;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private TableExport tableExport;

	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	private List<RemindTaskResponse> datas = null;

	@PostConstruct
	public void initView() {
		// 查询处理数据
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

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"0811e83b-9788-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("contractRef","profitTeam", "resourceRef","ciqStatus","finalInvoiceStatus","couterParty","operator","finalInvWarning");
		filterTable.setFilterGenerator(erpFilterGenerator);
	
		container = new BeanItemContainer<>(RemindTaskResponse.class);
		
		filterTable.setColumnHeader("contractRef", "Contract No");
		filterTable.setColumnHeader("resourceRef", "Ref No");
		filterTable.setColumnHeader("profitTeam", "Profit Team");
		filterTable.setColumnHeader("exportContractRef", "Export Contract No");
		filterTable.setColumnHeader("blDate", "BL Date");
		filterTable.setColumnHeader("vesselName", "Vessel");
		filterTable.setColumnHeader("norDate", "Nor Date");
		filterTable.setColumnHeader("ciqDueDate", "CIQ Due Date");
		filterTable.setColumnHeader("ciqStatus", "CIQ Status");
		filterTable.setColumnHeader("ciqReceivedDate", "CIQ Received Date");
		filterTable.setColumnHeader("finalInvoiceStatus", "Final Invoice Status");
		filterTable.setColumnHeader("finalInvWarning", "Final Invoice Warning");
		filterTable.setColumnHeader("finalInvDueDate", "Final Invoice Due Date");
		filterTable.setColumnHeader("couterParty", "Couter Party");
		filterTable.setColumnHeader("disport", "Disport");
		filterTable.setColumnHeader("operator", "Operator");
		filterTable.setColumnHeader("comment","Comment");
		filterTable.setColumnHeader("action", "Action");
		
		filterTable.addGeneratedColumn("comment", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				RemindTaskResponse  item = (RemindTaskResponse) itemId;;
				String key_comment = item.getComment();
				if(key_comment == null){
					key_comment = "";
				}
				TextField button = new TextField();
				button.setValue(key_comment);
				button.addValueChangeListener(e -> {
					String reportName = "Remind Task";
					String SCTRREF = item.getResourceRef();
					String CONTRACTREF = item.getContractRef();
					ReportComment reportComment = new ReportComment();
					List<ReportComment> reportComments = reportCommentService.findByReportNameAndKeyName(reportName, CONTRACTREF+SCTRREF);
					if(reportComments.size()>0){
						reportComment = reportComments.get(0);
					}
					if(reportComment.getId() ==null){
						reportComment = new ReportComment(); 
						reportComment.setKeyName(CONTRACTREF+SCTRREF);
						reportComment.setReportName(reportName);
					}
					reportComment.setKeyComment(button.getValue());
					reportComment.setKeyDate(new Date());
					reportCommentService.save(reportComment);
					item.setComment(button.getValue());
					NotificationUtil.success("Report Comment Update Success.");
				});
				return button;
			}
		});
		
		filterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Button button = new Button("No Final Invoice");
				button.addStyleName("erp-btn erp-primary");
				button.addClickListener(e -> {
					RemindTaskResponse  item = (RemindTaskResponse) itemId;;
					String contractId = item.getContractRef();
					Contract contract = contractService.findByContractId(contractId);
					List<Contractresource> resourceList = contractresourceService.findByContract(contract);
					Window window = context.getBean(UpdateFinalInvoiceWindow.class, resourceList);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							container.removeAllItems();
							datas = reportService.findRemindTaskMapObj(StringConstants.REMIND_TASK_QUERY);
							container.addAll(datas);
						}
					});
					UI.getCurrent().addWindow(window);

				});
				return button;
			}
		});
		
		filterTable.setContainerDataSource(container);

		filterTable.setVisibleColumns("contractRef","profitTeam",  "resourceRef", "exportContractRef", "blDate", "vesselName","norDate", 
				"ciqDueDate", "ciqStatus","ciqReceivedDate","finalInvoiceStatus", "finalInvWarning", "finalInvDueDate", "couterParty","disport", "operator", "comment","action");

		return filterTable;
	}

	private HorizontalLayout buildActionLayout() {
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");

		Button export = new Button(StringConstants.Export);
		ActionLayout.addComponent(export);
		ActionLayout.setComponentAlignment(export, Alignment.MIDDLE_RIGHT);
		export.addStyleName("erp-btn erp-primary erp-mr-5");

		tableExport = context.getBean(TableExport.class);
		tableExport.initData(StringConstants.REMIND_TASK_REPORT, pagedFilterTable);
			
		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Remind_Task_Report.xlsx"));
		xlsxDownloader.extend(export);

	
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData(StringConstants.REMIND_TASK_REPORT, pagedFilterTable);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Remind_Task_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("contractRef").getValue();
					Contract contract = contractService.findByContractId(contractId);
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

	@Override
	public void enter(ViewChangeEvent event) {
		container.removeAllItems();
		datas = reportService.findRemindTaskMapObj(StringConstants.REMIND_TASK_QUERY);
		container.addAll(datas);
	}

	@Override
	public String getPathName() {
		return StringConstants.REMIND_TASK_REPORT;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return REMIND_TASK_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
