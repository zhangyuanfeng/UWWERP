package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationResourceRefNotDefinedException extends FinIntegrationException {

	public FinIntegrationResourceRefNotDefinedException() {
		super(PostFlagConst.Missing_Resource_Ref);
	}

}
