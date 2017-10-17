package com.bpt.ui.view.manage.credit;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankCreditLimit;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrownCreditDetailWindow extends Window {
	private Label BankLabel;
	private Label BankAccountLabel;
	private Label BankCreditTypeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;

	public BrownCreditDetailWindow() {
		super();
		center();
		initUI();

	}

	private void initUI() {
		setModal(true);
		setCaption(StringConstants.Bank_Credit_Limit_Detail);
		setWidth("500");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 6);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		gridLayout.setWidth("100%");

		Label Bank = new Label(StringConstants.Bank);
		gridLayout.addComponent(Bank, 0, 0);
		Bank.addStyleName("erp-control-label");
		BankLabel = new Label();
		gridLayout.addComponent(BankLabel, 1, 0);
		BankLabel.addStyleName("erp-form-control");

		Label BankAccount = new Label(StringConstants.Account_No);
		gridLayout.addComponent(BankAccount, 0, 1);
		BankAccount.addStyleName("erp-control-label");
		BankAccountLabel = new Label();
		gridLayout.addComponent(BankAccountLabel, 1, 1);
		BankAccountLabel.addStyleName("erp-form-control");

		Label BankCreditType = new Label(StringConstants.Bank_Credit_Type);
		gridLayout.addComponent(BankCreditType, 0, 2);
		BankCreditType.addStyleName("erp-control-label");
		BankCreditTypeLabel = new Label();
		gridLayout.addComponent(BankCreditTypeLabel, 1, 2);
		BankCreditTypeLabel.addStyleName("erp-form-control");

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 3);
		Amount.addStyleName("erp-control-label");
		AmountLabel = new Label();
		gridLayout.addComponent(AmountLabel, 1, 3);
		AmountLabel.addStyleName("erp-form-control");

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 0, 4);
		Currency.addStyleName("erp-control-label");
		CurrencyLabel = new Label();
		gridLayout.addComponent(CurrencyLabel, 1, 4);
		CurrencyLabel.addStyleName("erp-form-control");

	}

	public void initBrowseData(BankCreditLimit bankcreditlimit) {
		
		if (bankcreditlimit.getBankaccount() != null)
			BankLabel.setValue(bankcreditlimit.getBankaccount().getBank().getCompanyCode());
			BankAccountLabel.setValue(bankcreditlimit.getBankaccount().getAccountNo());
		if (bankcreditlimit.getBankCreditType() != null)
			BankCreditTypeLabel.setValue(bankcreditlimit.getBankCreditType().getName());
		if (bankcreditlimit.getAmount() != null)
			AmountLabel.setValue(FormatUtil.formatBigDecimal(bankcreditlimit.getAmount()));
		if (bankcreditlimit.getCurrencyId() != null)
			CurrencyLabel.setValue(bankcreditlimit.getCurrencyId().getName());

	}
}
