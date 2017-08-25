package com.bpt.ui.view.finance.tr.search;

import java.math.BigDecimal;
import java.text.DateFormat;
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
import org.tepi.filtertable.paged.PagedFilterTable;

import com.bpt.entity.Item;
import com.bpt.entity.TrustReceipt;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptSearchService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.ErpPagedFilterTable;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.finance.tr.TRDecorator;
import com.bpt.ui.view.finance.tr.TrustReceiptView;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.util.IndexedContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.CustomTable;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.CustomTable.ColumnGenerator;
import com.vaadin.ui.CustomTable.RowHeaderMode;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.TextField;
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

	private TrustReceiptView trustReceiptView;

	private TrustReceiptRequest trustReceiptRequest = new TrustReceiptRequest();

	private ErpPagedFilterTable<IndexedContainer> table;

	private DateField expireDateField;

	public TrustReceiptSearch(Item trStatus, TrustReceiptView trView) {
		trustReceiptRequest.setStatus(trStatus);
		this.trustReceiptView = trView;
	}

	public TrustReceiptRequest geTrustReceiptRequest() {
		return trustReceiptRequest;
	}

	public void updateData() {
		List<TrustReceiptResponse> trustReceiptResponses = trustReceiptSearchService.findTRBySql(trustReceiptRequest);

		container.removeAllItems();
		container.addAll(trustReceiptResponses);
		table.setPageLength(container.size());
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
		mainLayout.setExpandRatio(table, 1.0f);

	}

	// 可过滤表格
	private ErpPagedFilterTable<IndexedContainer> buildPagedFilterTable(String tableCode) {
		table = context.getBean(ErpPagedFilterTable.class, tableCode);
		table.setSizeFull();
		table.setFilterBarVisible(true);
		

		table.setFilterDecorator(new TRDecorator());

		container = new BeanItemContainer<>(TrustReceiptResponse.class);
		table.setContainerDataSource(container);

		// 控制标题
		table.setColumnHeader("jobNo", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("statusName", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setColumnHeader("jobNo", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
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
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("settledAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				return trustReceipt.getSettledAmt() == null ? 0D : trustReceipt.getSettledAmt();

			}
		});

		table.addGeneratedColumn("remainingAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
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
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;
				DateField expireDateField = new DateField();
				expireDateField.setDateFormat("yyyy-MM-dd");
				expireDateField.setValue(trustReceipt.getExpireDate());

				expireDateField.addBlurListener((e) -> {
					if (e.getSource() != null) {
						String ep = e.getSource().toString();
						SimpleDateFormat df = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.UK);
						try {
							Date date = df.parse(ep);
							trustReceipt.setExpireDate(date);
						} catch (Exception e1) {
							e1.printStackTrace();
						}
					}

				});

				return expireDateField;
			}

		});

		table.addGeneratedColumn("settlingAmt", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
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

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(CustomTable source, Object itemId, Object columnId) {
				TrustReceiptResponse trustReceipt = (TrustReceiptResponse) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();

				Button saveDateBtn = new Button("Save Date");
				horLayout.addComponent(saveDateBtn);
				saveDateBtn.addStyleName("link");
				saveDateBtn.addClickListener((e) -> {
					TrustReceipt tr = trustReceiptService.findById(trustReceipt.getJobNo());
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
					String expireDate = sdf
							.format(table.getItem(trustReceipt).getItemProperty("expireDate").getValue());

					try {
						Date da = sdf.parse(expireDate);
						tr.setExpireDate(da);
					} catch (Exception e1) {
						e1.printStackTrace();
					}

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

				Button editBtn = new Button("settle");
				horLayout.addComponent(editBtn);
				editBtn.addStyleName("link");
				if (trustReceipt.getStatusName().equals(StringConstants.Active)) {
					editBtn.setVisible(true);
				} else {
					editBtn.setVisible(false);
				}
				editBtn.addClickListener(e -> {

					DecimalFormat decimalFormat = new DecimalFormat("###,###,##0.###");
					String input = decimalFormat
							.format(table.getItem(trustReceipt).getItemProperty("settlingAmt").getValue());
					try {

						UI.getCurrent().addWindow(buildCommitMessageBox(trustReceipt, input));

					} catch (NumberFormatException nfe) {
						NotificationUtil.errorRedCenter("Format Error : " + input);
					}
				});

				return horLayout;
			}

		});

		if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_SETTLED) == 0) {
			table.setVisibleColumns("jobNo", "lcRef", "resourceRef", "statusName", "account", "bankName", "amount",
					"currency", "usageDate", "expireDate");
		} else if (trustReceiptRequest.getStatus().getId().compareTo(ItemConstants.ITEM_TR_STATUS_ACTIVE) == 0) {
			table.setVisibleColumns("jobNo", "lcRef", "resourceRef", "statusName", "account", "bankName", "amount",
					"settledAmt", "remainingAmt", "currency", "usageDate", "expireDate", "settlingAmt", "action");
		}

		return table;
	}

	public MessageBox buildCommitMessageBox(TrustReceiptResponse trustReceipt, String d) {

		// 消息提示框
		MessageBox box = new MessageBox();
		box.setBtnConfirmIcon();
		box.setInfo("Are you settling : " + d + " ?");
		box.setYesBtnEvent(e -> {
			box.close();
			updateStatus(trustReceipt);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	// 更新状态
	private void updateStatus(TrustReceiptResponse trustReceipt) {

		// settled, partial settled
		if (trustReceipt.getStatusName().equals(StringConstants.Active)) {
			trustReceipt.setSettledAmt(trustReceipt.getSettledAmt().add(trustReceipt.getSettlingAmt()));

			if (validate(trustReceipt)) {

				if (trustReceipt.getAmount().equals(trustReceipt.getSettledAmt())) {
					trustReceipt.setStatusName(StringConstants.Settled);
				}
				TrustReceipt tr = trustReceiptService.findById(trustReceipt.getJobNo());
				tr.setSettledAmt(trustReceipt.getSettledAmt());
				tr.setStatus(itemService.findByItemName(trustReceipt.getStatusName(),
						ItemConstants.GROUP_TRUST_RECEIPT_STATUS));
				trustReceiptService.save(tr);
			} else {
				NotificationUtil.errorRedCenter("Settling Amount More Than Remaining Amount");
			}
			updateTable();
		}

	}

	private boolean validate(TrustReceiptResponse tr) {
		boolean valid = false;

		// settled cannot be greater that amount
		if (tr.getSettledAmt().compareTo(tr.getAmount()) <= 0) {
			valid = true;
		}

		return valid;
	}

	// 刷新Table
	private void updateTable() {
		Item status = itemService.findById(ItemConstants.ITEM_TR_STATUS_ACTIVE);
		container.removeAllItems();
		trustReceiptRequest.setStatus(status);
		container.addAll(trustReceiptSearchService.findTRBySql(trustReceiptRequest));

	}

}
