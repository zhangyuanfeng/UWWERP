package com.bpt.activiti.delegate;

public class ContractInfo {

	private String contractId;

	private String contractRef;

	private String costCenterCode;

	private String lcStatus;

	private String lcDueDate;

	private String ciqStatus;

	private String ciqDueDate;

	private String ivStatus;

	private String ivDueDate;

	private String vessel;

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getCostCenterCode() {
		return costCenterCode;
	}

	public void setCostCenterCode(String costCenterCode) {
		this.costCenterCode = costCenterCode;
	}

	public String getLcStatus() {
		return lcStatus;
	}

	public void setLcStatus(String lcStatus) {
		this.lcStatus = lcStatus;
	}

	public String getCiqStatus() {
		return ciqStatus;
	}

	public void setCiqStatus(String ciqStatus) {
		this.ciqStatus = ciqStatus;
	}

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

	public String getIvStatus() {
		return ivStatus;
	}

	public void setIvStatus(String ivStatus) {
		this.ivStatus = ivStatus;
	}

	public String getLcDueDate() {
		return lcDueDate;
	}

	public void setLcDueDate(String lcDueDate) {
		this.lcDueDate = lcDueDate;
	}

	public String getCiqDueDate() {
		return ciqDueDate;
	}

	public void setCiqDueDate(String ciqDueDate) {
		this.ciqDueDate = ciqDueDate;
	}

	public String getIvDueDate() {
		return ivDueDate;
	}

	public void setIvDueDate(String ivDueDate) {
		this.ivDueDate = ivDueDate;
	}

}