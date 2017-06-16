package com.bpt.ui.view.physical.confirmPreInsurance.search;

import java.util.Date;

public class ConfirmPreInsuranceResponse {

	private Integer resourceId;
	private String resourceRef;
	private String vesselName;
	private Integer sellContractId;
	private String sellContractRef;
	private String incoterms;
	private String insuranceCover;
	private Double insuredAmount;
	private Date createDate;
	
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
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
	public String getInsuranceCover() {
		return insuranceCover;
	}
	public void setInsuranceCover(String insuranceCover) {
		this.insuranceCover = insuranceCover;
	}
	public Double getInsuredAmount() {
		return insuredAmount;
	}
	public void setInsuredAmount(Double insuredAmount) {
		this.insuredAmount = insuredAmount;
	}
	public String getSellContractRef() {
		return sellContractRef;
	}
	public void setSellContractRef(String sellContractRef) {
		this.sellContractRef = sellContractRef;
	}
	public String getIncoterms() {
		return incoterms;
	}
	public void setIncoterms(String incoterms) {
		this.incoterms = incoterms;
	}
	public Integer getResourceId() {
		return resourceId;
	}
	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}
	public Integer getSellContractId() {
		return sellContractId;
	}
	public void setSellContractId(Integer sellContractId) {
		this.sellContractId = sellContractId;
	}
}