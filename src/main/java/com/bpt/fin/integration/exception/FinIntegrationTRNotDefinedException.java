package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

public class FinIntegrationTRNotDefinedException extends FinIntegrationException {

	public FinIntegrationTRNotDefinedException() {
		super(PostFlagConst.TR_Not_Defined);
	}
}
