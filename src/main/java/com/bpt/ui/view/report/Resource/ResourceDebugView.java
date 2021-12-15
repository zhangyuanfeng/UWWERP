package com.bpt.ui.view.report.Resource;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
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
import com.bpt.entity.User;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ReportCommentService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRequest;
import com.bpt.ui.view.report.Resource.Search.ResourceReportRespond;
import com.bpt.ui.view.report.Resource.Search.ResourceRequestWindow;
import com.bpt.ui.view.report.export.ResourceTableExport;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.BrowserWindowOpener;
import com.vaadin.server.ExternalResource;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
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
@SpringView(name = ResourceDebugView.RESOURCE_VIEW)
public class ResourceDebugView extends CustomComponent implements BaseView {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public final static String RESOURCE_VIEW = "ResourceuDebugView";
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
	

	private BeanItemContainer<resourceResponse> containerNew;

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
	 * BUY对应SELL集合
	 */
	private List<Map<String, Object>> sellDatas = null;
	/**
	 * BUY对应PORT集合
	 */
	private List<Map<String, Object>> portDatas = null;

	private TableExport tableExport;
	
	private ResourceTableExport tableBossExport; 
	private Button setCondition;

	private ResourceReportRespond resourceReportRespond;

	private ErpIndexedContainer container;

	@Autowired
	private ResourceReportRequest resourceReportRequest;
	
	@Autowired
	private ReportCommentService reportCommentService;
	
	private String group = "";
	private String duration = "";

