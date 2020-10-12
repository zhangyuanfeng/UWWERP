package com.bpt.ui.view.physical.Contract.needingLC;

import java.math.BigDecimal;
import java.util.Date;

public class NeedLCRespond {
	
	// 合同号
	private String contractRef;
	// 资源号
	private String contractResourceRef;
	// 状态
	private String contractStatus;
	//船名
	private String vessel;
	
	private String regardAs;
	
	private String laycan;
	
	private String beneficiary;
	
	private String latestDate;
	
	private Date requestDate;
	
	private Date updateDate;
	
	private String lcStatus;
	
	private String picName;
	
	private String contractCmmt;
	
	private String picCmmt;
	
	private String checkerCmmt;
	
	private String priceShort;
	
	private BigDecimal requestPrice;
	
	private BigDecimal estLCAmount;
	
	private BigDecimal qty;

	
	
	public String getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(String regardAs) {
		this.regardAs = regardAs;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getContractResourceRef() {
		return contractResourceRef;
	}

	public void setContractResourceRef(String contractResourceRef) {
		this.contractResourceRef = contractResourceRef;
	}

	public String getContractStatus() {
		return contractStatus;
	}

	public void setContractStatus(String contractStatus) {
		this.contractStatus = contractStatus;
	}

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

	public String getBeneficiary() {
		return beneficiary;
	}

	public void setBeneficiary(String beneficiary) {
		this.beneficiary = beneficiary;
	}

	public String getLatestDate() {
		return latestDate;
	}

	public void setLatestDate(String latestDate) {
		this.latestDate = latestDate;
	}

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	
	
	public BigDecimal getQty() {
		return qty;
	}

	public void setQty(BigDecimal qty) {
		this.qty = qty;
	}

	public String getPriceShort() {
		return priceShort;
	}

	public void setPriceShort(String priceShort) {
		this.priceShort = priceShort;
	}

	public String getLaycan() {
		return laycan;
	}

	public void setLaycan(String laycan) {
		this.laycan = laycan;
	}

	public BigDecimal getEstLCAmount() {
		return estLCAmount;
	}

	public void setEstLCAmount(BigDecimal estLCAmount) {
		this.estLCAmount = estLCAmount;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public String getLcStatus() {
		return lcStatus;
	}

	public void setLcStatus(String lcStatus) {
		this.lcStatus = lcStatus;
	}

	public String getPicName() {
		return picName;
	}

	public void setPicName(String picName) {
		this.picName = picName;
	}

	public String getContractCmmt() {
		return contractCmmt;
	}

	public void setContractCmmt(String contractCmmt) {
		this.contractCmmt = contractCmmt;
	}

	public String getPicCmmt() {
		return picCmmt;
	}

	public void setPicCmmt(String picCmmt) {
		this.picCmmt = picCmmt;
	}

	public String getCheckerCmmt() {
		return checkerCmmt;
	}

	public void setCheckerCmmt(String checkerCmmt) {
		this.checkerCmmt = checkerCmmt;
	}

	public BigDecimal getRequestPrice() {
		return requestPrice;
	}

	public void setRequestPrice(BigDecimal requestPrice) {
		this.requestPrice = requestPrice;
	}
	
	
	
}
