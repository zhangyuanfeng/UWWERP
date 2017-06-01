package com.bpt.fin.integration;

import java.sql.Date;

public class ArApIntegrationData {
	
	public String docType ;
	public Date gendate;
	public String invNo;
	public String resourceNo;
	public String customerCode;
	public String vendorCode;
	public String descption;
	public String ccy;
	public Double xRate = 1.0000;
	public Double originalAMT = 0.00;
	public Double originalTaxAMT = 0.00;
	public Double originalAMTExTax = 0.00;
	public Double localAMT = 0.00;
	public Double localTaxAMT = 0.00;
	public Double localAMTExTax = 0.00;
	public Double quantity = 0.00;
	public String arapAccount;
	public String taxAccount ;
	public String oppositeAccount;
	public Integer phase ;
	public String exInvNo;
	public Double exInvAmt;
	public String action;
	
	public String getDocType() {
		return docType;
	}
	public void setDocType(String docType) {
		this.docType = docType;
	}
	public Date getGendate() {
		return gendate;
	}
	public void setGendate(Date gendate) {
		this.gendate = gendate;
	}
	public String getInvNo() {
		return invNo;
	}
	public void setInvNo(String invNo) {
		this.invNo = invNo;
	}
	public String getResourceNo() {
		return resourceNo;
	}
	public void setResourceNo(String resourceNo) {
		this.resourceNo = resourceNo;
	}
	public String getCustomerCode() {
		return customerCode;
	}
	public void setCustomerCode(String customerCode) {
		this.customerCode = customerCode;
	}
	public String getVendorCode() {
		return vendorCode;
	}
	public void setVendorCode(String vendorCode) {
		this.vendorCode = vendorCode;
	}
	public String getDescption() {
		return descption;
	}
	public void setDescption(String descption) {
		this.descption = descption;
	}
	public String getCcy() {
		return ccy;
	}
	public void setCcy(String ccy) {
		this.ccy = ccy;
	}
	public Double getxRate() {
		return xRate;
	}
	public void setxRate(Double xRate) {
		this.xRate = xRate;
	}
	public Double getOriginalAMT() {
		return originalAMT;
	}
	public void setOriginalAMT(Double originalAMT) {
		this.originalAMT = originalAMT;
	}
	public Double getOriginalTaxAMT() {
		return originalTaxAMT;
	}
	public void setOriginalTaxAMT(Double originalTaxAMT) {
		this.originalTaxAMT = originalTaxAMT;
	}
	public Double getOriginalAMTExTax() {
		return originalAMTExTax;
	}
	public void setOriginalAMTExTax(Double originalAMTExTax) {
		this.originalAMTExTax = originalAMTExTax;
	}
	public Double getLocalAMT() {
		return localAMT;
	}
	public void setLocalAMT(Double localAMT) {
		this.localAMT = localAMT;
	}
	public Double getLocalTaxAMT() {
		return localTaxAMT;
	}
	public void setLocalTaxAMT(Double localTaxAMT) {
		this.localTaxAMT = localTaxAMT;
	}
	public Double getLocalAMTExTax() {
		return localAMTExTax;
	}
	public void setLocalAMTExTax(Double localAMTExTax) {
		this.localAMTExTax = localAMTExTax;
	}
	public Double getQuantity() {
		return quantity;
	}
	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}
	public String getArapAccount() {
		return arapAccount;
	}
	public void setArapAccount(String arapAccount) {
		this.arapAccount = arapAccount;
	}
	public String getTaxAccount() {
		return taxAccount;
	}
	public void setTaxAccount(String taxAccount) {
		this.taxAccount = taxAccount;
	}
	public String getOppositeAccount() {
		return oppositeAccount;
	}
	public void setOppositeAccount(String oppositeAccount) {
		this.oppositeAccount = oppositeAccount;
	}
	public Integer getPhase() {
		return phase;
	}
	public void setPhase(Integer phase) {
		this.phase = phase;
	}
	public String getExInvNo() {
		return exInvNo;
	}
	public void setExInvNo(String exInvNo) {
		this.exInvNo = exInvNo;
	}
	public Double getExInvAmt() {
		return exInvAmt;
	}
	public void setExInvAmt(Double exInvAmt) {
		this.exInvAmt = exInvAmt;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}
	
}
