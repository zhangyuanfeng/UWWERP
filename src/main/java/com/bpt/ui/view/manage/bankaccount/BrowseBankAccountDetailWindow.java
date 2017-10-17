package com.bpt.ui.view.manage.bankaccount;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.BankAccount;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

/**
 * @author 周昌旭 BankAccount 的浏览界面
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseBankAccountDetailWindow extends Window {
	private Label CompanyLabel;
	private Label BankLabel;
	private Label AccountNoLabel;
	private Label SwiftCodeLabel;
	private Label AccountCcyTypeLabel;
	private Label AccountTypeLabel;

	public BrowseBankAccountDetailWindow() {
		super();
		center();
		initUI();

	}

	private void initUI() {
		setModal(true);
		setCaption(StringConstants.Bank_Account_Detail);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 6);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);

		Label Company = new Label(StringConstants.DEPARTMENT_COMPANY);
		gridLayout.addComponent(Company, 0, 0);
		Company.addStyleName("erp-control-label");
		CompanyLabel = new Label();
		gridLayout.addComponent(CompanyLabel, 1, 0);
		CompanyLabel.addStyleName("erp-form-control");

		Label Bank = new Label(StringConstants.Bank);
		gridLayout.addComponent(Bank, 0, 1);
		Bank.addStyleName("erp-control-label");
		BankLabel = new Label();
		gridLayout.addComponent(BankLabel, 1, 1);
		BankLabel.addStyleName("erp-form-control");

		Label Account = new Label(StringConstants.Account_No);
		gridLayout.addComponent(Account, 0, 2);
		Account.addStyleName("erp-control-label");
		AccountNoLabel = new Label();
		gridLayout.addComponent(AccountNoLabel, 1, 2);
		AccountNoLabel.addStyleName("erp-form-control");

		Label SwiftCode = new Label(StringConstants.SwiftCode);
		gridLayout.addComponent(SwiftCode, 0, 3);
		SwiftCode.addStyleName("erp-control-label");
		SwiftCodeLabel = new Label();
		gridLayout.addComponent(SwiftCodeLabel, 1, 3);
		SwiftCodeLabel.addStyleName("erp-form-control");

		Label AccountCcyType = new Label(StringConstants.Currency);
		gridLayout.addComponent(AccountCcyType, 0, 4);
		AccountCcyType.addStyleName("erp-control-label");
		AccountCcyTypeLabel = new Label();
		gridLayout.addComponent(AccountCcyTypeLabel, 1, 4);
		AccountCcyTypeLabel.addStyleName("erp-form-control");

		Label AccountType = new Label(StringConstants.Account_Type);
		gridLayout.addComponent(AccountType, 0, 5);
		AccountType.addStyleName("erp-control-label");
		AccountTypeLabel = new Label();
		gridLayout.addComponent(AccountTypeLabel, 1, 5);
		AccountTypeLabel.addStyleName("erp-form-control");

	}

	public void initBrowseData(BankAccount bankAccount) {

		if (bankAccount.getCompany() != null)
			CompanyLabel.setValue(bankAccount.getCompany().getCompanyName());
		if (bankAccount.getBank() != null)
			BankLabel.setValue(bankAccount.getBank().getCompanyName());
		if (bankAccount.getAccountNo() != null)
			AccountNoLabel.setValue(bankAccount.getAccountNo());
		if (bankAccount.getSwiftCode() != null)
			SwiftCodeLabel.setValue(bankAccount.getSwiftCode());
		if (bankAccount.getAccountCcyType() != null)
			AccountCcyTypeLabel.setValue(bankAccount.getAccountCcyType().getName());
		if (bankAccount.getAccountType() != null)
			AccountTypeLabel.setValue(bankAccount.getAccountType().getName());

	}
}
