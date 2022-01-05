package com.bpt.ui.view.finance.LC.search;

import java.math.BigDecimal;
import java.util.Date;

public class LCPendingUpdateResponse {

	private Integer lcId;

	private String lcRef;

	private String resourceRef;
	
	private String vesselName;
	
	private BigDecimal blQty;

	private Date lcDate;

	private String beneficiary;

	private String applicant;

	private String imported;

	private String statusName;

	private String issuingBank;

	private BigDecimal lcAmount;

	private BigDecimal lcSettled;

	private String lcCurrency;

	private String lcType;

	private Date expiryDate;

	private String operator;

	private Integer statusId;

	private Date createTime;
	
	private String lcTol;
	
	private BigDecimal lcMaxAmount;

	private String advisingBank;
	
	
	
	public String getAdvisingBank() {
		return advisingBank;
	}

	public void setAdvisingBank(String advisingBank) {
		this.advisingBank = advisingBank;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getLcId() {
		return lcId;
	}

	public void setLcId(Integer lcId) {
		this.lcId = lcId;
	}

	public String getLcRef() {
		return lcRef;
	}

	public void setLcRef(String lcRef) {
		this.lcRef = lcRef;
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

	public String getBeneficiary() {
		return beneficiary;
	}

	public void setBeneficiary(String beneficiary) {
		this.beneficiary = beneficiary;
	}

	public String getImported() {
		return imported;
	}

	public void setImported(String imported) {
		this.imported = imported;
	}

	public String getIssuingBank() {
		return issuingBank;
	}

	public void setIssuingBank(String issuingBank) {
		this.issuingBank = issuingBank;
	}

	public BigDecimal getLcAmount() {
		return lcAmount;
	}

	public void setLcAmount(BigDecimal lcAmount) {
		this.lcAmount = lcAmount;
	}

	public BigDecimal getLcSettled() {
		return lcSettled == null ? new BigDecimal("0") : lcSettled;
	}

	public void setLcSettled(BigDecimal lcSettled) {
		this.lcSettled = lcSettled;
	}

	public String getLcCurrency() {
		return lcCurrency;
	}

	public void setLcCurrency(String lcCurrency) {
		this.lcCurrency = lcCurrency;
	}

	public String getLcType() {
		return lcType;
	}

	public void setLcType(String lcType) {
		this.lcType = lcType;
	}

	public Date getExpiryDate() {
		return expiryDate;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public Date getLcDate() {
		return lcDate;
	}

	public void setLcDate(Date lcDate) {
		this.lcDate = lcDate;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public String getApplicant() {
		return applicant;
	}

	public void setApplicant(String applicant) {
		this.applicant = applicant;
	}

	public String getLcTol() {
		return lcTol;
	}

	public void setLcTol(String lcTol) {
		this.lcTol = lcTol;
	}

	public BigDecimal getLcMaxAmount() {
		return lcMaxAmount;
	}

	public void setLcMaxAmount(BigDecimal lcMaxAmount) {
		this.lcMaxAmount = lcMaxAmount;
	}

	public BigDecimal getBlQty() {
		return blQty;
	}

	public void setBlQty(BigDecimal blQty) {
		this.blQty = blQty;
	}
	
	

}