	@PostConstruct
	public void OperationView() {
		resourceReportRespond = new ResourceReportRespond();

		// setLocale(new Locale("ENGLISH"));
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(new MarginInfo(true, false, false, false));
		mainLayout.setSizeFull();

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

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

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		setCondition = new Button(StringConstants.Set_Condition);
		setCondition.setIcon(FontAwesome.SEARCH);
		setCondition.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setCondition);

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			updateData();
			pagedFilterTable.refreshRowCache();
			pagedFilterTable.refreshFilter();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	private void initEvent() {
		setCondition.addClickListener(e -> {
			Window window = context.getBean(ResourceRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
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

		Button bossexport = new Button("Report Export");
		ActionLayout.addComponent(bossexport);
		ActionLayout.setComponentAlignment(bossexport, Alignment.MIDDLE_RIGHT);
		bossexport.addStyleName("erp-btn erp-primary erp-mr-5");
		
		tableExport = context.getBean(TableExport.class);
		tableExport.initData("Resource Report", pagedFilterTable);
		

		tableBossExport = context.getBean(ResourceTableExport.class);
		
		tableBossExport.initData("Resource Report", pagedFilterTable,resourceReportRespond);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "Resource_Report.xlsx"));
		xlsxDownloader.extend(export);
		
		FileDownloader xlsxDownloader2 = new FileDownloader(new StreamResource(tableBossExport, "Resource_Report.xlsx"));
		xlsxDownloader2.extend(bossexport);
	
		container.addItemSetChangeListener(e->{
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			Button bossexportBT = new Button("Report Export");
			ActionLayout.addComponent(bossexportBT);
			ActionLayout.setComponentAlignment(bossexportBT, Alignment.MIDDLE_RIGHT);
			bossexportBT.addStyleName("erp-btn erp-primary erp-mr-5");
			
			
			tableExport.clear();
			tableExport.initData("Resource Report", pagedFilterTable);
		
			tableBossExport.clear();
			tableBossExport.initData("Resource Report", pagedFilterTable, resourceReportRespond);

			FileDownloader downloader = new FileDownloader(new StreamResource(tableExport, "Resource_Report.xlsx"));
			downloader.extend(exportBT);
			
			FileDownloader downloader2 = new FileDownloader(new StreamResource(tableBossExport, "Resource_Report.xlsx"));
			downloader2.extend(bossexportBT);
		});
		
		return ActionLayout;
	}

	@SuppressWarnings({ "serial", "unchecked" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		pagedFilterTable = context.getBean(ErpPagedFilterTable.class,
				"ef55934d-8978-22e7-8868-005056be5fdf");

		pagedFilterTable.setSizeFull();
		// filterTable.setFilterDecorator(new ResourceFilterDecorator());
		ResourceFilterGenerator rfg = new ResourceFilterGenerator();
		rfg.setSelectFilterColumns("exportLC","comGroup", "importLC", "buyer", "seller", "costCenter","grade","buyback");
		// rfg.setFilterItems(filterItems);
		pagedFilterTable.setFilterGenerator(rfg);

		pagedFilterTable.setFilterBarVisible(true);
		
		pagedFilterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				User user = getCurrentUser();
				if (event.isDoubleClick() && (user.getRoleId()==null || user.getRoleId().intValue() > 0 )) {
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

		tabsMap.put("costCenter", String.class.getName());
		tabsMap.put("sctrRef", String.class.getName());
		tabsMap.put("cctrRef", String.class.getName());
		tabsMap.put("grade", String.class.getName());
		tabsMap.put("comGroup", String.class.getName());
		tabsMap.put("vessel", String.class.getName());
		tabsMap.put("vesselMov", String.class.getName());
		tabsMap.put("issueDate", Date.class.getName());
		tabsMap.put("sellLaycan", String.class.getName());
		tabsMap.put("disport", String.class.getName());
		tabsMap.put("seller", String.class.getName());
		tabsMap.put("impCrtStatus", String.class.getName());
		tabsMap.put("expCrtStatus", String.class.getName());
		tabsMap.put("importQty", BigDecimal.class.getName());
		tabsMap.put("buyer", String.class.getName());
		tabsMap.put("offerDate", Date.class.getName());
		tabsMap.put("importLC", String.class.getName());
		tabsMap.put("exportLC", String.class.getName());
		tabsMap.put("exportQty", BigDecimal.class.getName());
		tabsMap.put("sellPriceShortForm", String.class.getName());
		tabsMap.put("buyPriceShortForm", String.class.getName());
		tabsMap.put("fe", BigDecimal.class.getName());
		tabsMap.put("si", BigDecimal.class.getName());
		tabsMap.put("al", BigDecimal.class.getName());
		tabsMap.put("p", BigDecimal.class.getName());
		tabsMap.put("s", BigDecimal.class.getName());
		tabsMap.put("moisture", BigDecimal.class.getName());
		tabsMap.put("elementStage", String.class.getName());
		tabsMap.put("commissionRate", String.class.getName());
		tabsMap.put("ciqFe", BigDecimal.class.getName());
		tabsMap.put("ciqSi", BigDecimal.class.getName());
		tabsMap.put("ciqAl", BigDecimal.class.getName());
		tabsMap.put("ciqP", BigDecimal.class.getName());
		tabsMap.put("ciqS", BigDecimal.class.getName());
		tabsMap.put("ciqH2o", BigDecimal.class.getName());
		tabsMap.put("importMTD", BigDecimal.class.getName());
		tabsMap.put("marketData", String.class.getName());
		tabsMap.put("sellMarketData", String.class.getName());
		tabsMap.put("importMTDRMB", BigDecimal.class.getName());
		tabsMap.put("exportMTD", BigDecimal.class.getName());
		tabsMap.put("resouceMonth", String.class.getName());
		tabsMap.put("importFinalAmount", BigDecimal.class.getName());
		tabsMap.put("exportAmount", BigDecimal.class.getName());
		tabsMap.put("importOps", String.class.getName());
		tabsMap.put("exportOps", String.class.getName());
		tabsMap.put("trader", String.class.getName());
		tabsMap.put("buyback", String.class.getName());
		tabsMap.put("vesselDiff", BigDecimal.class.getName());
		tabsMap.put("changeRate", BigDecimal.class.getName());
		tabsMap.put("rmbSell", String.class.getName());

		headerEndatas.put("costCenter", "团队");
		headerEndatas.put("buyer", "下家");
		headerEndatas.put("sctrRef", "资源号");
		headerEndatas.put("cctrRef", "CounterpartyRef");
		headerEndatas.put("grade", "品名");
		headerEndatas.put("comGroup", "大类");
		headerEndatas.put("commissionRate", "COMMISSION RATE");
		headerEndatas.put("importQty", "进口量");
		headerEndatas.put("vessel", "船名");
		headerEndatas.put("vesselMov", "船动态");
		headerEndatas.put("disport", "卸港");
		headerEndatas.put("issueDate", "提单日");
		headerEndatas.put("impCrtStatus", "进口合同状态");
		headerEndatas.put("offerDate", "进口报盘确认日");
		headerEndatas.put("expCrtStatus", "出口合同状态");
		headerEndatas.put("importLC", "进口信用证");
		headerEndatas.put("exportLC", "出口信用证");
		headerEndatas.put("buyPriceShortForm", "进口价格");
		headerEndatas.put("seller", "上家");
		headerEndatas.put("vesselDiff","运费差");
		headerEndatas.put("exportQty", "出口量");
		headerEndatas.put("rmbSell", "RMB销售");
		headerEndatas.put("sellLaycan", "装期");
		headerEndatas.put("sellPriceShortForm", "出口价格");

		headerEndatas.put("fe", "FE");
		headerEndatas.put("si", "SI");
		headerEndatas.put("al", "AL");
		headerEndatas.put("p", "P");
		headerEndatas.put("s", "S");
		headerEndatas.put("moisture", "H2O");
		headerEndatas.put("elementStage", "指标阶段");
		headerEndatas.put("ciqFe", "CIQ FE");
		headerEndatas.put("ciqSi", "CIQ SI");
		headerEndatas.put("ciqAl", "CIQ AL");
		headerEndatas.put("ciqP", "CIQ P");
		headerEndatas.put("ciqS", "CIQ S");
		headerEndatas.put("ciqH2o", "CIQ H2O");
		headerEndatas.put("importMTD", "Import MTD Price");
		headerEndatas.put("importMTDRMB", "进口人民币");
		headerEndatas.put("exportMTD", "Export MTD Price");
		headerEndatas.put("resouceMonth", "资源月份");
		headerEndatas.put("importFinalAmount", "Import Invoice Amount");
		headerEndatas.put("exportAmount", "Export Invoice Amount");
		headerEndatas.put("importOps", "进口操作员");
		headerEndatas.put("exportOps", "出口操作员");
		headerEndatas.put("trader", "交易员");
		headerEndatas.put("buyback", "回购");
		headerEndatas.put("changeRate", "汇率");
		
		container = new ErpIndexedContainer(tabsMap);
		
		containerNew = new BeanItemContainer<resourceResponse>(resourceResponse.class);
		
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			pagedFilterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		
		pagedFilterTable.setContainerDataSource(container);
		//pagedFilterTable.setContainerDataSource(containerNew);
		pagedFilterTable.setVisibleColumns("costCenter","buyer","sctrRef","cctrRef","grade","comGroup","commissionRate", "importQty","vessel","vesselMov","disport","issueDate","offerDate","impCrtStatus","expCrtStatus","importLC","exportLC","vesselDiff",
				"buyPriceShortForm","seller","exportQty","sellLaycan","sellPriceShortForm","fe","si","al","p","s","moisture","elementStage","ciq_fe","rmbSell",
			"ciqSi","ciqAl","ciqP","ciqS","ciqH2o","importMTD","importMTDRMB","exportMTD","resouceMonth","importFinalAmount","importOps","exportOps","exportAmount","buyback","changeRate","trader");

		pagedFilterTable.addGeneratedColumn("sctrRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				String resourceRef = (String) obj.getItemProperty("SCTRREF").getValue();
				
				if (resourceRef == null) {
					return null;
				}else {
					if(resourceRef.endsWith("02")||resourceRef.endsWith("03")||resourceRef.endsWith("04")) {
						resourceRef = resourceRef.substring(0,resourceRef.length()-2);
					}
				}
				
				return resourceRef;
			}
		});
		
		// 添加自定义列，为了给字段设置颜色，哎哟我去。
		pagedFilterTable.addGeneratedColumn("vessel", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Object vesselName = obj.getItemProperty("VESSEL_NAME").getValue();
				Object isOldendorffShip = obj.getItemProperty("IS_OLDENDORFF_SHIP").getValue();
				if (vesselName == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
				if (isOldendorffShip!=null && isOldendorffShip.equals("1")) {
					buffer.append("<font style=\"color:red;\">");
					buffer.append(vesselName);
					buffer.append("</font>");
				} else {
					buffer.append(vesselName);
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		pagedFilterTable.addGeneratedColumn("importMTDRMB", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Object importMTDRMB = obj.getItemProperty("import_MTD_RMB").getValue();
				Object marketData = obj.getItemProperty("market_data").getValue();
				if (importMTDRMB == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
				if (marketData.equals("0")) {
					buffer.append("<font style=\"color:blue;\">");
					buffer.append(importMTDRMB);
					buffer.append("</font>");
				} else {
					buffer.append(importMTDRMB);
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		pagedFilterTable.addGeneratedColumn("exportMTD", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Object exportMTD = obj.getItemProperty("export_MTD").getValue();
				Object marketData = obj.getItemProperty("sell_market_data").getValue();
				if (exportMTD == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
				if (marketData.equals("0")) {
					buffer.append("<font style=\"color:blue;\">");
					buffer.append(exportMTD);
					buffer.append("</font>");
				} else {
					buffer.append(exportMTD);
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		pagedFilterTable.addGeneratedColumn("importMTD", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				Object importMTD = obj.getItemProperty("import_MTD").getValue();
				Object marketData = obj.getItemProperty("market_data").getValue();
				if (importMTD == null) {
					return null;
				}

				StringBuffer buffer = new StringBuffer();
				if (marketData.equals("0")) {
					buffer.append("<font style=\"color:blue;\">");
					buffer.append(importMTD);
					buffer.append("</font>");
				} else {
					buffer.append(importMTD);
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});
		
		pagedFilterTable.addGeneratedColumn("rmbSell", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {

				Item obj = (Item) source.getItem(itemId);
				String sellValue = (String) obj.getItemProperty("RMBSell").getValue();
				

				
				if(obj.getItemProperty("SELLID")==null || obj.getItemProperty("SELLID").getValue()==null){
					return null;
				}
				
				BigDecimal blQty = (BigDecimal) obj.getItemProperty("EXPORT_QTY").getValue();
				
				String keyName = obj.getItemProperty("SELLID").getValue().toString();

				Button sellButton = new Button(sellValue);
				sellButton.addStyleName("link erp-txt-blue");
				
				sellButton.addClickListener(e->{
					ResouceRMBSellWindow window = context.getBean(ResouceRMBSellWindow.class);
					UI.getCurrent().addWindow(window);
					window.initData(keyName,blQty);
					
					window.addCloseListener(e2->{
						String value = reportCommentService.findAvgValueByReportNameAndKeyName("Resource Report", keyName).toString();
						sellButton.setCaption(value);
						obj.getItemProperty("RMBSell").setValue(value);
					});
				});
							
				return sellButton;
			}
		});
		
		pagedFilterTable.addGeneratedColumn("buyer", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				
				HorizontalLayout horLayout = new HorizontalLayout();
				
				Item obj = (Item) source.getItem(itemId);
				String buyerValue = (String) obj.getItemProperty("BUYER").getValue();
				
				Button buyButton = new Button(buyerValue);
				buyButton.addStyleName("link erp-txt-blue");
				
				buyButton.addClickListener(e->{
					Integer keyName = (Integer) obj.getItemProperty("SELLID").getValue();
					Contractresource contractresouce = contractresourceService.findById(keyName);
					if (contractresouce.getContract().getStatusId().getStatusName().startsWith("Offer")) {
						UI.getCurrent().getNavigator().navigateTo(IntentionDetail.INTENTION_DETAIL);
						IntentionDetail view = (IntentionDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					
						
					} else {
						UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
						ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
						view.initData(contractresouce.getContract());
					}
				});
									
				horLayout.addComponent(buyButton);
				return horLayout;
			}
		});
		
	//	container.addAll(datas);
		return pagedFilterTable;
	}

	public void updateData() {
		// 获取所需数据
		datas = resourceReportRequest.queryContract(resourceReportRespond);
		
		//List<resourceResponse> dataResponds = resourceReportRequest.queryResponseContract(resourceReportRespond);
		
		elementDatas = reportService.findMapObj(StringConstants.ELEMENT_Report_Query);
		sellDatas = reportService.findMapObj(StringConstants.RESOURCE_BUYTOSELL_Report_Query);
		portDatas = reportService.findMapObj(StringConstants.RESOURCE_PORT_Report_Query);
		
		List<Object> tempMap = new ArrayList<Object>();
		Map<String,BigDecimal> importQtyMap = new LinkedHashMap<String,BigDecimal>();
		
//		for(resourceResponse data:dataResponds) {
//			// 遍历元素数据
//			for (Map<String, Object> eMap : elementDatas) {
//					if (data.getID().equals(eMap.get("ID"))) {
//						if (eMap.get("CODE") != null && eMap.get("VALUE")!=null) {
//							data.setELEMENT_STAGE((String) eMap.get("STAGE"));
//							if(eMap.get("CODE").toString().equals("Moisture")){
//								BigDecimal water = new BigDecimal(eMap.get("VALUE").toString());
//								if(data.getRmb_import()!=null){
//									BigDecimal rmb_import = data.getRmb_import();
//									BigDecimal import_MTD_RMB = rmb_import.multiply(new BigDecimal(100).subtract(water)).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP).add(new BigDecimal(30));
//									data.setImport_MTD_RMB(import_MTD_RMB);
//								}
//								data.setMoisture(water);
//							}else if(eMap.get("CODE").toString().equals("Fe")) {
//								data.setFE(new BigDecimal(eMap.get("VALUE").toString()));
//							}else if(eMap.get("CODE").toString().equals("P")) {
//								data.setP(new BigDecimal(eMap.get("VALUE").toString()));
//							}else if(eMap.get("CODE").toString().equals("Si")) {
//								data.setSI(new BigDecimal(eMap.get("VALUE").toString()));
//							}else if(eMap.get("CODE").toString().equals("S")) {
//								data.setS(new BigDecimal(eMap.get("VALUE").toString()));
//							}else if(eMap.get("CODE").toString().equals("Al")) {
//								data.setAL(new BigDecimal(eMap.get("VALUE").toString()));
//							}
//						}
//					}
//			}
//			
//			BigDecimal importQtyOrg = data.getIMPORT_QTY();
//			BigDecimal importAmount = data.getImport_amount();
//			data.setImport_final_amount(importQtyOrg);
//			
//			if (data.getSELLID() != null) {
//				// 遍历BUYTOSELL数据
//				if(!importQtyMap.containsKey(data.getID().toString())){
//					importQtyMap.put(data.getID().toString(), data.getIMPORT_QTY());
//				}
//				
//				for (Map<String, Object> eMap : sellDatas) {
//					if (data.getSELLID().equals(eMap.get("s_cpidTocsid"))) {
//						if (tempMap.contains(data.getID())) {
//							data.setIMPORT_QTY(null);
//						}
//						
//						BigDecimal sellQty = new BigDecimal(eMap.get("EXPORT_QTY").toString());
//						BigDecimal balance = importQtyMap.get(data.getID()).subtract(sellQty);
//						if(eMap.get("TOLER")!=null&&balance.compareTo(sellQty.multiply(new BigDecimal(eMap.get("TOLER").toString())).divide(new BigDecimal(100),2,BigDecimal.ROUND_HALF_UP))<=0){
//							balance = new BigDecimal(0);
//						};
//						if( importQtyOrg.compareTo(new BigDecimal(0))>0) {
//							BigDecimal importfinalAmount = importAmount.multiply(sellQty).divide(importQtyOrg,2 ,BigDecimal.ROUND_HALF_UP);
//							data.setImport_final_amount(importfinalAmount);
//						}else {
//							data.setImport_final_amount(new BigDecimal(0));		
//						}	
//						importQtyMap.put(data.getID().toString(), balance);
//						
//						data.setBUYER((String) eMap.get("BUYER"));
//						data.setEXPORT_QTY(new BigDecimal(eMap.get("EXPORT_QTY").toString()));
//						data.setSELL_PRICE_SHORT_FORM(eMap.get("SELL_PRICE_SHORT_FORM").toString());
//						data.setExport_MTD(new BigDecimal(eMap.get("Export_MTD").toString()));
//						data.setExport_amount(new BigDecimal(eMap.get("Export_amount").toString()));
//						data.setExport_ops(eMap.get("Export_ops").toString());
//						
//						removeList(sellDatas, eMap);
//						tempMap.add(data.getID());
//						break;
//					}
//				}
//				
//			}
//			
//			// 遍历PORT数据
//			for (Map<String, Object> eMap : portDatas) {
//				if (data.getID().equals(eMap.get("PORT_ID"))) {
//					data.setDISPORT(eMap.get("DISPORT").toString());
//					removeList(portDatas, eMap);
//					break;
//				}
//			}
//		}
		
		for (Map<String, Object> dMap : datas) {		
			// 遍历元素数据
			for (Map<String, Object> eMap : elementDatas) {
					if (dMap.get("ID").equals(eMap.get("ID"))) {
						if (eMap.get("CODE") != null && eMap.get("VALUE")!=null) {
							dMap.put(eMap.get("CODE").toString(), new BigDecimal(eMap.get("VALUE").toString()));
							dMap.put("ELEMENT_STAGE", eMap.get("STAGE"));
							if(eMap.get("CODE").toString().equals("Moisture")){
								BigDecimal water = new BigDecimal(eMap.get("VALUE").toString());
								if(dMap.get("rmb_import")!=null){
									BigDecimal rmb_import = new BigDecimal(dMap.get("rmb_import").toString());
									BigDecimal import_MTD_RMB = rmb_import.multiply(new BigDecimal(100).subtract(water)).divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP).add(new BigDecimal(30));
									dMap.put("import_MTD_RMB",import_MTD_RMB);
								}
							}
						}
					}
			}
			
			BigDecimal importQtyOrg = new BigDecimal(dMap.get("IMPORT_QTY").toString());
			BigDecimal importAmount = new BigDecimal(dMap.get("import_amount").toString());
			dMap.put("import_final_amount", importQtyOrg);
			
			if (dMap.get("SELLID") != null) {
				// 遍历BUYTOSELL数据
				if(!importQtyMap.containsKey(dMap.get("ID").toString())){
					BigDecimal importQty = new BigDecimal(dMap.get("IMPORT_QTY").toString());
					importQtyMap.put(dMap.get("ID").toString(), importQty);
				}
				for (Map<String, Object> eMap : sellDatas) {
					if (dMap.get("SELLID").equals(eMap.get("s_cpidTocsid"))) {
						if (tempMap.contains(dMap.get("ID"))) {
							dMap.put("IMPORT_QTY", null);
						}
						BigDecimal sellQty = new BigDecimal(eMap.get("EXPORT_QTY").toString());
						BigDecimal balance = importQtyMap.get(dMap.get("ID").toString()).subtract(sellQty);
						if(eMap.get("TOLER")!=null&&balance.compareTo(sellQty.multiply(new BigDecimal(eMap.get("TOLER").toString())).divide(new BigDecimal(100),2,BigDecimal.ROUND_HALF_UP))<=0){
							balance = new BigDecimal(0);
						};
						if( importQtyOrg.compareTo(new BigDecimal(0))>0) {
							BigDecimal importfinalAmount = importAmount.multiply(sellQty).divide(importQtyOrg,2 ,BigDecimal.ROUND_HALF_UP);
							dMap.put("import_final_amount", importfinalAmount);		
						}else {
							dMap.put("import_final_amount", new BigDecimal(0));		
						}	
						importQtyMap.put(dMap.get("ID").toString(), balance);
						dMap.putAll(eMap);
						removeList(sellDatas, eMap);
						tempMap.add(dMap.get("ID"));
						break;
					}
				}
				
//				dMap.put("RMBSell", reportCommentService.findAvgValueByReportNameAndKeyName("Resource Report", dMap.get("SELLID").toString()).toString());
			}
			// 遍历PORT数据
			for (Map<String, Object> eMap : portDatas) {
				if (dMap.get("ID").equals(eMap.get("PORT_ID"))) {
					dMap.putAll(eMap);
					removeList(portDatas, eMap);
					break;
				}
			}
			
			
		}
		
		//对于为销售完资源，增加一行空白销售的资源记录，记录剩余量
		
		List<Map<String, Object>> newdatas = new Vector();
		
		for (Map<String, Object> dMap : datas) {
			BigDecimal balance = importQtyMap.get(dMap.get("ID").toString());
			if(balance!=null&&balance.compareTo(new BigDecimal("0"))>0){
				Map<String, Object> newMap = new LinkedHashMap<String, Object>();
				newMap.putAll(dMap);
				newMap.put("IMPORT_QTY", null);
				newMap.put("BUYER", null);
				newMap.put("EXPORT_QTY", balance);
				newMap.put("SELL_PRICE_SHORT_FORM", null);
				newMap.put("S_Adjustment_Unit_Price", null);
				newMap.put("S_Adjustment_Amount_Cost", null);
				newMap.put("S_Adjustment_Term", null);
				newMap.put("S_Adjustment_Status", null);
				newMap.put("ExpCrt_Status", null);
				newMap.put("EXPORT_LC", null);
				newMap.put("export_MTD", null);
				if(dMap.get("IMPORT_QTY")==null||dMap.get("import_amount")==null){
					newMap.put("import_final_amount", new BigDecimal("0"));	
				}else{
					BigDecimal importQtyOrg = new BigDecimal(dMap.get("IMPORT_QTY")==null?"0":dMap.get("IMPORT_QTY").toString());
					BigDecimal importAmount = new BigDecimal(dMap.get("import_amount")==null?"0":dMap.get("import_amount").toString());
					if( importQtyOrg.compareTo(new BigDecimal(0))>0) {
						BigDecimal importfinalAmount = importAmount.multiply(balance).divide(importQtyOrg,2 ,BigDecimal.ROUND_HALF_UP);
						dMap.put("import_final_amount", importfinalAmount);		
					}else {
						dMap.put("import_final_amount", new BigDecimal(0));		
					}	
				}
				importQtyMap.remove(dMap.get("ID"));
				newdatas.add(newMap);
			}
		}
		
		Comparator<Map<String, Object>> comp = (Map<String, Object> a, Map<String, Object> b) -> {
			String aRef = a.get("ID").toString();
			String bRef = b.get("ID").toString();
		    return bRef.compareTo(aRef);
		};
		
		datas.addAll(newdatas);
		datas.sort(comp);

		container.removeAllItems();
		container.removeAllContainerFilters();
		container.addAll(datas);
		//containerNew.addAll(dataResponds);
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
		return RESOURCE_VIEW;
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
