package com.bpt.ui.view.physical.Contract;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRequest;
import com.bpt.ui.view.physical.Contract.MainDetail.respondrequest.ContractRespond;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@Component
@Scope("prototype")
public class ContractSummaryItemView extends CustomComponent {

	private BeanItemContainer<ContractRespond> container;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractStatusService contractStatusService;
	@Autowired
	private com.bpt.service.ContractShipmentEventService contractShipmentEventService;
	private MenuBar status;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractRequest contractRequest;

	private ContractRespond contractRespond = new ContractRespond();
	private ErpPagedFilterTable<IndexedContainer> pagedFilterTable;
	private MainMenu mainMenu;

	public ContractSummaryItemView(String caption, Item role, Date fromContractDate, Date toContractDate) {
		setCaption(caption);
		contractRespond.setCurrentUserId(getCurrentUser().getId());
		contractRespond.setRoleName(role.getName());
		contractRespond.setFromContractDate(fromContractDate);
		contractRespond.setToContractDate(toContractDate);
	}

	@PostConstruct
	public void init() {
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

	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable() {
		ErpPagedFilterTable<IndexedContainer> filterTable = context.getBean(ErpPagedFilterTable.class,
				"b42904f3-8970-11e7-8888-005056be5fdf");
		filterTable.setWidth("100%");
		filterTable.setSizeFull();
		filterTable.setFilterBarVisible(true);

		filterTable.addItemClickListener(new ItemClickListener() {

			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					ContractRespond contractRespond = (ContractRespond) event.getItemId();

					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));

				}

			}
		});

		filterTable.setFilterDecorator(new PaymentDecorator());
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();

		contractFilterGenerator.setSelectFilterColumns("profitCenter", "commodity", "commodityNameCn");

		filterTable.setFilterGenerator(contractFilterGenerator);

		container = new BeanItemContainer<ContractRespond>(ContractRespond.class);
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
				ContractRespond contractRespond = (ContractRespond) itemId;
				String shipName = contractRespond.getShipName();
				if (shipName == null || shipName.isEmpty())
					return null;

				StringBuffer buffer = new StringBuffer();

				String[] ships = shipName.split("/");
				for (int i = 0; i < ships.length; i++) {
					String ship = ships[i];
					String[] shipInfo = ship.split("#");
					if (ship.contains("#")) {
						if (shipInfo[1].equals("1")) {
							buffer.append("<font style=\"color:red;\">");
							buffer.append(shipInfo[0]);
							buffer.append("</font>");
						} else {
							buffer.append(shipInfo[0]);
						}
					} else {
						buffer.append(shipInfo[0]);
					}

					if (i < (ships.length - 1)) {
						buffer.append("/");
					}
				}

				return new Label(buffer.toString(), ContentMode.HTML);
			}
		});

		filterTable.addGeneratedColumn("contractRef", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				HorizontalLayout btnLayout = new HorizontalLayout();
				Button btn = new Button(contractRespond.getContractRef());
				btn.addStyleName("link erp-txt-blue");
				btnLayout.addComponent(btn);
				btn.addClickListener(e -> {
					UI.getCurrent().getNavigator().navigateTo(ContractDetail.CONTRACT_DETAIL);
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.initData(contractService.findByContractId(contractRespond.getContractRef()));
				});

				return btnLayout;
			}
		});

		filterTable.addGeneratedColumn("lastLC", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractRespond contractRespond = (ContractRespond) itemId;
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Contract contract = contractService.findById(contractRespond.getContractId());
				String paymentDueDatevalue = contract.getPaymentDueDate();
				if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
					return new Label("Unfilled", ContentMode.HTML);
				else {
					String preName = paymentDueDatevalue.substring(0, 2);
					String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();
					String txt = "";
					/*
					 * if (preName.equals("LD")) { txt = lastName + " days after B/L Issue Date"; }
					 * else if (preName.equals("CD")) { txt = lastName +
					 * " days after Contract Date"; } else if (preName.equals("DD")) { txt =
					 * "Determine the date " + lastName; } else if (preName.equals("BD")) { txt =
					 * lastName + " days before Laycan Start"; } else if (preName.equals("SD")) {
					 * txt = lastName + " days after Vessel Pass SG"; } else if
					 * (preName.equals("DC")) { txt = lastName + " days after Custom Declaration"; }
					 */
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
							if (lastDay >= 0 && contractRespond.getLaycanFromDate() != null) {
								Calendar date = Calendar.getInstance();
								date.setTime(contractRespond.getLaycanFromDate());
								date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
								txt = format.format(date.getTime());
							}
						} else if (contractRespond.getLaycanFromDate() != null) {
							Calendar date = Calendar.getInstance();
							date.setTime(contractRespond.getLaycanFromDate());
							date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
							txt = format.format(date.getTime());
						}
					}else if (preName.startsWith("VN")) {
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

	public void refresh() {
		container.removeAllItems();
		contractRespond.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<ContractRespond> respondOfferList = contractRequest.queryContract(contractRespond);
		container.addAll(respondOfferList);
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		status = new MenuBar();
		status.addStyleName("erp-menubar");
		mainLayout.addComponent(status);
		List<ContractStatus> contractStatusList = contractStatusService.findStatusName("Contract");
		for (ContractStatus contractStatus : contractStatusList) {
			String newName = contractStatus.getStatusName().substring(9);
			status.addItem(newName, new SearchCommand(contractStatus)).setCheckable(true);
		}

		Button refreshBtn = new Button(StringConstants.Refresh);
		refreshBtn.setIcon(FontAwesome.REFRESH);
		refreshBtn.addStyleName("erp-btn erp-primary erp-pull-right");
		refreshBtn.addClickListener(e -> {
			refresh();
		});
		mainLayout.addComponent(refreshBtn);

		return mainLayout;
	}

	class SearchCommand implements Command {

		private ContractStatus contractStatus;

		public SearchCommand(ContractStatus contractStatus) {
			this.contractStatus = contractStatus;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			updateData(contractStatus);
		}

	}

	public void updateData(ContractStatus contractStatus) {
		// 将被选中的菜单
		MenuItem selectedItem = null;
		List<MenuItem> items = status.getItems();
		// 遍历菜单，设置默认状态，找出要被选择的菜单
		for (MenuItem item : items) {
			if (item.getText() != null && contractStatus.getStatusName() != null
					&& item.getText().equals(contractStatus.getStatusName().substring(9))) {
				selectedItem = item;
			}
			item.setChecked(false);
		}
		if (contractStatus == null || contractStatus.getStatusName().equals(contractRespond.getStatusName())) {
			selectedItem.setChecked(false);
			contractRespond.setStatusName(null);
		} else {
			selectedItem.setChecked(true);
			contractRespond.setStatusName(contractStatus.getStatusName());
		}
		refresh();

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
