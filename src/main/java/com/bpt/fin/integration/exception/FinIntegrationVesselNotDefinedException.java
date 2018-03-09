package com.bpt.fin.integration.exception;

import com.constant.PostFlagConst;

@SuppressWarnings("serial")
public class FinIntegrationVesselNotDefinedException extends FinIntegrationException {

	public FinIntegrationVesselNotDefinedException() {
		super(PostFlagConst.Missing_Vessel);
	}

}
