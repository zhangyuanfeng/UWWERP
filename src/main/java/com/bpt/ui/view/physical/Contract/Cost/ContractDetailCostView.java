package com.bpt.ui.view.physical.Contract.Cost;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.User;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractresourcePriceForecastService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.view.physical.Contract.Invoice.AddContractInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Invoice.ContractInvoiceView;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceRefresh;
import com.bpt.util.ERPPanel;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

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
	private ConfirmButton costCancel;

	private ERPPanel otherPanel;
	private BeanItemContainer<ContractCost> otherContainer;
	private Table otherTable;
	private Button addCost;
	private Button addOtherCost;
	private Button addInvoice;
	private Button addOtherInvoice;
	private Button addBatchInvoice;
	private TabSheet tabSheet;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractresourcePriceForecastService contractresourceforcastService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private BillLadingService billLadingService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	
	
	private TaskService taskService;
	private RuntimeService runtimeService;

	private List<ContractCost> commodityCostList = new ArrayList<>();
	private List<ContractCost> otherCostList = new ArrayList<>();
	private ApplicationContext context;
	

	public ContractDetailCostView(@Autowired ApplicationContext context) {
		// this.context = context;
		contract = new Contract();
		this.context = context;
		contractCostService = context.getBean(ContractCostService.class);
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		taskService = context.getBean(TaskService.class);
		runtimeService = context.getBean(RuntimeService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		billLadingService = context.getBean(BillLadingService.class);
		contractresourceforcastService = context.getBean(ContractresourcePriceForecastService.class);
		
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

		// 生成发票
		addInvoice = new Button(StringConstants.New_Invoice);
		panel.addHeaderBtns(addInvoice);
		addInvoice.addStyleName("erp-btn erp-primary");
		addInvoice.addClickListener(e -> {
			addInvoiceByCost(commodityCostList);
		});

		
		//出口
		addBatchInvoice = new Button("Batch Create Pro Inv");
		panel.addHeaderBtns(addBatchInvoice);
		addBatchInvoice.addStyleName("erp-btn erp-primary");
		addBatchInvoice.addClickListener(e -> {
			addBatchInvoiceByCost(commodityCostList);
		});
		
		
		// Commodity Cost
		Label commodityCost = new Label(StringConstants.Commodity_Cost);
		panel.addBodyContent(commodityCost);

		// 表格
		table = new Table();
		panel.addBodyContent(table);
		table.setWidth("100%");
		table.setHeight("500px");
		table.addStyleName("erp-table erp-table-striped components-inside erp-mb-10");

		container = new BeanItemContainer<ContractCost>(ContractCost.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("isSelected", StringConstants.IS_SELETED);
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

		table.addGeneratedColumn("isSelected", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost commodityCost = (ContractCost) itemId;
				if (contractInvoiceDetailService.findByContractCost(commodityCost).size() > 0)
					return null;

				CheckBox checkBox = new CheckBox();
				checkBox.setValue(commodityCostList.contains(commodityCost));
				checkBox.addValueChangeListener((e) -> {
					if (checkBox.getValue()) {
						if (commodityCostList.size() > 0 && commodityCostList.get(0).getContractresource()!=null) {
							if (!commodityCostList.get(0).getContractresource().getId()
									.equals(commodityCost.getContractresource().getId())) {
								NotificationUtil.error("Please select the cost of the same resource!");
								checkBox.setValue(false);
							} else {
								commodityCostList.add(commodityCost);
							}
						} else {
							commodityCostList.add(commodityCost);
						}
					} else {
						if (commodityCostList.contains(commodityCost))
							commodityCostList.remove(commodityCost);
					}
					table.refreshRowCache();
				});

				return checkBox;
			}
		});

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
					ConfirmButton editButton = new ConfirmButton(StringConstants.Confirm,
							StringConstants.CONFIRM_CONFIRM);
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {
						Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
						ContractCost cost = contractCostService.findById(elementData.getId());
						cost.setStatus(item);
						contractCostService.save(cost);
						initDate(contract, true);
					});
				}

				if (!(elementData.getStatus() != null
						&& elementData.getStatus().getId() == ItemConstants.ITEM_COST_CANCEL)) {
					costCancel = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						String msg = "";

						ContractCost cc = new ContractCost();
						cc.setId(elementData.getId());
						List<ContractInvoiceDetail> contractInvoiceList = contractInvoiceDetailService
								.findByContractCost(cc);

						if (!ObjectUtils.isEmpty(contractInvoiceList)) {
							StringBuffer sb = new StringBuffer();

							for (ContractInvoiceDetail detail : contractInvoiceList) {
								ContractInvoice contractInvoice = detail.getContractInvoice();

								if (contractInvoice.getInvoiceStatusId() != null && contractInvoice.getInvoiceStatusId()
										.getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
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
							
							if(cost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_FINAL.getId()&&cost.getContractresource()!=null) {
								ContractResourcePriceForcast contractresourceforcast =  contractresourceforcastService.findByContractresource(cost.getContractresource());
								contractresourceforcast.setPricecenterFinal(new BigDecimal(0));
								contractresourceforcastService.save(contractresourceforcast);
							}

							initDate(contract, true);

							List<Task> taskList = taskService.createTaskQuery()
									.processVariableValueEquals("eventType", "ComodityCost")
									.processVariableValueEquals("eventId", new Integer(elementData.getId()).toString())
									.list();
							for (Task task : taskList) {
								runtimeService.messageEventReceived("cancelMessage", task.getExecutionId());
							}

						} else {
							NotificationUtil.error(msg);
							return;
						}

					});
				}		
				
				//copy
				ConfirmButton copyButton = new ConfirmButton(StringConstants.COPY,StringConstants.CONFIRM_COPY);
				operationLayout.addComponent(copyButton);
				copyButton.addStyleName("link erp-txt-blue");
				copyButton.addClickListener(e -> {
					ContractCost newContractCost = contractCostService.copyCost(elementData, getCurrentUser());
					container.addBean(newContractCost);
					NotificationUtil.success("Copy Cost success!");
				});
				
				return operationLayout;
			}
		});

		table.setVisibleColumns("isSelected", "contractResource", "costType", "counterparty", "date", "unit_price",
				"quantity", "amount", "currency", "detail", "paymentTerm", "paymentRole", "status", "InvoiceStatus",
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
			AddOtherCostWindow addOtherCostWindow = new AddOtherCostWindow(context);
			addOtherCostWindow.initOtherCost(contract, ItemConstants.GROUP_OTHER_COST_TYPE);
			addOtherCostWindow.setWidth("900px");
			UI.getCurrent().addWindow(addOtherCostWindow);
		});

		//
		// 生成发票
		addOtherInvoice = new Button(StringConstants.New_Invoice);
		otherPanel.addHeaderBtns(addOtherInvoice);
		addOtherInvoice.addStyleName("erp-btn erp-primary");
		addOtherInvoice.addClickListener(e -> {
			addInvoiceByCost(otherCostList);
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

		otherTable.setColumnHeader("isSelected", StringConstants.IS_SELETED);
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

		otherTable.addGeneratedColumn("isSelected", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractCost commodityCost = (ContractCost) itemId;
				if (contractInvoiceDetailService.findByContractCost(commodityCost).size() > 0)
					return null;

				if (!commodityCost.getStatus().equals(ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem()))
					return null;

				CheckBox checkBox = new CheckBox();
				checkBox.setValue(otherCostList.contains(commodityCost));
				checkBox.addValueChangeListener((e) -> {
					if (checkBox.getValue()) {
						if (otherCostList.size() > 0 && otherCostList.get(0).getContractresource()!=null) {
							if (!otherCostList.get(0).getContractresource().getId()
									.equals(commodityCost.getContractresource().getId())) {
								NotificationUtil.error("Please select the cost of the same resource!");
								checkBox.setValue(false);
							} else {
								otherCostList.add(commodityCost);
							}
						} else {
							otherCostList.add(commodityCost);
						}
					} else {
						if (otherCostList.contains(commodityCost))
							otherCostList.remove(commodityCost);
					}
					otherTable.refreshRowCache();
				});

				return checkBox;
			}
		});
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
					browseContractCostWindow.setWidth("1000px");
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
					costCancel = new ConfirmButton(StringConstants.Cancel, StringConstants.CONFIRM_CANCEL);
					costCancel.addStyleName("link erp-txt-blue");
					operationLayout.addComponent(costCancel);
					costCancel.addClickListener(e -> {

						ContractCost cc = new ContractCost();
						cc.setId(elementData.getId());
						List<ContractInvoiceDetail> invoiceDetailList = contractInvoiceDetailService
								.findByContractCost(cc);
						if (!ObjectUtils.isEmpty(invoiceDetailList)) {
							StringBuffer sb = new StringBuffer();

							for (ContractInvoiceDetail detail : invoiceDetailList) {
								ContractInvoice contractInvoice = detail.getContractInvoice();

								if (contractInvoice.getInvoiceStatusId() != null && contractInvoice.getInvoiceStatusId()
										.getId() == ItemConstants.ITEM_INVOICE_CANCEL) {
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

								initDate(contract, true);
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

							initDate(contract, true);
						}
					});

				}

				if (elementData.getStatus().getName().equals("Unconfirm")) {
					ConfirmButton editButton = new ConfirmButton("confirm");
					operationLayout.addComponent(editButton);
					editButton.addStyleName("link erp-txt-blue");
					editButton.addClickListener(e -> {

						Item item = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
						ContractCost cost = contractCostService.findById(elementData.getId());
						cost.setStatus(item);
						contractCostService.save(cost);
						initDate(contract, true);

					});
				}
				
				if(elementData.getCostType().getId().intValue() == ItemEnum.getInstance().OTHER_COST_TYPE_DEMURRAGE.getId()
						|| elementData.getCostType().getId().intValue() == ItemEnum.getInstance().OTHER_COST_TYPE_DESPATCH.getId()
						|| elementData.getCostType().getId().intValue() == ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_DIFFERENTIAL.getId()) {
					if(elementData.getContract().getRoleId().getId().intValue()==ItemConstants.ITEM_ROLE_BUYER) {
						Contractresource cr = elementData.getContractresource();
						if(cr!=null) {
							List<Contractresource> sellResouceList = contractresourceService.findByCounterpartyResource(cr);
							List<Company> companyList = new ArrayList<>();
							for (String c : applicationConfiguration.getEquivalentIntLe()) {
								companyList.add(companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
							}
							
							boolean costPsu = false;
							Contractresource exportCR = null;
							for(Contractresource sellcr:sellResouceList) {
								if(companyList.contains(sellcr.getContract().getCounterpartyId())) {
									List<ContractCost> costList = contractCostService.findByContractresourceAndCostTypeAndStatusAndCostStage(sellcr, elementData.getCostType(), ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem(),
											elementData.getCostStage());
									if(costList.size()==0) {
										costPsu = true;
										exportCR = sellcr;
										break;
									}
								}
							}
							
							if(costPsu && exportCR!=null) {
								ConfirmButton exportButton = new ConfirmButton(StringConstants.Export,
										StringConstants.CONFIRM_COPYCOST_EXPORT);
								operationLayout.addComponent(exportButton);
								exportButton.addStyleName("link erp-txt-blue");
								exportButton.addClickListener(e -> {

									Contractresource exportCr = null;
									for(Contractresource sellcr:sellResouceList) {
										if(companyList.contains(sellcr.getContract().getCounterpartyId())) {
											List<ContractCost> costList = contractCostService.findByContractresourceAndCostTypeAndStatusAndCostStage(sellcr, elementData.getCostType(), ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem(),
													elementData.getCostStage());
											if(costList.size()==0) {
												exportCr = sellcr;
												break;
											}
										}
									}
									
									List<Ladingbill> blList = billLadingService.findByResource(exportCr);
									BigDecimal buyQty = billLadingService.getLoadTotalQty(elementData.getContractresource());
									
									List<ContractEventFile> eventFileList = 
											contractEventFileService.findByEventLinkTypeAndEventLinkId("cost", elementData.getId());
									
									for(Ladingbill bl:blList){
										ContractCost exportCost = new ContractCost();
										exportCost.setContract(exportCr.getContract());
										exportCost.setContractresource(exportCr);
										exportCost.setCompany(exportCr.getContract().getCounterpartyId());
										exportCost.setCostStage(elementData.getCostStage());
										exportCost.setCostType(elementData.getCostType());
										exportCost.setCreateBy(getCurrentUser());
										exportCost.setCreateTime(new Date());
										exportCost.setCurrency(elementData.getCurrency());
										exportCost.setDate(elementData.getDate());
										exportCost.setBl(bl);
										exportCost.setDetail(bl.getBlRef()+":"+elementData.getDetail());
										if(elementData.getPaymentRole().getId().intValue()==ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()) {
											exportCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem());
										}else {
											exportCost.setPaymentRole(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem());
										}
										exportCost.setPaymentTerm(elementData.getPaymentTerm());
										exportCost.setUnit_price(elementData.getUnit_price());
										exportCost.setStatus(ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem());
										if(buyQty!=null&&buyQty.compareTo(new BigDecimal(0))>0) {
											exportCost.setQuantity(bl.getWeight());
											exportCost.setAmount(elementData.getAmount().multiply(bl.getWeight()).divide(buyQty, 2, BigDecimal.ROUND_HALF_UP));
										}
										exportCost = contractCostService.save(exportCost);
										
										for(ContractEventFile eventFile:eventFileList){
											ContractEventFile neweventFile = new ContractEventFile();
											neweventFile.setFileName(eventFile.getFileName());
											neweventFile.setFileLocation(eventFile.getFileLocation());
											neweventFile.setFileDescription(eventFile.getFileDescription());
											neweventFile.setEventLinkId(exportCost.getId());
											neweventFile.setEventLinkType("cost");
											neweventFile.setUploadTime(new Date());
											neweventFile.setUpLoadUser(eventFile.getUpLoadUser());
											neweventFile.setStatus(eventFile.getStatus());
											
											contractEventFileService.save(neweventFile);
										}
										
									}
									exportButton.setVisible(false);
								});
							}
						}
					}
				}
				
				//copy
				ConfirmButton copyButton = new ConfirmButton(StringConstants.COPY,StringConstants.CONFIRM_COPY);
				operationLayout.addComponent(copyButton);
				copyButton.addStyleName("link erp-txt-blue");
				copyButton.addClickListener(e -> {
					ContractCost newContractCost = contractCostService.copyCost(elementData, getCurrentUser());
					otherContainer.addBean(newContractCost);
					NotificationUtil.success("Copy Cost success!");
				});

				return operationLayout;
			}
		});

		otherTable.setVisibleColumns("isSelected", "contractResource", "costType", "counterparty", "date", "unit_price",
				"quantity", "amount", "currency", "detail", "paymentTerm", "paymentRole", "status", "InvoiceStatus",
				"PaymentStatus", "Action");

		tabSheet.addTab(panel).setCaption(StringConstants.Commodity_Cost);
		tabSheet.addTab(otherPanel).setCaption(StringConstants.Other_Cost);
	}

	public void initDate(Contract contract, Boolean edit) {
		this.contract = contract;
		// 隐藏addCost按钮
		if (this.contract != null && edit) {
			switch (this.contract.getStatusId().getId()) {
			case ItemConstants.CONTRACT_STATUS_ContractDraft:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractPosted:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractAmendPost:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractAmendReject:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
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
			case ItemConstants.CONTRACT_STATUS_TERMINATE:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_HEDGE:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_AMEND:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			case ItemConstants.CONTRACT_STATUS_ContractRejected:
				addCost.setVisible(true);
				addOtherCost.setVisible(true);
				break;
			default:
				addCost.setVisible(false);
				addOtherCost.setVisible(false);
				break;
			}
		}

		if (!edit) {
			addCost.setVisible(false);
			addOtherCost.setVisible(false);
		}

		commodityCostList.clear();
		otherCostList.clear();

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
		
		if(contract.getRoleId().getId().intValue()==ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {
			addBatchInvoice.setVisible(true);
		}else {
			addBatchInvoice.setVisible(false);
		}
	}
	
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 使用java8Stream来过滤非Cancel状态的元素，杀鸡焉用牛刀
	private List<ContractCost> filterCost(List<ContractCost> costs) {
		return costs.stream()
				.filter((e) -> !e.getStatus().getId().equals(ItemEnum.getInstance().COST_STATUS_CANCEL.getId()))
				.collect(Collectors.toList());
	}

	private void addInvoiceByCost(List<ContractCost> costs) {
		if (costs.size() == 0) {
			NotificationUtil.error("Please select a cost!");
			return;
		}

		List<ContractInvoiceDetail> newInvoiceDetailList = new ArrayList<>();
		for (ContractCost cost : costs) {
			ContractInvoiceDetail contractInvoiceDetail = new ContractInvoiceDetail();
			contractInvoiceDetail.setContractCost(cost);
			contractInvoiceDetail.setCurrency(cost.getCurrency());
			newInvoiceDetailList.add(contractInvoiceDetail);
		}

		AddContractInvoiceWindow addContractInvoiceWindow = new AddContractInvoiceWindow(context, new InvoiceRefresh() {
			public void refresh() {
				initDate(contract, true);
			};
		});
		addContractInvoiceWindow.initNewEvent(contract);
		addContractInvoiceWindow.setContract(contract);
		addContractInvoiceWindow.initEditInvoiceData(newInvoiceDetailList);
		addContractInvoiceWindow.updateTypeByCost();
		UI.getCurrent().addWindow(addContractInvoiceWindow);
	}

	private void addBatchInvoiceByCost(List<ContractCost> costs) {
		if (costs.size() == 0) {
			NotificationUtil.error("Please select a cost!");
			return;
		}

		int created = 0;
		List<ContractInvoiceDetail> newInvoiceDetailList = new ArrayList<>();
		for (ContractCost cost : costs) {
			
			//only for Prov Cost
			if(cost.getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId()) {
				ContractInvoice invoice = new ContractInvoice();
				
				invoice.setAmount(cost.getAmount());
				invoice.setContract(cost.getContract());
				invoice.setCounterpartyId(cost.getCompany());
				invoice.setCreateBy(cost.getCreateBy());
				invoice.setCreateDate(new Date());
				invoice.setCreateTime(new Date());
				invoice.setCurrency(cost.getCurrency());
				invoice.setDetail("System Batch Generate Inovice");
				
				invoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Approved.getItem());
				invoice.setInvoiceType(ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getItem());
				
				invoice.setInvoiceRef(contractInvoiceService.findInvoiceRef(cost.getContractresource(), cost.getContract(), invoice));
				
				Calendar calendar = Calendar.getInstance();
			    calendar.setTime(new Date());
			    calendar.add(Calendar.MONTH, 2);
			    
				invoice.setPaymentDueDate(calendar.getTime());
				invoice.setPaymentRole(cost.getPaymentRole());
				invoice.setPaymentMode(ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_TT.getItem());
				invoice.setPercentage(new BigDecimal("100"));
				invoice.setUpdateBy(cost.getCreateBy());
				invoice.setUpdateTime(new Date());
				
				invoice.setNoNeedFd(0);
				
				invoice = contractInvoiceService.save(invoice);
				
				ContractInvoiceDetail contractInvoiceDetail = new ContractInvoiceDetail();
				contractInvoiceDetail.setContractInvoice(invoice);
				contractInvoiceDetail.setContractCost(cost);
				contractInvoiceDetail.setCurrency(cost.getCurrency());
				contractInvoiceDetail.setAmount(cost.getAmount());
				newInvoiceDetailList.add(contractInvoiceDetail);
				
				contractInvoiceDetailService.save(contractInvoiceDetail);

				created ++;
			}
		}

		NotificationUtil.show(created+" Pro Invs Created Successful!");
		
		initDate(contract, true);
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract, true);
	}

	public TabSheet getTabSheet() {
		return tabSheet;
	}

	public void setTabSheet(TabSheet tabSheet) {
		this.tabSheet = tabSheet;
	}

	public ERPPanel getOtherPanel() {
		return otherPanel;
	}

	public void setOtherPanel(ERPPanel otherPanel) {
		this.otherPanel = otherPanel;
	}
}
