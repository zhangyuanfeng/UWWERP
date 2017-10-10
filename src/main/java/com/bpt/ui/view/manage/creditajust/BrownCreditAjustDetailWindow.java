package com.bpt.ui.view.manage.creditajust;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankCreditLimitAjust;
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
public class BrownCreditAjustDetailWindow extends Window {
	private Label BankLabel;
	private Label BankAccountLabel;
	private Label BankCreditTypeLabel;
	private Label AmountLabel;
	private Label CurrencyLabel;
	private Label StartTimeLabel;
	private Label EndTimeLabel;

	public BrownCreditAjustDetailWindow() {
		super();
		center();
		initUI();

	}

	private void initUI() {
		setModal(true);
		setCaption(StringConstants.Bank_Credit_Limit_Ajust_Detail);
		setWidth("500");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 7);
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
		
		Label StartTime = new Label(StringConstants.Effective_Start_Time);
		gridLayout.addComponent(StartTime, 0, 5);
		StartTime.addStyleName("erp-control-label");
		StartTimeLabel = new Label();
		gridLayout.addComponent(StartTimeLabel, 1, 5);
		StartTimeLabel.addStyleName("erp-form-control");
		
		
		Label EndTime = new Label(StringConstants.Effective_End_Time);
		gridLayout.addComponent(EndTime, 0, 6);
		EndTime.addStyleName("erp-control-label");
		EndTimeLabel = new Label();
		gridLayout.addComponent(EndTimeLabel, 1, 6);
		EndTimeLabel.addStyleName("erp-form-control");
		

	}

	public void initBrowseData(BankCreditLimitAjust bankcreditlimitajust) {
		
		if (bankcreditlimitajust.getBankaccount() != null)
			BankLabel.setValue(bankcreditlimitajust.getBankaccount().getBank().getCompanyCode());
			BankAccountLabel.setValue(bankcreditlimitajust.getBankaccount().getAccountNo());
		if (bankcreditlimitajust.getBankCreditType() != null)
			BankCreditTypeLabel.setValue(bankcreditlimitajust.getBankCreditType().getName());
		if (bankcreditlimitajust.getAmount() != null)
			AmountLabel.setValue(FormatUtil.formatBigDecimal(bankcreditlimitajust.getAmount()));
		if (bankcreditlimitajust.getCurrencyId() != null)
			CurrencyLabel.setValue(bankcreditlimitajust.getCurrencyId().getName());
		if (bankcreditlimitajust.getEffectiveStartTime() !=null)
			StartTimeLabel.setValue(bankcreditlimitajust.getEffectiveStartTime().toString());
		if(bankcreditlimitajust.getEffectiveEndTime() !=null)
			EndTimeLabel.setValue(bankcreditlimitajust.getEffectiveEndTime().toString());
	}
}
