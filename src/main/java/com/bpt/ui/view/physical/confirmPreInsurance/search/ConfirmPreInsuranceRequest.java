package com.bpt.ui.view.physical.confirmPreInsurance.search;

import java.util.Date;

import com.bpt.entity.Item;
import com.bpt.entity.Ship;

public class ConfirmPreInsuranceRequest {

	private String resourceRef;
	private Ship vessel;
	private String sellContractRef;
	private Item incoterms;
	private Item insuranceCover;
	private Double insuredAmountFrom;
	private Double insuredAmountTo;
	private Date createDateFrom;
	private Date createDateTo;
	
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
	public Double getInsuredAmountFrom() {
		return insuredAmountFrom;
	}
	public void setInsuredAmountFrom(Double insuredAmountFrom) {
		this.insuredAmountFrom = insuredAmountFrom;
	}
	public Double getInsuredAmountTo() {
		return insuredAmountTo;
	}
	public void setInsuredAmountTo(Double insuredAmountTo) {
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
