package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationDocTypeNotDefinedException extends FinIntegrationException {

	public FinIntegrationDocTypeNotDefinedException() {
		super(PostFlagConst.Missing_Doc_Type_Def);
	}
}
