package com.bpt.ui.view.manage.bankaccount.create;

import com.bpt.entity.BankAccount;

public interface AddBankAccount {

	public default boolean isFromCompany() {
		return false;
	}

	public BankAccount getBankAccount();

	public void submit(BankAccount bankAccount);
}
