package com.bpt.ui.view.report.lcmanagement;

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
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LCRequest;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCRequestService;
import com.bpt.service.ReportService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpIndexedContainer;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.physical.intention.IntentionDetail;
import com.bpt.ui.view.report.ReportView;
import com.bpt.ui.view.report.export.TableExport;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Item;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FileDownloader;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = LCManagementView.ISSUANCE_MANAGEMENT_VIEW)
public class LCManagementView extends CustomComponent implements BaseView {
	public final static String ISSUANCE_MANAGEMENT_VIEW = "L/C Management View";
	@Autowired
	private ReportService reportService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private LCRequestService lcRequestService;
	@Autowired
	private com.bpt.service.ContractShipmentEventService contractShipmentEventService;
	
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	
	private ErpIndexedContainer container ;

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


	private TableExport tableExport;

	@PostConstruct
	public void OperationView() {
		// 查询处理数据
		ProcessingData(StringConstants.ISSUANCE_MANAGEMENT_Query);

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

	/**
	 * 查询和处理数据
	 */
	private void ProcessingData(String fileName) {
		// 获取所需数据
		datas = reportService.findMapObj(fileName);
		tabsMap.put("picComment", String.class.getName());
		tabsMap.put("due_date", Date.class.getName());
		tabsMap.put("request_latest_issue_date", Date.class.getName());
		tabsMap.put("request_date", Date.class.getName());
		tabsMap.put("contract_ref", String.class.getName());
		tabsMap.put("resource_ref", String.class.getName());
		tabsMap.put("bene", String.class.getName());
		tabsMap.put("counter_ref", String.class.getName());
		tabsMap.put("lcprice", Label.class.getName());
		tabsMap.put("amount", BigDecimal.class.getName());
		tabsMap.put("tolerance", String.class.getName());
		tabsMap.put("vessel_mov", String.class.getName());
		tabsMap.put("vessel_name", String.class.getName());
		tabsMap.put("quantity", BigDecimal.class.getName());
		tabsMap.put("userid", String.class.getName());
		tabsMap.put("buyer", String.class.getName());
		tabsMap.put("issuingBank", String.class.getName());
		tabsMap.put("status", String.class.getName());
		tabsMap.put("comment", String.class.getName());
		tabsMap.put("action", Label.class.getName());
		
		headerEndatas.put("picComment", "PIC Comment");
		headerEndatas.put("request_latest_issue_date", "LC REQUEST LATEST ISSUE DATE");
		headerEndatas.put("request_date", "REQUEST DATE");
		headerEndatas.put("due_date", "LC DUE DATE");
		headerEndatas.put("contract_ref", "CONTRACT ID");
		headerEndatas.put("resource_ref", "RESOURCES REF");
		headerEndatas.put("counter_ref", "COUNTER REF");
		headerEndatas.put("bene", "LC BENEFICIARY");
		headerEndatas.put("lcprice", "PRICE");
		headerEndatas.put("amount", "AMOUNT");
		headerEndatas.put("tolerance", "LC TOLERANCE");
		headerEndatas.put("vessel_name", "VSL NAME");
		headerEndatas.put("vessel_mov", "VSL MOVEMENT");
		headerEndatas.put("quantity", "QUANTITY");
		headerEndatas.put("userid", "OPERATOR");
		headerEndatas.put("buyer", "BUYER");
		headerEndatas.put("issuingBank", "BANK");
		headerEndatas.put("status", "LC STATUS");
		headerEndatas.put("comment", "COMMENT");
		headerEndatas.put("action", "ACTION");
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
		tableExport.initData("LC Management", pagedFilterTable);

		FileDownloader xlsxDownloader = new FileDownloader(new StreamResource(tableExport, "LC Management.xlsx"));
		xlsxDownloader.extend(export);
		
		pagedFilterTable.addGeneratedColumn("lcprice", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
				LCRequest lcRequest = lcRequestService.findByResource(resourceItem);
				
				if(lcRequest.getLcPrice()!=null){
					Label price = new Label(lcRequest.getLcPrice().toString());
					if(lcRequest.getEditStatus()==1){
						price.addStyleName("erp-txt-red");
					}
					return price;
				}else{
					return new Label();
				}
			}
		});
		
