package com.bpt.ui.view.physical.insurance.vesselinsurance;

import java.util.Date;

public class VesselInsuranceResponse {

	private String resourceRef;

	private String vesselName;

	private Date vesselDate;

	private String insuranceCover;

	private String insuranceAmount;

	private String insuranceRef;

	private String insuranceStatus;

	private Date insuranceIssueDate;

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public Date getVesselDate() {
		return vesselDate;
	}

	public void setVesselDate(Date vesselDate) {
		this.vesselDate = vesselDate;
	}

	public String getInsuranceCover() {
		return insuranceCover;
	}

	public void setInsuranceCover(String insuranceCover) {
		this.insuranceCover = insuranceCover;
	}

	public String getInsuranceAmount() {
		return insuranceAmount;
	}

	public void setInsuranceAmount(String insuranceAmount) {
		this.insuranceAmount = insuranceAmount;
	}

	public String getInsuranceStatus() {
		return insuranceStatus;
	}

	public void setInsuranceStatus(String insuranceStatus) {
		this.insuranceStatus = insuranceStatus;
	}

	public Date getInsuranceIssueDate() {
		return insuranceIssueDate;
	}

	public void setInsuranceIssueDate(Date insuranceIssueDate) {
		this.insuranceIssueDate = insuranceIssueDate;
	}

	public String getInsuranceRef() {
		return insuranceRef;
	}

	public void setInsuranceRef(String insuranceRef) {
		this.insuranceRef = insuranceRef;
	}

}
