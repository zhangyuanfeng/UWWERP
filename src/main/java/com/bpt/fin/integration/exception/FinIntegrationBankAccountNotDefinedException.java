package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationBankAccountNotDefinedException extends FinIntegrationException {

	public FinIntegrationBankAccountNotDefinedException() {
		super(PostFlagConst.TR_BANKACCOUNT_Not_Defined);
	}
}
