package com.bpt.ui.view.finance.tr;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;
import com.bpt.entity.User;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.bpt.util.EnumUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.constant.TRStatus;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.FieldEvents.TextChangeEvent;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.MenuBar;
import com.vaadin.ui.MenuBar.Command;
import com.vaadin.ui.MenuBar.MenuItem;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = TrustReceiptView.TRUST_RECEIPT_VIEW)
public class TrustReceiptView extends CustomComponent implements BaseView {
	public final static String TRUST_RECEIPT_VIEW = "trustReceiptView";
	private MenuBar statusBar;
	@Autowired
	private ItemService itemService;
	@Autowired
	private TrustReceiptService trustReceiptService;
	private BeanItemContainer<TrustReceipt> container;
	private Table table;
	@Autowired
	private EnumUtil eu;

	@Override
	public void enter(ViewChangeEvent event) {
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	// 初始化数据
	private void initData() {
		// 默认查询出激活状态下的记录
		Item status = itemService.findById(ItemConstants.ITEM_TR_STATUS_ACTIVE);
		container.removeAllItems();
		container.addAll(trustReceiptService.findByStatus(status));

		List<MenuItem> menuItems = statusBar.getItems();
		for (MenuItem menuItem : menuItems) {
			if (menuItem.getText().equals(status.getName()))
				menuItem.setChecked(true);
		}

	}

	private void initUI() {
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
		MenuBar menuBar = buildMenuBar();
		barlayout.addComponent(menuBar);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);

		setSizeFull();
		setCompositionRoot(mainLayout);
	}

	private Table buildTable() {
		container = new BeanItemContainer<TrustReceipt>(TrustReceipt.class);

		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setContainerDataSource(container);
		table.setSelectable(true);

		table.setColumnHeader("id", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("createUser", StringConstants.Create_User);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("updateUser", StringConstants.Update_User);
		table.setColumnHeader("updateDate", StringConstants.UPDATE_DATE);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setColumnHeader("id", StringConstants.Job_No);
		table.setColumnHeader("lcRef", StringConstants.LC_Reference);
		table.setColumnHeader("status", StringConstants.STATUS);
		table.setColumnHeader("account", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("bankName", StringConstants.Bank_Name);
		table.setColumnHeader("amt", StringConstants.AMOUNT);
		table.setColumnHeader("remainingAmt", StringConstants.Remaining_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("usageDate", StringConstants.Usage_Date);
		table.setColumnHeader("expireDate", StringConstants.Expire_Date);
		table.setColumnHeader("createUser", StringConstants.Create_User);
		table.setColumnHeader("createDate", StringConstants.Creat_Date);
		table.setColumnHeader("updateUser", StringConstants.Update_User);
		table.setColumnHeader("updateDate", StringConstants.UPDATE_DATE);
		table.setColumnHeader("settlingAmt", StringConstants.Settling_Amt);
		table.setColumnHeader("action", StringConstants.ACTION);

		// Job No
		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getId() != null) {
					return new Label(trustReceipt.getId().toString());
				}
				return null;
			}
		});

