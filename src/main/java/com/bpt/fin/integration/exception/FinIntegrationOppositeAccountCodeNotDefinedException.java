package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationOppositeAccountCodeNotDefinedException extends FinIntegrationException {

	public FinIntegrationOppositeAccountCodeNotDefinedException() {
		super(PostFlagConst.OPPOSITE_ACCOUNT_CODE_Not_Defined);
	}
}
