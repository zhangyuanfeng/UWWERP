package com.bpt.ui.view.physical.Contract.Payment.search;

import java.text.SimpleDateFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.activiti.engine.HistoryService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.service.PaymentSearchService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.menu.MainMenu;
import com.bpt.ui.view.finance.payment.UpdatePayMentWindow;
import com.bpt.ui.view.finance.payment.search.MakePaymentResponse;
import com.bpt.ui.view.physical.Contract.Payment.AddContractPaymentWindow;
import com.bpt.ui.view.physical.Contract.Payment.BrowsePaymentWindow;
import com.bpt.ui.view.physical.Contract.Payment.PaymentDecorator;
import com.bpt.ui.view.physical.Contract.Payment.PaymentView;
import com.bpt.ui.view.physical.Contract.Payment.UploadAttachmentWindow;
import com.bpt.ui.view.physical.Contract.log.LogWindow;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.v7.event.ItemClickEvent;
import com.vaadin.v7.event.ItemClickEvent.ItemClickListener;
//import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PaymentSearch extends CustomComponent {

	@Autowired
	private ApplicationContext context;
	@Autowired
	private PaymentSearchService tableSearchService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private HistoryService historyService;

	private PaymentView paymentView;
	private MenuBar statusMenuBar;
	private Button addPayment;
	private BeanItemContainer<PaymentResponse> container;
	private Button setPaymentRequest;

	private PaymentRequest paymentRequest = new PaymentRequest();
	private TableExport tableExport;
	private ErpPagedFilterTable<IndexedContainer> table;
	private MainMenu mainMenu;
	public PaymentSearch(Item paymentRole, PaymentView paymentView) {
		paymentRequest.setPaymentRole(paymentRole);
		
		if(paymentRole.getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
			setCaption(StringConstants.RECEIVING_LIST);
		}else {
			setCaption(StringConstants.PAYMENT_LIST);
		}
		
		this.paymentView = paymentView;
	}
	
	@PostConstruct
	private void init() {
		mainMenu = (MainMenu) UI.getCurrent().getData();
		paymentRequest.setCurrentUserId(getCurrentUser().getId());
		initUI();
		initEvent();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
	public PaymentRequest getPaymentRequest() {
		return paymentRequest;
	}

	public void updateData() {
		container.removeAllItems();
		if(mainMenu!=null&&mainMenu.getCompanyTeamId()!=null)
			paymentRequest.setCompanyTeamId(mainMenu.getCompanyTeamId());
		List<PaymentResponse> paymentResponses = tableSearchService.findPaymentBySql(paymentRequest);
		container.addAll(paymentResponses);
	}

	public void pageSort() {
		if (paymentRequest.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
			table.setColumnHeader("paymentRef", StringConstants.Receiving_No);
			table.setColumnHeader("bankCompanyCode", StringConstants.Receiving_bank);
			table.setColumnHeader("account", StringConstants.Receiving_account);
			table.setColumnHeader("paymentDate", StringConstants.Date_of_receive);

			table.setVisibleColumns("paymentRef", "dnRef", "statusName", "resourceRef", "contractRef", "roleName",
					"counterCompanyCode", "settlementCompanyCode", "amount","bankCharge", "operationUserName", "paymentTermsName",
					"bankCompanyCode", "account", "paymentDate", "MT", "inputDate", "inputUserName", "updateTime",
					"action");
		} else {
			table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
			table.setColumnHeader("bankCompanyCode", StringConstants.Payment_bank);
			table.setColumnHeader("account", StringConstants.Payment_account);
			table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
			table.setColumnHeader("paymentDueDate", StringConstants.Payment_Due_Date);

			table.setVisibleColumns("paymentRef", "statusName", "resourceRef", "contractRef", "roleName",
					"counterCompanyCode", "settlementCompanyCode", "amount","bankCharge", "operationUserName", "paymentTermsName","paymentDueDate",
					"bankCompanyCode", "account", "paymentDate", "MT", "inputDate", "inputUserName", "updateTime",
					"action");
		}
	}



	private void initEvent() {
		setPaymentRequest.addClickListener(e -> {
			Window window = context.getBean(PaymentRequestWindow.class, this);
			UI.getCurrent().addWindow(window);
		});

		addPayment.addClickListener(e -> {
			AddContractPaymentWindow addContractPaymentWindow = new AddContractPaymentWindow(context, paymentView);
			addContractPaymentWindow.initNewEvent(null);
			addContractPaymentWindow.setContract(null);
			addContractPaymentWindow.setWidth("1350px");
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSpacing(true);
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 选项
		CssLayout menuBar = buildMenuBar();
		mainLayout.addComponent(menuBar);

		// 表格
		String tableCode = "";
		if (paymentRequest.getPaymentRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET)
			tableCode = "7a05171e-8970-11e7-8868-005056be5fdf";
		else if (paymentRequest.getPaymentRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT)
			tableCode = "7d8650ac-8970-11e7-8868-005056be5fdf";
		table = buildPagedFilterTable(tableCode);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);

		mainLayout.addComponent(buildActionLayout());
	}

	// 可过滤表格
	@SuppressWarnings("unchecked")
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode);
		table.setSizeFull();
		table.setFilterBarVisible(true);

		// 双击事件
		table.addItemClickListener(new ItemClickListener() {
			@Override
			public void itemClick(ItemClickEvent event) {
				if (event.isDoubleClick()) {
					PaymentResponse paymentResponse = (PaymentResponse) event.getItemId();
					ContractPayment contractPayment = contractPaymentService.findById(paymentResponse.getPaymentId());
					BrowsePaymentWindow browsePaymentWindow = context.getBean(BrowsePaymentWindow.class);
					browsePaymentWindow.initData(contractPayment);
					browsePaymentWindow.setWidth("1500");
					UI.getCurrent().addWindow(browsePaymentWindow);
				}
			}
		});

		table.setFilterDecorator(new PaymentDecorator());

		table.addGeneratedColumn("MT", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PaymentResponse paymentResponse = (PaymentResponse) itemId;
				return new Label(paymentResponse.getMT());
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PaymentResponse paymentResponse = (PaymentResponse) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				ContractPayment contractPayment = contractPaymentService.findById(paymentResponse.getPaymentId());
				Button browseButton = new Button(StringConstants.Browse);
				browseButton.addStyleName("link erp-txt-blue");
				operationLayout.addComponents(browseButton);
				browseButton.addClickListener(e -> {

					BrowsePaymentWindow browsePaymentWindow = context.getBean(BrowsePaymentWindow.class);
					browsePaymentWindow.initData(contractPayment);
					browsePaymentWindow.setWidth("100%");
					UI.getCurrent().addWindow(browsePaymentWindow);
				});
				Button uploadBtn = new Button("Upload");
				uploadBtn.addStyleName("link erp-txt-blue");
				uploadBtn.setIcon(FontAwesome.UPLOAD);
				uploadBtn.addClickListener((e) -> {
					UploadAttachmentWindow window = context.getBean(UploadAttachmentWindow.class);
					window.initData(contractPayment);
					window.setWidth("1200px");
					UI.getCurrent().addWindow(window);
				});

				operationLayout.addComponent(uploadBtn);
				if (paymentResponse.getStatusId() != null
						&& (paymentResponse.getStatusId() == ItemConstants.ITEM_PAYMENT_DRAFT
								|| paymentResponse.getStatusId() == ItemConstants.ITEM_PAYMENT_REJECT)) {
					Button editButton = new Button(StringConstants.EDIT);
					editButton.addClickListener(e -> {

						AddContractPaymentWindow addContractPaymentWindow = new AddContractPaymentWindow(context,
								paymentView);
						addContractPaymentWindow.initEditData(contractPayment);
						addContractPaymentWindow.setContract(null);
						addContractPaymentWindow.setWidth("1350px");
						UI.getCurrent().addWindow(addContractPaymentWindow);
					});
					editButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(editButton);
				}

				if (paymentResponse.getStatusId() != ItemConstants.ITEM_PAYMENT_DRAFT && paymentRequest.getPaymentRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
					Button queryBtn = new Button("Query");
					operationLayout.addComponent(queryBtn);
					queryBtn.addStyleName("link erp-txt-blue");
					queryBtn.addClickListener((e) -> {
						List<HistoricProcessInstance> paymentHistoricProcessInstances = historyService
								.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("PaymentConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Payment")
								// 数据主键
								.variableValueEquals("eventId", paymentResponse.getPaymentId().toString()).list();

						paymentHistoricProcessInstances.addAll(historyService.createHistoricProcessInstanceQuery()
								// 流程定义名称
								.processDefinitionKey("TTPaymentConfirm")
								// 数据类型
								.variableValueEquals("eventType", "Payment")
								// 数据主键
								.variableValueEquals("eventId", paymentResponse.getPaymentId().toString()).list());

						for (HistoricProcessInstance historicProcessInstance : paymentHistoricProcessInstances) {
							Window window = context.getBean(LogWindow.class, historicProcessInstance.getId());
							UI.getCurrent().addWindow(window);
						}

					});

				}
				
				if (paymentRequest.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET
						&& paymentResponse.getStatusId() == ItemConstants.ITEM_PAYMENT_COMPLETED) {
					ConfirmButton revokeButton = new ConfirmButton(StringConstants.REVOKE,
							StringConstants.CONFIRM_REVOKE);

					revokeButton.addClickListener(e -> {
						if (paymentResponse.getPaymentId() == null) {
							NotificationUtil.error("PaymentId is null.");

							return;
						}
						ContractPayment payment = contractPaymentService.findById(paymentResponse.getPaymentId());
						if (payment == null) {
							NotificationUtil.error("The Payment is null or not find.");
							return;
						} else {
							Item item = itemService.findById(ItemConstants.ITEM_PAYMENT_RECEIEVED);
							ContractPayment p = contractPaymentService.findById(paymentResponse.getPaymentId());
							p.setPaymentStatus(item);
							contractPaymentService.save(p);

							refresh(item);
						}
					});
					
					revokeButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(revokeButton);
				}

				if (paymentResponse.getStatusId() != null
						&& paymentResponse.getStatusId() != ItemConstants.ITEM_PAYMENT_COMPLETED
						&& paymentResponse.getStatusId() != ItemConstants.ITEM_PAYMENT_CANCEL
						&& paymentResponse.getStatusId() != ItemConstants.ITEM_PAYMENT_REQUEST
						&& paymentResponse.getStatusId() != ItemConstants.ITEM_PAYMENT_RECEIEVED) {
					ConfirmButton cancelButton = new ConfirmButton(StringConstants.Cancel,
							StringConstants.CONFIRM_CANCEL);

					cancelButton.addClickListener(e -> {
						if (paymentResponse.getPaymentId() == null) {
							NotificationUtil.error("PaymentId is null.");

							return;
						}
						ContractPayment payment = contractPaymentService.findById(paymentResponse.getPaymentId());
						if (payment == null) {
							NotificationUtil.error("The Payment is null or not find.");
							return;
						} else {
							Item item = itemService.findById(ItemConstants.ITEM_PAYMENT_CANCEL);
							ContractPayment p = contractPaymentService.findById(paymentResponse.getPaymentId());
							p.setPaymentStatus(item);
							contractPaymentService.save(p);

							refresh(item);
						}
					});
					cancelButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(cancelButton);
				}

				// 目前只针对付款
				if (contractPayment.getPayRole().equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())
						&& (contractPayment.getPaymentStatus()
								.equals(ItemEnum.getInstance().PAYMENT_STATUS_APPROVED.getItem())
								|| contractPayment.getPaymentStatus()
										.equals(ItemEnum.getInstance().PAYMENT_STATUS_COMPLETED.getItem()))) {
					ConfirmButton pendingCancelButton = new ConfirmButton(StringConstants.PENDING_Cancel);
					pendingCancelButton.setInfo("Do you want to pending cancel this payment?");
					pendingCancelButton.setStyleName("link erp-txt-blue");
					operationLayout.addComponents(pendingCancelButton);
					pendingCancelButton.addClickListener(e -> {
						// 开启审批流程
						contractPaymentService.pendingCancelPayment(contractPayment);
						// 刷新数据
						updateData();
					});
					
				}
				return operationLayout;
			}
		});

		PaymentFilterGenerator paymentFilterGenerator = new PaymentFilterGenerator();
		paymentFilterGenerator.setSelectFilterColumns("paymentRef", "resourceRef");
		table.setFilterGenerator(paymentFilterGenerator);

		container = new BeanItemContainer<>(PaymentResponse.class);
		table.setContainerDataSource(container);

		// 控制标题

		table.setColumnHeader("dnRef", StringConstants.DN_No);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		table.setColumnHeader("roleName", StringConstants.USER_ROLE);
		table.setColumnHeader("counterCompanyCode", StringConstants.PAYMENTCOUNTERPARTY);
		table.setColumnHeader("settlementCompanyCode", StringConstants.CONTRACT_SETTLEMENT_COUNTERPARTY);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("bankCharge", StringConstants.BANK_CHARGE);
		
		table.setColumnHeader("operationUserName", StringConstants.OPERATION_USER);
		table.setColumnHeader("paymentTermsName", StringConstants.Payment_Terms);
		table.setColumnHeader("MT", "MT");
		table.setColumnHeader("inputDate", StringConstants.Keyin_Date);
		table.setColumnHeader("updateTime", StringConstants.UPDATE_TIME);
		table.setColumnHeader("inputUserName", StringConstants.INPUT_USER);
		table.setColumnHeader("action", StringConstants.ACTION);

		// 控制排序，与字段

		pageSort();

		return table;
	}

	private CssLayout buildMenuBar() {
		// 工具条布局
		CssLayout mainLayout = new CssLayout();
		mainLayout.setWidth("100%");

		statusMenuBar = new MenuBar();
		statusMenuBar.addStyleName("erp-menubar");
		mainLayout.addComponent(statusMenuBar);
		List<Item> paymentStatusList = itemService.findByGroup(ItemConstants.GROUP_PAYMENT_STATUS);
		for (Item item : paymentStatusList) {
			statusMenuBar.addItem(item.getName(), new SearchCommand(item)).setCheckable(true);
		}

		// 按钮
		addPayment = new Button(StringConstants.New_Payment);
		addPayment.setIcon(FontAwesome.PLUS);
		addPayment.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(addPayment);

		setPaymentRequest = new Button(StringConstants.Set_Condition);
		setPaymentRequest.setIcon(FontAwesome.SEARCH);
		setPaymentRequest.addStyleName("erp-btn erp-primary erp-pull-right");
		mainLayout.addComponent(setPaymentRequest);

		return mainLayout;
	}

	/**
	 * 修改状态后
	 * 
	 * @param status
	 */
	private void refresh(Item status) {
		for (MenuItem it : statusMenuBar.getItems()) {
			it.setChecked(false);
			if (status.getName().equals(it.getText())) {
				it.setChecked(true);
				paymentRequest.setStatus(status);
			}
		}
		updateData();
	}

	// 根据状态搜索payment列表
	class SearchCommand implements Command {
		private Item status;

		public SearchCommand(Item status) {
			this.status = status;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {
			for (MenuItem it : statusMenuBar.getItems()) {
				it.setChecked(false);
			}
			if (status == paymentRequest.getStatus()) {
				selectedItem.setChecked(false);
				paymentRequest.setStatus(null);
			} else {
				selectedItem.setChecked(true);
				paymentRequest.setStatus(status);
			}

			updateData();
		}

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
		tableExport.initData("Payment Report", table);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Payment_Report.xlsx"));
		xlsxDownloader.extend(export);

		table.addValueChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Payment Report", table);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Payment_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}

}
