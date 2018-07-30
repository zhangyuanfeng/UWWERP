package com.bpt.ui.view.report.remindtask;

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
import com.bpt.service.ContractresourceService;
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
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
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

	private ErpIndexedContainer container;

	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private TableExport tableExport;

	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	private List<Map<String, Object>> datas = null;

	@PostConstruct
	public void initView() {
		// 查询处理数据
		processingData();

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
		erpFilterGenerator.setSelectFilterColumns("contractRef","resourceRef","ciqStatus","finalInvoiceStatus","couterParty","operator","finalInvWarning");
		filterTable.setFilterGenerator(erpFilterGenerator);
		

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);

		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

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

		pagedFilterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Button button = new Button("No Final Invoice");
				button.addStyleName("erp-btn erp-primary");
				button.addClickListener(e -> {
					Map<String, Object>  item = (Map<String, Object> ) datas.get(((Integer)itemId).intValue());
					String contractId = (String) item.get("contractRef");
					Contract contract = contractService.findByContractId(contractId);
					List<Contractresource> resourceList = contractresourceService.findByContract(contract);
					Window window = context.getBean(UpdateFinalInvoiceWindow.class, resourceList);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							container.removeAllItems();
							datas = reportService.findMapObj(StringConstants.REMIND_TASK_QUERY);
							container.addAll(datas);
						}
					});
					UI.getCurrent().addWindow(window);

				});
				return button;
			}
		});
		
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

	private void processingData() {
		// 获取所需数据
		tabsMap.put("contractRef", String.class.getName());
		tabsMap.put("resourceRef", String.class.getName());
		tabsMap.put("exportContractRef", String.class.getName());
		tabsMap.put("blDate", String.class.getName());
		tabsMap.put("vesselName", String.class.getName());
		tabsMap.put("norDate", String.class.getName());
		tabsMap.put("ciqDueDate", String.class.getName());
		tabsMap.put("ciqStatus", String.class.getName());
		tabsMap.put("ciqReceivedDate", String.class.getName());
		tabsMap.put("finalInvoiceStatus", String.class.getName());
		tabsMap.put("finalInvWarning", String.class.getName());
		tabsMap.put("finalInvDueDate", String.class.getName());
		tabsMap.put("couterParty", String.class.getName());
		tabsMap.put("disport", String.class.getName());
		tabsMap.put("operator", String.class.getName());
		tabsMap.put("action", Button.class.getName());
		
		headerEndatas.put("contractRef", "Contract No");
		headerEndatas.put("resourceRef", "Ref No");
		headerEndatas.put("exportContractRef", "Export Contract No");
		headerEndatas.put("blDate", "BL Date");
		headerEndatas.put("vesselName", "Vessel");
		headerEndatas.put("norDate", "Nor Date");
		headerEndatas.put("ciqDueDate", "CIQ Due Date");
		headerEndatas.put("ciqStatus", "CIQ Status");
		headerEndatas.put("ciqReceivedDate", "CIQ Received Date");
		headerEndatas.put("finalInvoiceStatus", "Final Invoice Status");
		headerEndatas.put("finalInvWarning", "Final Invoice Warning");
		headerEndatas.put("finalInvDueDate", "Final Invoice Due Date");
		headerEndatas.put("couterParty", "Couter Party");
		headerEndatas.put("disport", "Disport");
		headerEndatas.put("operator", "Operator");
		headerEndatas.put("action", "Action");
	}

	@Override
	public void enter(ViewChangeEvent event) {
		container.removeAllItems();
		datas = reportService.findMapObj(StringConstants.REMIND_TASK_QUERY);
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
