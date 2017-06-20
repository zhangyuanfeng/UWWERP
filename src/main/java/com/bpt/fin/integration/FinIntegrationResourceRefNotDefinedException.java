package com.bpt.fin.integration;

public class FinIntegrationResourceRefNotDefinedException extends FinIntegrationException {

	public FinIntegrationResourceRefNotDefinedException() {
		super(PostFlagConst.Missing_Resource_Ref);
	}

}
