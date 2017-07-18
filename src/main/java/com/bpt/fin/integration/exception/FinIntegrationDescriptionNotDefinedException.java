package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

public class FinIntegrationDescriptionNotDefinedException extends FinIntegrationException {

	public FinIntegrationDescriptionNotDefinedException() {
		super(PostFlagConst.Description_Not_Defined);
	}
}
