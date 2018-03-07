package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationInvTypeNotDefinedException extends FinIntegrationException {

	public FinIntegrationInvTypeNotDefinedException() {
		super(PostFlagConst.Missing_Inv_Type_Def);
		// TODO Auto-generated constructor stub
	}

}
