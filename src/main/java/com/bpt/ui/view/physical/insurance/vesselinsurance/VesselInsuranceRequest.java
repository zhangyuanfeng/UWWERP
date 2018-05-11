package com.bpt.ui.view.physical.insurance.vesselinsurance;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Item;
import com.bpt.entity.Ship;

public class VesselInsuranceRequest {

	private String resourceRef;

	private Ship vessel;

	private Date vesselDateFrom;
	private Date vesselDateTo;

	private Item insuranceCover;

	private BigDecimal insuranceAmountFrom;

	private BigDecimal insuranceAmountTo;

	private String insuranceRef;

	private Item insuranceStatus;

	private Date insuranceIssueDateFrom;
	private Date insuranceIssueDateTo;
	private Integer companyTeamId;
	
	private Integer currentUserId;

	public Integer getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(Integer currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public Item getInsuranceCover() {
		return insuranceCover;
	}

	public void setInsuranceCover(Item insuranceCover) {
		this.insuranceCover = insuranceCover;
	}

	public Item getInsuranceStatus() {
		return insuranceStatus;
	}

	public void setInsuranceStatus(Item insuranceStatus) {
		this.insuranceStatus = insuranceStatus;
	}

	public String getInsuranceRef() {
		return insuranceRef;
	}

	public void setInsuranceRef(String insuranceRef) {
		this.insuranceRef = insuranceRef;
	}

	public Date getVesselDateFrom() {
		return vesselDateFrom;
	}

	public void setVesselDateFrom(Date vesselDateFrom) {
		this.vesselDateFrom = vesselDateFrom;
	}

	public Date getVesselDateTo() {
		return vesselDateTo;
	}

	public void setVesselDateTo(Date vesselDateTo) {
		this.vesselDateTo = vesselDateTo;
	}

	public BigDecimal getInsuranceAmountFrom() {
		return insuranceAmountFrom;
	}

	public void setInsuranceAmountFrom(BigDecimal insuranceAmountFrom) {
		this.insuranceAmountFrom = insuranceAmountFrom;
	}

	public BigDecimal getInsuranceAmountTo() {
		return insuranceAmountTo;
	}

	public void setInsuranceAmountTo(BigDecimal insuranceAmountTo) {
		this.insuranceAmountTo = insuranceAmountTo;
	}

	public Date getInsuranceIssueDateFrom() {
		return insuranceIssueDateFrom;
	}

	public void setInsuranceIssueDateFrom(Date insuranceIssueDateFrom) {
		this.insuranceIssueDateFrom = insuranceIssueDateFrom;
	}

	public Date getInsuranceIssueDateTo() {
		return insuranceIssueDateTo;
	}

	public void setInsuranceIssueDateTo(Date insuranceIssueDateTo) {
		this.insuranceIssueDateTo = insuranceIssueDateTo;
	}

}
