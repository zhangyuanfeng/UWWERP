package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationReveralInvNotPostedBeforeException extends FinIntegrationException {

	public FinIntegrationReveralInvNotPostedBeforeException() {
		super(PostFlagConst.Reversal_Inv_Not_Posted_Before);
	}
}
