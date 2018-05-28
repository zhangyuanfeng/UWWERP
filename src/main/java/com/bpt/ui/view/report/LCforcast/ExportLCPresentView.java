package com.bpt.ui.view.report.LCforcast;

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
import com.bpt.entity.Contract;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.LCService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.LC.UpdateLCPresent;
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
import com.vaadin.server.VaadinSession;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ExportLCPresentView.ExportLCPresentView_VIEW)
public class ExportLCPresentView extends CustomComponent implements BaseView {
	public final static String ExportLCPresentView_VIEW = "ExportLCPresentView";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCService lcService;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;

	/**
	 * 列名
	 */
	private Map<String, Object> tabsMap = new LinkedHashMap<String, Object>();
	
	private Map<String, String> headerEndatas = new LinkedHashMap<String, String>();

	private ErpIndexedContainer container;
	
	/**
	 * 数据集合
	 */
	private List<Map<String, Object>> datas = null;

	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.EXPORTLC_PRESENT_Query);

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
		String sql = reportService.getSQL(fileName);
		
		datas = reportService.findMapObjBySQL(sql);
		
		// 处理数据 获得所有列名
//		tabsMap.put("LC_NO", String.class.getName());
		tabsMap.put("RESOURCE", String.class.getName());
		tabsMap.put("CUSTOMER", String.class.getName());
		tabsMap.put("LC_DATE", Date.class.getName());
		tabsMap.put("IMPORT_BANK", String.class.getName());
		tabsMap.put("PRESENTATION", String.class.getName());
		tabsMap.put("DHL", String.class.getName());
		tabsMap.put("OTHER", String.class.getName());
		
		headerEndatas.put("RESOURCE", "Resource no.");
		headerEndatas.put("CUSTOMER", "Customer");
		headerEndatas.put("LC_DATE", "收证日期");
		headerEndatas.put("IMPORT_BANK", "Import Bank");
		headerEndatas.put("PRESENTATION", "交单情况");
		headerEndatas.put("DHL", "DHL NO.");
		headerEndatas.put("OTHER", "Others");
		
		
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
		tableExport.initData("Export LC Present Report", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(
				new StreamResource(tableExport, "ExportLCPresent_Report.xlsx"));
		xlsxDownloader.extend(export);

		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Export LC Present Report", pagedFilterTable);

			FileDownloader downloader = new FileDownloader(
					new StreamResource(tableExport, "ExportLCPresent_Report.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String reference = (String) item.getItemProperty("RESOURCE").getValue();
					String customer = (String) item.getItemProperty("CUSTOMER").getValue();
					for(Map<String, Object> data:datas){
						if(data.get("RESOURCE").toString().equalsIgnoreCase(reference)&&data.get("CUSTOMER").toString().equalsIgnoreCase(customer)){
							String lcReference = data.get("LC_NO").toString();
							Letterofcredit lc = lcService.findByLcReference(lcReference);
							UpdateLCPresent window = new UpdateLCPresent(context);;
							window.initDate(lc);
							window.intiReport(ExportLCPresentView.this);
							UI.getCurrent().addWindow(window);
							break;
						}
					}
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"2c19f852-92c7-15127-8868-005056be5fdf");

		filterTable.setFilterBarVisible(true);
		filterTable.setSizeFull();

		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}

		container.addAll(datas);
		return filterTable;
	}

	public void refresh(){
		container.removeAllItems();
		datas = reportService.findMapObjBySQL(reportService.getSQL(StringConstants.EXPORTLC_PRESENT_Query));
		container.addAll(datas);
	}
	
	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "LC Present Report";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return ExportLCPresentView_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
