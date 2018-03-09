package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationExceptionNoPaymentTerm extends FinIntegrationException {

	public FinIntegrationExceptionNoPaymentTerm() {
		super(PostFlagConst.Payment_Term_Not_Defined);
	}
}
