package com.bpt.ui.view.physical.confirmPreInsurance.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Item;
import com.bpt.entity.Ship;

public class ConfirmPreInsuranceRequest {

	private String resourceRef;
	private Ship vessel;
	private String sellContractRef;
	private Item incoterms;
	private Item insuranceCover;
	private BigDecimal insuredAmountFrom;
	private BigDecimal insuredAmountTo;
	private Date createDateFrom;
	private Date createDateTo;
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
	public Date getCreateDateFrom() {
		return createDateFrom;
	}
	public void setCreateDateFrom(Date createDateFrom) {
		this.createDateFrom = createDateFrom;
	}
	public Date getCreateDateTo() {
		return createDateTo;
	}
	public void setCreateDateTo(Date createDateTo) {
		this.createDateTo = createDateTo;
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
	public BigDecimal getInsuredAmountFrom() {
		return insuredAmountFrom;
	}
	public void setInsuredAmountFrom(BigDecimal insuredAmountFrom) {
		this.insuredAmountFrom = insuredAmountFrom;
	}
	public BigDecimal getInsuredAmountTo() {
		return insuredAmountTo;
	}
	public void setInsuredAmountTo(BigDecimal insuredAmountTo) {
		this.insuredAmountTo = insuredAmountTo;
	}
	public String getSellContractRef() {
		return sellContractRef;
	}
	public void setSellContractRef(String sellContractRef) {
		this.sellContractRef = sellContractRef;
	}
	public Item getIncoterms() {
		return incoterms;
	}
	public void setIncoterms(Item incoterms) {
		this.incoterms = incoterms;
	}
}
