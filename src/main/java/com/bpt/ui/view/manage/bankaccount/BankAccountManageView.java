package com.bpt.ui.view.manage.bankaccount;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.BankAccount;
import com.bpt.service.BankAccountService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccount;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccountWindow;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = BankAccountManageView.BANK_ACCOUNT_MANAGE_VIEW)
public class BankAccountManageView extends CustomComponent implements BaseView {

	public final static String BANK_ACCOUNT_MANAGE_VIEW = "bankAccountManageView";

	private BeanItemContainer<BankAccount> container;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private BankAccountService bankAccountService;

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 工具条布局
		CssLayout barlayout = new CssLayout();
		barlayout.setWidth("100%");
		mainLayout.addComponent(barlayout);

		// 添加
		Button addBCL = new Button(StringConstants.New_Bank_Account);
		addBCL.setIcon(FontAwesome.PLUS);
		addBCL.addStyleName("erp-btn erp-primary erp-pull-right");
		addBCL.addClickListener(e -> {
			AddBankAccount addBankAccount = new AddBankAccount() {
				@Override
				public BankAccount getBankAccount() {
					return new BankAccount();
				}

				@Override
				public void submit(BankAccount bankAccount) {
					save(bankAccount);
				}
			};

			AddBankAccountWindow window = context.getBean(AddBankAccountWindow.class, addBankAccount);
			UI.getCurrent().addWindow(window);
		});
		barlayout.addComponent(addBCL);

		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1f);
	}

	// 保存并刷新
	private void save(BankAccount bankAccount) {
		bankAccountService.save(bankAccount);
		updateData();
	}

	private Table buildTable() {
		Table table = new Table();

		container = new BeanItemContainer<BankAccount>(BankAccount.class);
		table.setContainerDataSource(container);
		table.setStyleName("erp-table erp-table-striped");
		table.setSelectable(true);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("company", StringConstants.DEPARTMENT_COMPANY);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("accountNo", StringConstants.Account_No);
		table.setColumnHeader("swiftCode", StringConstants.SwiftCode);
		table.setColumnHeader("accountCcyType", StringConstants.Currency);
		table.setColumnHeader("accountType", StringConstants.Account_Type);
		table.setColumnHeader("ufidaAccountCode", StringConstants.Ufida_Account_Code);
		table.setColumnHeader("ufidaAccountName", StringConstants.Ufida_Account_Name);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getId() != null) {
					return new Label(bankAccount.getId().toString());
				} else
					return null;
			}
		});
		// 公司
		table.addGeneratedColumn("company", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getId() != null) {
					return new Label(bankAccount.getCompany().getCompanyName());
				} else
					return null;
			}
		});
		// 银行
		table.addGeneratedColumn("bank", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getId() != null) {
					return new Label(bankAccount.getBank().getCompanyName());
				} else
					return null;
			}
		});
		// 账户
		table.addGeneratedColumn("accountNo", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getId() != null) {
					return new Label(bankAccount.getAccountNo());
				} else
					return null;
			}
		});
		table.addGeneratedColumn("swiftCode", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getId() != null) {
					return new Label(bankAccount.getSwiftCode());
				} else
					return null;
			}
		});
		// 账户类型
		table.addGeneratedColumn("accountCcyType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getAccountCcyType() != null) {
					return new Label(bankAccount.getAccountCcyType().getName());
				} else
					return null;
			}
		});
		// 账户类型
		table.addGeneratedColumn("accountType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				if (bankAccount.getAccountType() != null) {
					return new Label(bankAccount.getAccountType().getName());
				} else
					return null;
			}
		});
		// 操作
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				HorizontalLayout horLayout = new HorizontalLayout();
				// 预览
				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrowseBankAccountDetailWindow window = context.getBean(BrowseBankAccountDetailWindow.class);
					window.initBrowseData(bankAccount);
					UI.getCurrent().addWindow(window);
				});
				// 编辑
				Button EditBtn = new Button(StringConstants.EDIT);
				horLayout.addComponents(EditBtn);
				EditBtn.addStyleName("link erp-txt-blue");
				EditBtn.addClickListener(e -> {
					AddBankAccount addBankAccount = new AddBankAccount() {
						@Override
						public BankAccount getBankAccount() {
							return bankAccount;
						}
						@Override
						public void submit(BankAccount bankAccount) {
							save(bankAccount);
						}

					};
					AddBankAccountWindow window = context.getBean(AddBankAccountWindow.class,addBankAccount);			
					window.setCaption(StringConstants.Edit_Bank_Account);
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});
		table.setVisibleColumns("id", "company", "bank", "accountNo", "swiftCode", "accountCcyType", "accountType",
				"ufidaAccountCode", "ufidaAccountName", "action");
		container.addAll(bankAccountService.findAll());
		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return StringConstants.Bank_Account;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.TRAIN;
	}

	@Override
	public String getViewName() {
		return BANK_ACCOUNT_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

	public void updateData() {
		container.removeAllItems();
		container.addAll(bankAccountService.findAll());
	}
}
