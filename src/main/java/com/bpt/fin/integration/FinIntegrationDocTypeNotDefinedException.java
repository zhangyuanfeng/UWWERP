package com.bpt.fin.integration;

public class FinIntegrationDocTypeNotDefinedException extends FinIntegrationException {

	public FinIntegrationDocTypeNotDefinedException() {
		super(PostFlagConst.Missing_Doc_Type_Def);
	}
}
