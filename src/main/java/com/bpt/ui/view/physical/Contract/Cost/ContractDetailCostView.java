package com.bpt.ui.view.physical.Contract.Cost;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.loi.BrowseLoiWindow;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailCostView extends CustomComponent implements CostRefresh {

	// private ApplicationContext context;

	private Contract contract;

	private ContractCostService contractCostService;
	private ContractPaymentDetailService contractPaymentDetailService;

	// 2017-02-24 BE-67
	private ERPPanel panel;
	private BeanItemContainer<ContractCost> container;
	private Table table;
	private Button costCancel;

	private ERPPanel otherPanel;
	private BeanItemContainer<ContractCost> otherContainer;
	private Table otherTable;
	private Button addCost;
	private Button addOtherCost;
	private TabSheet tabSheet;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	private TaskService taskService;
	private RuntimeService runtimeService;

	public ContractDetailCostView(@Autowired ApplicationContext context) {
		// this.context = context;
		contract = new Contract();

		contractCostService = context.getBean(ContractCostService.class);
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		taskService = context.getBean(TaskService.class);
		runtimeService = context.getBean(RuntimeService.class);

		setCaption(StringConstants.Contract_Cost);
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		setCompositionRoot(mainLayout);
		// mainLayout的样式不适用，需要修改。
		// mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable
		// erp-componentAutoHeight");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);

		tabSheet = new TabSheet();
		tabSheet.addStyleName("erp-tabs3");
		tabSheet.setSizeFull();
		mainLayout.addComponent(tabSheet);
		// 2017-02-24 BE-67
		// 自定义容器
		panel = new ERPPanel();
		// mainLayout.addComponent(panel);
		panel.setHeight("");
		panel.setHeader(StringConstants.CONTRACT_REFERENCE);

		// 按钮-新增其他费用 sj
		addCost = new Button(StringConstants.New_Cost);
		panel.addHeaderBtns(addCost);
		addCost.addStyleName("erp-btn erp-primary");
		addCost.addClickListener(e -> {
			AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context,
					ContractDetailCostView.this);
			addContractEventWindow.initNewCost(contract, ItemConstants.GROUP_COMODITY_COST_TYPE);
			addContractEventWindow.setWidth("900px");
			UI.getCurrent().addWindow(addContractEventWindow);
		});

		// Commodity Cost
		Label commodityCost = new Label(StringConstants.Commodity_Cost);
		panel.addBodyContent(commodityCost);

		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.setHeight("500px");
		table.addStyleName("erp-table erp-table-striped erp-mb-10");

		container = new BeanItemContainer<ContractCost>(ContractCost.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("contractResource", StringConstants.Cost_Center);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("counterparty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("date", StringConstants.Charge_Time);
		table.setColumnHeader("unit_price", StringConstants.Unit_Price);
		table.setColumnHeader("quantity", StringConstants.QUANTITY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("detail", StringConstants.Detail);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("InvoiceStatus", "Invoice" + StringConstants.STATUS);
		table.setColumnHeader("PaymentStatus", "Payment" + StringConstants.STATUS);
		table.setColumnHeader("Action", StringConstants.ACTION);

		table.addStyleName("components-inside");

		table.addGeneratedColumn("contractResource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getContractresource() != null) {
					return new Label(elementData.getContractresource().getResourceRef());
				} else {
					return new Label(elementData.getContract().getContractId());
				}

			}
		});

		table.addGeneratedColumn("costType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCostType().getName());

			}
		});

		table.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCompany().getCompanyCode());

			}
		});

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		table.addGeneratedColumn("date", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getDate() != null)
					return new Label(sdf.format(elementData.getDate()));
				else
					return new Label();
			}
		});
		table.addGeneratedColumn("unit_price", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return source.getItem(itemId).getItemProperty(columnId).getValue();

			}
		});
		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCurrency().getName());

			}
		});

		table.addGeneratedColumn("detail", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getDetail());

			}
		});

		table.addGeneratedColumn("paymentTerm", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getPaymentTerm() == null ? "" : elementData.getPaymentTerm().getName());

			}
		});

		table.addGeneratedColumn("paymentRole", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getPaymentRole() == null ? "" : elementData.getPaymentRole().getName());

			}
		});

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getStatus() == null ? "" : elementData.getStatus().getName());

			}
		});

		table.addGeneratedColumn("InvoiceStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				List<ContractInvoice> list = contractInvoiceDetailService
						.findContractInvoiceByContractCost(elementData);

				StringBuffer sb = new StringBuffer();
				if (ObjectUtils.isEmpty(list)) {
					return new Label();
				} else {
					for (ContractInvoice tmp : list) {

						if (tmp.getInvoiceStatusId() == null) {
							continue;
						} else {
							sb.append(sb.toString().equals("") ? "" : "/ ").append(tmp.getInvoiceRef()).append(": ")
									.append(tmp.getInvoiceStatusId().getName());
						}
					}
				}

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("PaymentStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				List<ContractPayment> list = contractPaymentDetailService.findPaymentByContractCost(elementData);

				StringBuffer sb = new StringBuffer();
				if (ObjectUtils.isEmpty(list)) {
					return new Label();
				} else {
					for (ContractPayment tmp : list) {

						if (tmp.getPaymentStatus() == null) {
							continue;
						} else {
							sb.append(sb.toString().equals("") ? "" : "/ ").append(tmp.getPaymentRef()).append(": ")
									.append(tmp.getPaymentStatus().getName());
						}
					}
				}

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();

				Button BrowseBtn = new Button("Browse");
				operationLayout.addComponent(BrowseBtn);
				BrowseBtn.setStyleName("erp-txt-blue link");
				BrowseBtn.addClickListener(e -> {
					ComodityCostWindows browseContractCostWindow = context.getBean(ComodityCostWindows.class);
					browseContractCostWindow.initData(elementData);
					browseContractCostWindow.setWidth("1000px");
					UI.getCurrent().addWindow(browseContractCostWindow);
				});
				/** 编辑cost */
				if (elementData.getStatus().getId() == ItemConstants.Item_Cost_Draft) {
					Button editButton = new Button(StringConstants.EDIT);
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						AddCostWindow addCostWindow = new AddCostWindow(context, ContractDetailCostView.this);
						addCostWindow.initEditData(elementData, ItemConstants.GROUP_COMODITY_COST_TYPE);
						addCostWindow.setWidth("1200");
						UI.getCurrent().addWindow(addCostWindow);
					});
				}
				
				if (elementData.getStatus().getName().equals("Unconfirm")) {
					Button editButton = new Button("confirm");
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Confirm this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
								ContractCost cost = contractCostService.findById(elementData.getId());
								cost.setStatus(item);
								contractCostService.save(cost);
								initDate(contract);
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);
					});
				}

				if (!(elementData.getStatus() != null
						&& elementData.getStatus().getId() == ItemConstants.ITEM_COST_CANCEL)) {
					costCancel = new Button(StringConstants.Cancel);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Cancel this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								String msg = "";

								ContractCost cc = new ContractCost();
								cc.setId(elementData.getId());
								List<ContractInvoiceDetail> contractInvoiceList = contractInvoiceDetailService
										.findByContractCost(cc);

								if (!ObjectUtils.isEmpty(contractInvoiceList)) {
									StringBuffer sb = new StringBuffer();

									for (ContractInvoiceDetail detail : contractInvoiceList) {
										ContractInvoice contractInvoice = detail.getContractInvoice();

										if (contractInvoice.getInvoiceStatusId() != null && contractInvoice
												.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
											continue;
										} else {
											sb.append(sb.toString().equals("") ? "" : ",")
													.append(contractInvoice.getInvoiceRef());
										}
									}

									if (!sb.toString().equals("")) {

										msg = "The Cost associated invoice(" + sb.toString()
												+ ") is not cancelled and can not be cancelled.";
									}
								}

								if (msg.equals("")) {
									// 选取
									Item item = new Item();
									item.setId(ItemConstants.ITEM_COST_CANCEL);
									ContractCost cost = contractCostService.findById(elementData.getId());
									cost.setStatus(item);
									contractCostService.save(cost);

									initDate(contract);

									List<Task> taskList = taskService.createTaskQuery()
											.processVariableValueEquals("eventType", "ComodityCost")
											.processVariableValueEquals("eventId",
													new Integer(elementData.getId()).toString())
											.list();
									for (Task task : taskList) {
										runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
									}

								} else {
									NotificationUtil.error(msg);
									return;
								}
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);

					});
				}
				return operationLayout;
			}
		});

		table.setVisibleColumns("contractResource", "costType", "counterparty", "date", "unit_price", "quantity",
				"amount", "currency", "detail", "paymentTerm", "paymentRole", "status", "InvoiceStatus",
				"PaymentStatus", "Action");

		// 2017-02-24 BE-67
		// 自定义容器
		otherPanel = new ERPPanel();
		otherPanel.setHeight("");
		otherPanel.setHeader(StringConstants.CONTRACT_REFERENCE);

		// 按钮-新增其他费用 sj
		addOtherCost = new Button(StringConstants.New_Cost);
		otherPanel.addHeaderBtns(addOtherCost);
		addOtherCost.addStyleName("erp-btn erp-primary");
		addOtherCost.addClickListener(e -> {
			AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context,
					ContractDetailCostView.this);
			addContractEventWindow.initNewCost(contract, ItemConstants.GROUP_OTHER_COST_TYPE);
			addContractEventWindow.setWidth("900px");
			UI.getCurrent().addWindow(addContractEventWindow);
		});

		// Other Cost
		Label otherCost = new Label(StringConstants.Other_Cost);
		otherPanel.addBodyContent(otherCost);

		// 表格
		otherTable = new Table();
		otherPanel.addBodyContent(otherTable);
		otherTable.setWidth("100%");
		otherTable.setHeight("500px");
		otherTable.addStyleName("erp-table erp-table-striped");

		otherContainer = new BeanItemContainer<ContractCost>(ContractCost.class);
		otherTable.setContainerDataSource(otherContainer);

		otherTable.setColumnHeader("contractResource", StringConstants.Cost_Center);
		otherTable.setColumnHeader("costType", StringConstants.Cost_Type);
		otherTable.setColumnHeader("counterparty", StringConstants.COUNTER_PARTY);
		otherTable.setColumnHeader("date", StringConstants.Charge_Time);
		otherTable.setColumnHeader("unit_price", StringConstants.Unit_Price);
		otherTable.setColumnHeader("quantity", StringConstants.QUANTITY);
		otherTable.setColumnHeader("amount", StringConstants.AMOUNT);
		otherTable.setColumnHeader("currency", StringConstants.Currency);
		otherTable.setColumnHeader("detail", StringConstants.Detail);
		otherTable.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		otherTable.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		otherTable.setColumnHeader("status", StringConstants.STATUS);
		otherTable.setColumnHeader("InvoiceStatus", "Invoice" + StringConstants.STATUS);
		otherTable.setColumnHeader("PaymentStatus", "Payment" + StringConstants.STATUS);
		otherTable.setColumnHeader("Action", StringConstants.ACTION);
		otherTable.addStyleName("components-inside");

		otherTable.addGeneratedColumn("contractResource", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getContractresource() != null) {
					return new Label(elementData.getContractresource().getResourceRef());
				} else {
					return new Label(elementData.getContract().getContractId());
				}

			}
		});

		otherTable.addGeneratedColumn("costType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getCostType().getName());

			}
		});

		otherTable.addGeneratedColumn("counterparty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getCompany() == null || elementData.getCompany().getCompanyCode() == null)
					return null;

				return new Label(elementData.getCompany().getCompanyCode());

			}
		});

		otherTable.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				if (elementData.getCurrency() == null)
					return null;
				else
					return new Label(elementData.getCurrency().getName());

			}
		});

		otherTable.addGeneratedColumn("detail", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getDetail());

			}
		});

		otherTable.addGeneratedColumn("paymentTerm", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getPaymentTerm() == null ? "" : elementData.getPaymentTerm().getName());

			}
		});

		otherTable.addGeneratedColumn("paymentRole", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getPaymentRole() == null ? "" : elementData.getPaymentRole().getName());
			}
		});

		otherTable.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				return new Label(elementData.getStatus() == null ? "" : elementData.getStatus().getName());

			}
		});

		otherTable.addGeneratedColumn("InvoiceStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				List<ContractInvoice> list = contractInvoiceDetailService
						.findContractInvoiceByContractCost(elementData);

				StringBuffer sb = new StringBuffer();
				if (ObjectUtils.isEmpty(list)) {
					return new Label();
				} else {
					for (ContractInvoice tmp : list) {

						if (tmp.getInvoiceStatusId() == null) {
							continue;
						} else {
							sb.append(sb.toString().equals("") ? "" : "/ ").append(tmp.getInvoiceRef()).append(": ")
									.append(tmp.getInvoiceStatusId().getName());
						}
					}
				}

				return new Label(sb.toString());

			}
		});

		otherTable.addGeneratedColumn("PaymentStatus", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;

				List<ContractPayment> list = contractPaymentDetailService.findPaymentByContractCost(elementData);

				StringBuffer sb = new StringBuffer();
				if (ObjectUtils.isEmpty(list)) {
					return new Label();
				} else {
					for (ContractPayment tmp : list) {

						if (tmp.getPaymentStatus() == null) {
							continue;
						} else {
							sb.append(sb.toString().equals("") ? "" : "/ ").append(tmp.getPaymentStatus()).append(": ")
									.append(tmp.getPaymentStatus().getName());
						}
					}
				}

				return new Label(sb.toString());

			}
		});

		otherTable.addGeneratedColumn("Action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost elementData = (ContractCost) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				operationLayout.addComponents(BrowseBtn);
				BrowseBtn.setStyleName("erp-txt-blue link");
				BrowseBtn.addClickListener(e -> {
					BrowseContractCostWindow browseContractCostWindow = context.getBean(BrowseContractCostWindow.class);
					browseContractCostWindow.initBrowseData(elementData);
					UI.getCurrent().addWindow(browseContractCostWindow);
				});

				if (elementData.getStatus() != null
						&& elementData.getStatus().getId() == ItemConstants.Item_Cost_Draft) {
					Button editButton = new Button(StringConstants.EDIT);
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						AddCostWindow addCostWindow = new AddCostWindow(context, ContractDetailCostView.this);
						addCostWindow.initEditData(elementData, ItemConstants.GROUP_OTHER_COST_TYPE);
						addCostWindow.setWidth("1200");
						UI.getCurrent().addWindow(addCostWindow);
					});
				}

				// 不是cancel状态的显示cancel按钮
				if (!(elementData.getStatus() != null
						&& elementData.getStatus().getId() == ItemConstants.ITEM_COST_CANCEL)) {
					costCancel = new Button(StringConstants.Cancel);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Cancel this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								ContractCost cc = new ContractCost();
								cc.setId(elementData.getId());
								List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
										.findByContractCost(cc);
								if (!ObjectUtils.isEmpty(invoiceDetailList)) {
									StringBuffer sb = new StringBuffer();

									for (ContractInvoiceDetail detail : invoiceDetailList) {
										ContractInvoice contractInvoice = detail.getContractInvoice();

										if (contractInvoice.getInvoiceStatusId() != null && contractInvoice
												.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
											continue;
										} else {
											sb.append(sb.toString().equals("") ? "" : ",")
													.append(contractInvoice.getInvoiceRef());
										}
									}

									if (sb.toString().equals("")) {
										// 选取
										Item item = new Item();
										item.setId(ItemConstants.ITEM_COST_CANCEL);
										ContractCost cost = contractCostService.findById(elementData.getId());
										cost.setStatus(item);
										contractCostService.save(cost);

										initDate(contract);
									} else {
										NotificationUtil.error("The Cost associated invoice(" + sb.toString()
												+ ") is not cancelled and can not be cancelled.");
										return;
									}
								} else {
									// 选取
									Item item = new Item();
									item.setId(ItemConstants.ITEM_COST_CANCEL);
									ContractCost cost = contractCostService.findById(elementData.getId());
									cost.setStatus(item);
									contractCostService.save(cost);

									initDate(contract);
								}
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);

					});

				}

				if (elementData.getStatus().getName().equals("Unconfirm")) {
					Button editButton = new Button("confirm");
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						// 消息提示框
						MessageBox box = new MessageBox();
						box.setBtnConfirmIcon();
						box.setInfo("Do You Want to Confirm this Cost?");
						box.setYesBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								// 保存的提示确认框
								box.close();

								Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
								ContractCost cost = contractCostService.findById(elementData.getId());
								cost.setStatus(item);
								contractCostService.save(cost);
								initDate(contract);
							}
						});
						box.setNoBtnEvent(new ClickListener() {
							@Override
							public void buttonClick(ClickEvent event) {
								box.close();
							}
						});
						UI.getCurrent().addWindow(box);
					});
				}
				
				return operationLayout;
			}
		});

		otherTable.setVisibleColumns("contractResource", "costType", "counterparty", "date", "unit_price", "quantity",
				"amount", "currency", "detail", "paymentTerm", "paymentRole", "status", "InvoiceStatus",
				"PaymentStatus", "Action");

		tabSheet.addTab(panel).setCaption(StringConstants.Commodity_Cost);
		tabSheet.addTab(otherPanel).setCaption(StringConstants.Other_Cost);
	}

	public void initDate(Contract contract) {
		this.contract = contract;
		// 隐藏addCost按钮
		if (this.contract != null) {
			switch (this.contract.getStatusId().getId()) {
			case ItemConstants.CONTRACT_STATUS_ContractConfirmed:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractSigned:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractFulfill:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_AMEND:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			default:
				addCost.setVisible(false);
				addOtherCost.setVisible(false);
				break;
			}
		}

		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_COMODITY_COST_TYPE);

		panel.setHeader("Contract Reference: " + contract.getContractId());
		container.removeAllItems();
		container.addAll(filterCost(contractCostService.findByContractAndCostTypeItemGroup(contract, group)));
		table.setPageLength(container.size());

		group.setId(ItemConstants.GROUP_OTHER_COST_TYPE);

		otherPanel.setHeader("Contract Reference: " + contract.getContractId());
		otherContainer.removeAllItems();
		otherContainer.addAll(filterCost(contractCostService.findByContractAndCostTypeItemGroup(contract, group)));
		otherTable.setPageLength(otherContainer.size());
	}


	// 使用java8Stream来过滤非Cancel状态的元素，杀鸡焉用牛刀
	private List<ContractCost> filterCost(List<ContractCost> costs) {
		return costs.stream()
				.filter((e) -> !e.getStatus().getId().equals(ItemEnum.getInstance().COST_STATUS_CANCEL.getId()))
				.collect(Collectors.toList());
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract);
	}
}
