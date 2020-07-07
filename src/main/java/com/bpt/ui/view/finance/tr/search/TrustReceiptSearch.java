package com.bpt.ui.view.finance.tr.search;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.tepi.filtertable.paged.PagedFilterControlConfig;

import com.bpt.entity.Item;
import com.bpt.entity.TrustReceipt;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptSearchService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.CustFileDownloader;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.view.finance.tr.TRDecorator;
import com.bpt.ui.view.finance.tr.TrustReceiptView;
import com.bpt.ui.view.physical.Contract.ContractFilterGenerator;
import com.bpt.ui.view.report.export.TableExport;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.util.IndexedContainer;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class TrustReceiptSearch extends CustomComponent {

	@Autowired
	private TrustReceiptSearchService trustReceiptSearchService;
	@Autowired
	private TrustReceiptService trustReceiptService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ApplicationContext context;

	private BeanItemContainer<TrustReceiptResponse> container;

	private TrustReceiptRequest trustReceiptRequest = new TrustReceiptRequest();

	private ErpPagedFilterTable<IndexedContainer> table;
	
	private TableExport tableExport;

	public TrustReceiptSearch(Item trStatus, TrustReceiptView trView) {
		trustReceiptRequest.setStatus(trStatus);
	}

	public TrustReceiptRequest geTrustReceiptRequest() {
		return trustReceiptRequest;
	}

	public void updateData() {
		List<TrustReceiptResponse> trustReceiptResponses = trustReceiptSearchService.findTRBySql(trustReceiptRequest);
		container.removeAllItems();
		container.addAll(trustReceiptResponses);
	}

	@PostConstruct
	private void init() {
		initUI();

	}

	private void initUI() {
		setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 表格
		String tableCode = "";
		if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_SETTLED) == 0) {
			tableCode = "fcc18aa9-896c-11e7-8868-005056be5fdf";
		} else if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_ACTIVE) == 0) {
			tableCode = "01469b05-896d-11e7-8868-005056be5fdf";
		}

		ErpPagedFilterTable<IndexedContainer> table = buildPagedFilterTable(tableCode);
		mainLayout.addComponent(table);
		mainLayout.addComponent(table.createControls(new PagedFilterControlConfig()));
		mainLayout.setExpandRatio(table, 1.0f);
		
		mainLayout.addComponent(buildActionLayout());

	}

	// 可过滤表格
	@SuppressWarnings({ "unchecked", "deprecation" })
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode);
		table.setSizeFull();
		
		ContractFilterGenerator contractFilterGenerator = new ContractFilterGenerator();
		contractFilterGenerator.setSelectFilterColumns("profitCenter");
		table.setFilterGenerator(contractFilterGenerator);
		
		container = new BeanItemContainer<>(TrustReceiptResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("jobNo", StringConstants.Job_No);
		table.setColumnHeader("profitCenter", StringConstants.ProfitCenter);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("settleDate", StringConstants.Settle_Date);
		table.setColumnHeader("activeAction", StringConstants.ACTION);

		table.setColumnHeader("jobNo", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("invRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("settledAmt", StringConstants.settled_Amt);
		table.setColumnHeader("remainingAmt", StringConstants.Remaining_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("settlingAmt", StringConstants.Settling_Amt);
		table.setColumnHeader("settledAction", StringConstants.ACTION);

		table.addGeneratedColumn("settledAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				return trustReceipt.getSettledAmt() == null ? 0D : trustReceipt.getSettledAmt();

			}
		});

		table.addGeneratedColumn("remainingAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				BigDecimal settled = new BigDecimal("0");
				if (trustReceipt.getSettledAmt() != null) {
					settled = trustReceipt.getSettledAmt();
				}
				BigDecimal settling = trustReceipt.getSettlingAmt() == null ? trustReceipt.getAmount().subtract(
						trustReceipt.getSettledAmt() == null ? new BigDecimal("0") : trustReceipt.getSettledAmt())
						: trustReceipt.getSettlingAmt();
				BigDecimal total = trustReceipt.getAmount();
				BigDecimal remainAmt = total.subtract(settled).subtract(settling);
				String rmAmt = FormatUtil.formatBigDecimal(remainAmt);

				return rmAmt;
			}
		});

		table.addGeneratedColumn("expireDate", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				DateField expireDateField = new DateField();
				expireDateField.setDateFormat("yyyy-MM-dd");
				expireDateField.setValue(trustReceipt.getExpireDate());

				expireDateField.addValueChangeListener(e->{
					trustReceipt.setExpireDate(expireDateField.getValue());
				});
				

				return expireDateField;
			}

		});

		table.addGeneratedColumn("settlingAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				DecimalFormat df = new DecimalFormat("#0.00");
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				BigDecimal initAmt = trustReceipt.getSettlingAmt();
				String SettlingAmt = df.format(initAmt);
				TextField textField = new TextField();
				textField.setValue(SettlingAmt);
				textField.addTextChangeListener((e) -> {
					if (!StringUtils.isEmpty(e.getText())) {
						trustReceipt.setSettlingAmt(new BigDecimal(e.getText()));
					} else {
						trustReceipt.setSettlingAmt(null);
					}
					source.refreshRowCache();
				});
				return textField;
			}
		});

		table.addGeneratedColumn("activeAction", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();

				Button saveDateBtn = new Button("Save Date");
				horLayout.addComponent(saveDateBtn);
				saveDateBtn.addStyleName("link");
				saveDateBtn.addClickListener((e) -> {
					TrustReceipt tr = trustReceiptService.findById(trustReceipt.getJobNo());
//					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//					String expireDate = sdf
//							.format(table.getItem(trustReceipt).getItemProperty("expireDate").getValue());
//
//					try {
//						Date da = sdf.parse(expireDate);
//						tr.setExpireDate(da);
//					} catch (Exception e1) {
//						e1.printStackTrace();
//					}
					tr.setExpireDate(trustReceipt.getExpireDate());

					trustReceiptService.save(tr);
					NotificationUtil.success("Save successfully!");

				});

				Button saveBankAccountBtn = new Button("Edit BankAcount");
				horLayout.addComponent(saveBankAccountBtn);
				saveBankAccountBtn.addStyleName("link");
				saveBankAccountBtn.addClickListener((e) -> {

					TrustReceipt tr = trustReceiptService.findById(trustReceipt.getJobNo());

					Window window = context.getBean(EditBandAccountWindow.class, tr);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							// 刷新数据
							trustReceipt.setBankName(tr.getBankAccount().getBank().getCompanyCode());
							trustReceipt.setAccount(tr.getBankAccount().getAccountNo());

							table.refreshRowCache();
						}
					});
					UI.getCurrent().addWindow(window);

				});

				Button editBtn = new Button("Settle");
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				if (trustReceipt.getStatusName().equals(StringConstants.Active)||trustReceipt.getStatusName().equals(ItemEnum.getInstance().TR_STATUS_PARTIAL_SETTLED.getItem().getName())) {
					editBtn.setVisible(true);
				} else {
					editBtn.setVisible(false);
				}
				editBtn.addClickListener(e -> {
					Window window = context.getBean(TrustReceiptSettleWindow.class, trustReceipt);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							updateData();
						}
					});
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}

		});

		table.addGeneratedColumn("settledAction", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceiptResponse = (TrustReceiptResponse) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();
				Button editBtn = new Button("Reverse");
				editBtn.addStyleName("link");
				horLayout.addComponent(editBtn);
				editBtn.addClickListener(e -> {
					Window window = context.getBean(ReverseWindow.class, trustReceiptResponse);
					window.addCloseListener(new CloseListener() {
						@Override
						public void windowClose(CloseEvent e) {
							updateData();
						}
					});
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}

		});

		if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_SETTLED) == 0) {
			table.setVisibleColumns("jobNo","profitCenter", "lcRef", "resourceRef", "invRef","statusName", "account", "bankName", "amount",
					"currency", "usageDate", "settleDate", "settledAction");
		} else if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_ACTIVE) == 0) {
			table.setVisibleColumns("jobNo","profitCenter", "lcRef", "resourceRef", "invRef","statusName", "account", "bankName", "amount",
					"settledAmt", "remainingAmt", "currency", "usageDate", "expireDate", "settlingAmt", "activeAction");
		}

		return table;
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
		tableExport.initData("Contract Report", table);

		CustFileDownloader xlsxDownloader = new CustFileDownloader(
				new StreamResource(tableExport, "Trust_Recpeipt_Report.xlsx"));
		xlsxDownloader.extend(export);

		container.addItemSetChangeListener(e -> {
			ActionLayout.removeAllComponents();

			Button exportBT = new Button(StringConstants.Export);
			ActionLayout.addComponent(exportBT);
			ActionLayout.setComponentAlignment(exportBT, Alignment.MIDDLE_RIGHT);
			exportBT.addStyleName("erp-btn erp-primary erp-mr-5");

			tableExport.clear();
			tableExport.initData("Trust Recpeipt Report", table);

			CustFileDownloader downloader = new CustFileDownloader(
					new StreamResource(tableExport, "Trust_Recpeipt_Report.xlsx"));
			downloader.extend(exportBT);
		});

		return ActionLayout;
	}
}