		// 信用证编号
		table.addGeneratedColumn("lcRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Letterofcredit lc = trustReceipt.getLetterOfCredit();
				if (lc != null) {
					if (lc.getLcReference() != null) {
						return new Label(lc.getLcReference());
					}
				}
				return null;
			}
		});
		table.addGeneratedColumn("amt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
				return df.format(new BigDecimal(trustReceipt.getAmount()));
			}
		});
		table.addGeneratedColumn("remainingAmt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
				Double settled = trustReceipt.getSettledAmt();
				Double settling = trustReceipt.getSettlingAmt();
				Double total = trustReceipt.getAmount();
				Double remainAmt = total - settled - settling;
				String rmAmt = df.format(new BigDecimal(remainAmt));
				return rmAmt;
			}
		});

		// 状态
		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getStatus() != null)
					return new Label(trustReceipt.getStatus().getName());
				return null;
			}
		});
		// 帐号
		table.addGeneratedColumn("account", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getBankAccount() != null)
					return new Label(trustReceipt.getBankAccount().getAccountNo().toString());
				return null;
			}
		});
		// 银行code
		table.addGeneratedColumn("bankName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt != null) {
					BankAccount bankAccount = trustReceipt.getBankAccount();
					if (bankAccount != null && bankAccount.getCompany() != null) {
						Company cp = bankAccount.getCompany();
						if (cp != null && cp.getCompanyCode() != null)
							return new Label(cp.getCompanyCode());
					}
				}
				return null;
			}
		});
		// 银行code
		table.addGeneratedColumn("bankName", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt != null) {
					BankAccount bankAccount = trustReceipt.getBankAccount();
					if (bankAccount != null && bankAccount.getCompany() != null) {
						Company cp = bankAccount.getCompany();
						if (cp != null && cp.getCompanyCode() != null)
							return new Label(cp.getCompanyCode());
					}
				}
				return null;
			}
		});

		// 币种
		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getCurrency() != null)
					return new Label(trustReceipt.getCurrency().getName());
				return null;
			}
		});
		table.addGeneratedColumn("usageDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getUsageDate() != null)
					return new Label(trustReceipt.getUsageDate().toString());
				return null;
			}
		});
		table.addGeneratedColumn("expireDate", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				if (trustReceipt.getExpireDate() != null)
					return new Label(trustReceipt.getExpireDate().toString());
				return null;
			}
		});
		// 创建者
		table.addGeneratedColumn("createUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				User user = trustReceipt.getCreateUser();
				if (user != null)
					return new Label(user.getFirstname() + user.getFirstname());
				return null;
			}
		});

		// 更新者
		table.addGeneratedColumn("updateUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				User user = trustReceipt.getUpdateUser();
				if (user != null)
					return new Label(user.getFirstname() + user.getFirstname());
				return null;
			}
		});

		
		table.addGeneratedColumn("settlingAmt", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Double initAmt = trustReceipt.getSettlingAmt();
				String SettlingAmt = new BigDecimal(initAmt).toPlainString();
				TextField textField = new TextField();
				textField.setValue(SettlingAmt);
				textField.addTextChangeListener((e) -> {

					trustReceipt.setSettlingAmt(Double.parseDouble(e.getText()));
					source.refreshRowCache();
				});
				return textField;
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				TrustReceipt trustReceipt = (TrustReceipt) itemId;
				Button editBtn = new Button("settle");
				editBtn.addStyleName("link");
				if (trustReceipt.getStatus().getId() == ItemConstants.ITEM_TR_STATUS_ACTIVE) {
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

				return editBtn;
			}
		});
		
		table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "remainingAmt", "currency",
				"usageDate", "expireDate", "settlingAmt", "action");
		table.setEditable(true);

		return table;
	}

	public MessageBox buildCommitMessageBox(TrustReceipt trustReceipt, String d) {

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
	private void updateStatus(TrustReceipt trustReceipt) {

		// settled, partial settled
		if (trustReceipt.getStatus().getId() == ItemConstants.ITEM_TR_STATUS_ACTIVE) {
			trustReceipt.setSettledAmt(trustReceipt.getSettledAmt() + trustReceipt.getSettlingAmt());

			if (validate(trustReceipt)) {

				if (trustReceipt.getAmount().equals(trustReceipt.getSettledAmt())) {
					trustReceipt.getStatus().setId(eu.getId(TRStatus.settled));
				}

				trustReceiptService.save(trustReceipt);
			} else {
				NotificationUtil.errorRedCenter("Settling Amount More Than Remaining Amount");
			}
			updateTable();
		}

	}

	private boolean validate(TrustReceipt tr) {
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
		container.addAll(trustReceiptService.findByStatus(status));

	}

	// 创建状态条
	private MenuBar buildMenuBar() {
		statusBar = new MenuBar();
		statusBar.addStyleName("erp-menubar");
		List<Item> statuses = itemService.findByGroup(ItemConstants.GROUP_TRUST_RECEIPT_STATUS);
		for (Item status : statuses) {
			statusBar.addItem(status.getName(), new SearchCommand(status)).setCheckable(true);
		}
		return statusBar;
	}

	class SearchCommand implements Command {

		private Item status;

		public SearchCommand(Item status) {
			this.status = status;
		}

		@Override
		public void menuSelected(MenuItem selectedItem) {

			for (MenuItem item : statusBar.getItems()) {
				item.setChecked(false);
			}

			selectedItem.setChecked(true);
			if (status.getName().equals(TRStatus.settled.getName())) {
				table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "currency", "usageDate",
						"expireDate");
			} else if (status.getName().equals(TRStatus.active.getName())) {
				table.setVisibleColumns("id", "lcRef", "status", "account", "bankName", "amt", "remainingAmt",
						"currency", "usageDate", "expireDate", "settlingAmt", "action");
			}

			container.removeAllItems();
			container.addAll(trustReceiptService.findByStatus(status));
		}

	}

	@Override
	public String getPathName() {
		return "Trust Receipt";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return TRUST_RECEIPT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
}
