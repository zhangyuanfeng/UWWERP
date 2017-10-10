package com.bpt.ui.view.manage.credit;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankCreditLimit;
import com.bpt.service.BankCreditLimitService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ManageView;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;

@SuppressWarnings("serial")
@SpringView(name = CreditManageView.CREDIT_MANAGE_VIEW)
public class CreditManageView extends CustomComponent implements BaseView {

	public final static String CREDIT_MANAGE_VIEW = "creditManageView";

	private BeanItemContainer<BankCreditLimit> container;

	@Autowired
	private ApplicationContext context;

	@Autowired
	private BankCreditLimitService bankCreditLimitService;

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
		Button addBCL = new Button(StringConstants.New_Bank_Credit_Limit);
		addBCL.setIcon(FontAwesome.PLUS);
		addBCL.addStyleName("erp-btn erp-primary erp-pull-right");
		addBCL.addClickListener(e -> {
			AddCreditWindow window = context.getBean(AddCreditWindow.class);
			window.setWidth("800");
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

	private Table buildTable() {
		Table table = new Table();

		container = new BeanItemContainer<BankCreditLimit>(BankCreditLimit.class);
		table.setContainerDataSource(container);
		table.setStyleName("erp-table erp-table-striped");
		table.setSelectable(true);

		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("account_no", StringConstants.Account_No);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("bank_credit_type", StringConstants.Bank_Credit_Type);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("id", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getId() != null) {
					return new Label(elementData.getId().toString());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("account_no", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getBankaccount() != null) {
					return new Label(elementData.getBankaccount().getAccountNo());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("bank", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getBankaccount() == null)
					return null;
				return new Label(elementData.getBankaccount().getBank().getCompanyCode());
			}
		});

		table.addGeneratedColumn("bank_credit_type", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getBankCreditType() != null) {
					return new Label(elementData.getBankCreditType().getName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("amount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getAmount() != null) {
					return new Label(FormatUtil.formatBigDecimal(elementData.getAmount()));
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;
				if (elementData.getCurrencyId() != null) {
					return new Label(elementData.getCurrencyId().getName());
				} else
					return new Label();
			}
		});

		table.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankCreditLimit elementData = (BankCreditLimit) itemId;

				HorizontalLayout horLayout = new HorizontalLayout();

				Button BrowseBtn = new Button(StringConstants.Browse);
				horLayout.addComponent(BrowseBtn);
				BrowseBtn.addStyleName("link erp-txt-blue");
				BrowseBtn.addClickListener(e -> {
					BrownCreditDetailWindow window = context.getBean(BrownCreditDetailWindow.class);
					window.initBrowseData(elementData);
					UI.getCurrent().addWindow(window);
				});

				Button EditBtn = new Button(StringConstants.EDIT);
				horLayout.addComponents(EditBtn);
				EditBtn.addStyleName("link erp-txt-blue");
				EditBtn.addClickListener(e -> {
					AddCreditWindow window = context.getBean(AddCreditWindow.class);
					window.initEditCreditData(elementData);
					UI.getCurrent().addWindow(window);
				});

				return horLayout;
			}
		});

		table.setVisibleColumns("id", "account_no", "bank", "bank_credit_type", "amount", "currency", "action");
		container.addAll(bankCreditLimitService.findAll());
		return table;
	}

	@Override
	public void enter(ViewChangeEvent event) {
		init();
	}

	@Override
	public String getPathName() {
		return StringConstants.Bank_Credit_Limit;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.TRAIN;
	}

	@Override
	public String getViewName() {
		return CREDIT_MANAGE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ManageView.MANAGE_VIEW;
	}

	public void updateData() {
		container.removeAllItems();
		container.addAll(bankCreditLimitService.findAll());
	}

}
