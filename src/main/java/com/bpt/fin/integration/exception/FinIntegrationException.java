package com.bpt.fin.integration.exception;

@SuppressWarnings("serial")
public class FinIntegrationException extends Exception {
	protected Integer errorCode;

	public Integer getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(Integer errorCode) {
		this.errorCode = errorCode;
	}
	
	public FinIntegrationException(Integer errorCode){
		super();
		setErrorCode(errorCode);
		
	}
	
}