		pagedFilterTable.addGeneratedColumn("bene", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String bene = (String) item.getItemProperty("bene").getValue();
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				if(bene!=null){
					return bene;
				}else{
					Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
					if(resourceItem!=null){
						return resourceItem.getContract().getShipCounterpartyId().getCompanyName();
					}else
						return "";
				}
			}
		});
		
		pagedFilterTable.addGeneratedColumn("counter_ref", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
				if(resourceItem!=null){
					return resourceItem.getContract().getCounterpartyRef();
				}else
					return "";
			}
		});
		
		pagedFilterTable.addGeneratedColumn("due_date", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
				
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Contract contract = resourceItem.getContract();
				String paymentDueDatevalue = contract.getPaymentDueDate();
				if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
					return new Label("Unfilled");
				else {
					String preName = paymentDueDatevalue.substring(0, 2);
					String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length());
					String txt = "";
					if (preName.startsWith("LD")) {
						// after B/L Issue，取最早提单事件日期后几天

						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndEventIdOrderByEventTime(contract, ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUANTITY.getItem());
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, ItemEnum.getInstance().CONTRACT_EVENT_LOAD_QUANTITY.getItem());
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("CD")) {
						// after Contract，取合同签订日期后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(contract.getContractDate());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = format.format(lastTime.getTime());
							}
						} else {
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(contract.getContractDate());
							lastTime.add(Calendar.DAY_OF_YEAR, 0);
							txt = format.format(lastTime.getTime());
						}
					} else if (preName.startsWith("DD")) {
						// Determine the date，取准确日期
						txt = lastName;

					} else if (preName.startsWith("BD")) {
						// days before Laycan Start
						Integer lastDay = 0;
						if (!lastName.equals("")) {
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Calendar date = Calendar.getInstance();
								date.setTime(resourceItem.getLaycanStartDate());
								date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
								txt = format.format(date.getTime());
							}
						} else {
							Calendar date = Calendar.getInstance();
							date.setTime(resourceItem.getLaycanStartDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
							txt = format.format(date.getTime());
						}
					} else if (preName.startsWith("SD")) {
						// after Vessel Pass SG，取经过新加坡的船移动事件后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndSubeventTypeOrderByEventTime(contract, ItemEnum.getInstance().CONTRACT_EVENT_SG_ETA.getItem());
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndSubeventTypeOrderByEventTime(contract, ItemEnum.getInstance().CONTRACT_EVENT_SG_ETA.getItem());
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}
						}
					}
					return txt;
				}
			}
		});
		
		pagedFilterTable.addGeneratedColumn("picComment", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String picComment = (String) item.getItemProperty("picComment").getValue();
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
				
				if(picComment==null){
					picComment = "Click Add";
				}
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(picComment);
				btnLayout.addComponent(btn);
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener(e -> {
					UpdatePICCommentWindow window = context.getBean(UpdatePICCommentWindow.class);
					window.initData(resourceItem,LCManagementView.this);
					UI.getCurrent().addWindow(window);
				});
				return btnLayout;
			}
		});
		
		
		pagedFilterTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				com.vaadin.v7.data.Item item = source.getItem(itemId);
				String resourceRef = (String) item.getItemProperty("resource_ref").getValue();
				Contractresource resourceItem  = contractresourceService.findByResourceRef(resourceRef);
				LCRequest lcRequest = lcRequestService.findByResource(resourceItem);
				
				HorizontalLayout btnLayout = new HorizontalLayout();
				if(lcRequest.getEditStatus()==1){
					Button btn = new Button(StringConstants.Complete);
					btnLayout.addComponent(btn);
					btn.addStyleName("link erp-txt-blue");
					btn.addClickListener(e -> {
						lcRequest.setEditStatus(0);
						lcRequestService.save(lcRequest);
						refresh();
					});			
				}else{
					Button btn = new Button(StringConstants.DELETE);
					btnLayout.addComponent(btn);
					btn.addStyleName("link erp-txt-blue");
					btn.addClickListener(e -> {
						lcRequest.setEditStatus(2);
						lcRequestService.save(lcRequest);
						refresh();
					});
				}
				
				return btnLayout;
			}
		});
		
		pagedFilterTable.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("LC Management", pagedFilterTable);

			CustFileDownloader downloader = new CustFileDownloader(new StreamResource(tableExport, "LC Management.xlsx"));
			downloader.extend(exportBT);
		});

		pagedFilterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					com.vaadin.v7.data.Item item = event.getItem();
					String contractId = (String) item.getItemProperty("contract_ref").getValue();
					Contract contract = contractService.findByContractId(contractId);
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contract);
					view.setSelectedTab(view.getLcSheet());
				}

			}
		});

		return ActionLayout;
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b80a9deb-8979-11e7-8868-005056be5fdf");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);
		ErpFilterGenerator blFilterGenerator = new ErpFilterGenerator();
		blFilterGenerator.setSelectFilterColumns("resource_ref","buyer","userid","vessel_name", "issuingBank","status");
		filterTable.setFilterGenerator(blFilterGenerator);
		container = new ErpIndexedContainer(tabsMap);
		filterTable.setContainerDataSource(container);
		for (Entry<String, String> entry : headerEndatas.entrySet()) {
			filterTable.setColumnHeader(entry.getKey(), entry.getValue());
		}
		container.addAll(datas);
		return filterTable;
	}


	public void refresh(){
		datas = reportService.findMapObj(StringConstants.ISSUANCE_MANAGEMENT_Query);
		container.removeAllItems();
		container = new ErpIndexedContainer(tabsMap);
		container.addAll(datas);
		pagedFilterTable.setContainerDataSource(container);
		pagedFilterTable.refreshRowCache();
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	@Override
	public String getPathName() {
		return "B/L Issuance Management";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return ISSUANCE_MANAGEMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ReportView.REPORT_VIEW;
	}
}
