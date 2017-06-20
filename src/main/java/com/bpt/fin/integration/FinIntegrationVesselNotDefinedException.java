package com.bpt.fin.integration;

public class FinIntegrationVesselNotDefinedException extends FinIntegrationException {

	public FinIntegrationVesselNotDefinedException() {
		super(PostFlagConst.Missing_Vessel);
	}

}
