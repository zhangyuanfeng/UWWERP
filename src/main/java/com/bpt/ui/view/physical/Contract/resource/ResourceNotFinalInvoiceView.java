package com.bpt.ui.view.physical.Contract.resource;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ResourceNotFinalInvoiceService;
import com.bpt.ui.component.ErpFilterGenerator;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.PhysicalView;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

/**
 * 资源未开尾款发票情况
 * 
 * @author 宋永
 *
 */
@SuppressWarnings("serial")
@UIScope
@SpringView(name = ResourceNotFinalInvoiceView.RESOURCE_NOT_FINAL_INVOICE_VIEW)
public class ResourceNotFinalInvoiceView extends CustomComponent implements BaseView {

	public static final String RESOURCE_NOT_FINAL_INVOICE_VIEW = "resourceNotFinalInvoiceView";

	private ResourceNotFinalInvoiceRequest request = new ResourceNotFinalInvoiceRequest();
	private MainMenu mainMenu;
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private BeanItemContainer<ResourceNotFinalInvoiceResponse> container;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ResourceNotFinalInvoiceService resourceNotFinalInvoiceService;

	@PostConstruct
	private void initView() {
		request.setCurrentUserId(getCurrentUser().getId());
		mainMenu = (MainMenu) UI.getCurrent().getData();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		pagedFilterTable = buildPagedFilterTable();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		mainLayout.addComponent(pagedFilterTable);
		mainLayout.addComponent(pagedFilterTable.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(pagedFilterTable, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b897eafb-5736-11e8-aa2c-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					ResourceNotFinalInvoiceResponse contractRespond = (ResourceNotFinalInvoiceResponse) event
							.getItemId();
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
					view.setSelectedTab(view.getContractInvoiceView());
				}

			}
		});

		filterTable.setFilterDecorator(new PaymentDecorator());
		ErpFilterGenerator erpFilterGenerator = new ErpFilterGenerator();
		erpFilterGenerator.setSelectFilterColumns("profitCenter", "commodity", "commodityNameCn");
		filterTable.setFilterGenerator(erpFilterGenerator);

		container = new BeanItemContainer<ResourceNotFinalInvoiceResponse>(ResourceNotFinalInvoiceResponse.class);
		filterTable.setContainerDataSource(container);

		filterTable.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		filterTable.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		filterTable.setColumnHeader("statusName", StringConstants.Contract_Status);
		filterTable.setColumnHeader("statusId", StringConstants.Contract_Status_id);
		filterTable.setColumnHeader("contractResourceRef", StringConstants.RESOURCE_REF);
		filterTable.setColumnHeader("roleName", StringConstants.Contract_Role);
		filterTable.setColumnHeader("shipName", StringConstants.NAMEA_OF_VESSEL);
		filterTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		filterTable.setColumnHeader("regardAs", StringConstants.Regard_as_Counterpart);
		filterTable.setColumnHeader("broker", StringConstants.BROKER);
		filterTable.setColumnHeader("contractType", StringConstants.Contract_Type);
		filterTable.setColumnHeader("commodity", StringConstants.COMMODITY);
		filterTable.setColumnHeader("commodityNameCn", StringConstants.Commodity_CN);
		filterTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		filterTable.setColumnHeader("laycan", StringConstants.LAYCAN);
		filterTable.setColumnHeader("price", StringConstants.PRICE);
		filterTable.setColumnHeader("lastLC", StringConstants.LATEST_LC_DATE);
		filterTable.setColumnHeader("updateTime", StringConstants.UPDATE_TIME);
		filterTable.setColumnHeader("createDate", StringConstants.CREATE_DATE);
		filterTable.setColumnHeader("contractDate", StringConstants.Contract_Date);
		filterTable.setColumnHeader("operationUser", StringConstants.OPERATION_USER);
		filterTable.setColumnHeader("updateDate", StringConstants.update_time);
		filterTable.setColumnHeader("teamName", StringConstants.TEAM_NAME);
		filterTable.setColumnHeader("rmbSales", StringConstants.RMB_SALES);

		filterTable.addGeneratedColumn("shipName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceNotFinalInvoiceResponse response = (ResourceNotFinalInvoiceResponse) itemId;
				String shipName = response.getShipName();
				if (shipName == null || shipName.isEmpty())
					return null;

				StringBuffer buffer = new StringBuffer();
				if (response.getShipCompanyCode() != null && response.getShipCompanyCode().equals("OLDENDORFF")) {
					buffer.append("<font style=\"color:red;\">").append(shipName).append("</font>");
				} else {
					buffer.append(shipName);
				}
				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceNotFinalInvoiceResponse response = (ResourceNotFinalInvoiceResponse) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(response.getContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(response.getContractRef()));
				});

				return btnLayout;
			}
		});

		filterTable.addGeneratedColumn("lastLC", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ResourceNotFinalInvoiceResponse response = (ResourceNotFinalInvoiceResponse) itemId;
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Contract contract = contractService.findById(response.getContractId());
				String paymentDueDatevalue = contract.getPaymentDueDate();
				if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
					return new Label("Unfilled", ContentMode.HTML);
				else {
					String preName = paymentDueDatevalue.substring(0, 2);
					String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();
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
								Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndEventIdOrderByEventTime(contract, eventType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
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
							if (lastDay >= 0 && response.getLaycanFromDate() != null) {
								Calendar date = Calendar.getInstance();
								date.setTime(response.getLaycanFromDate());
								date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
								txt = format.format(date.getTime());
							}
						} else if (response.getLaycanFromDate() != null) {
							Calendar date = Calendar.getInstance();
							date.setTime(response.getLaycanFromDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
							txt = format.format(date.getTime());
						}
					} else if (preName.startsWith("VN")) {
						// after B/L Issue，取最早提单事件日期后几天
						Integer lastDay = 0;
						lastDay = Integer.valueOf(lastName);
						if (lastDay >= 0) {
							Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = format.format(lastTime.getTime());
							}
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
								Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {
							Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}
						}
					} else if (preName.startsWith("DC")) {
						// after Custom Declaration，取报关事件后几天
						if (!lastName.equals("")) {
							Integer lastDay = 0;
							try {
								lastDay = Integer.valueOf(lastName);
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							if (lastDay >= 0) {
								Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
								List<ContractShipmentEvent> events = contractShipmentEventService
										.findByContractAndEventIdOrderByEventTime(contract, eventType);
								if (events.size() != 0) {
									ContractShipmentEvent event = events.get(0);
									Calendar lastTime = Calendar.getInstance();
									lastTime.setTime(event.getEventTime());
									lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
									txt = format.format(lastTime.getTime());
								}
							}
						} else {

							Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
							List<ContractShipmentEvent> events = contractShipmentEventService
									.findByContractAndEventIdOrderByEventTime(contract, eventType);
							if (events.size() != 0) {
								ContractShipmentEvent event = events.get(0);
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, 0);
								txt = format.format(lastTime.getTime());
							}

						}
					}
					return new Label(txt, ContentMode.HTML);
				}
			}
		});

		filterTable.setVisibleColumns("contractRef", "profitCenter", "statusName", "contractResourceRef", "regardAs",
				"roleName", "shipName", "counterParty", "broker", "contractType", "commodity", "commodityNameCn",
				"quantity", "laycan", "price", "lastLC", "createDate", "contractDate", "operationUser", "updateDate",
				"teamName", "rmbSales");
		return filterTable;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		refresh();
	}

	public void refresh() {
		container.removeAllItems();
		request.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<ResourceNotFinalInvoiceResponse> response = resourceNotFinalInvoiceService.findByRequest(request);
		container.addAll(response);
	}

	@Override
	public String getPathName() {
		return "Resource Not Invoice Book";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RESOURCE_NOT_FINAL_INVOICE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PhysicalView.PHYSICAL_VIEW;
	}

}
