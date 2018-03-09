package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationTRNotDefinedException extends FinIntegrationException {

	public FinIntegrationTRNotDefinedException() {
		super(PostFlagConst.TR_Not_Defined);
	}
}
