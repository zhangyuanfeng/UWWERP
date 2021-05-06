package com.bpt.ui.view.finance.creditusage;

import java.math.BigDecimal;
import java.util.Date;

public class BankCreditUsedResponse {

	private String lcNo;
	
	private String lcType;
	
	private String resourceRef;
	
	private String vesselName;
	
	private BigDecimal lcAmount;
	
	private BigDecimal lcBalance;
	
	private BigDecimal trUsage;
	
	private BigDecimal margin;
	
	private BigDecimal totalUsage;
	
	private Date lcExpriedDate;
	
	private String settlementTime;
	
	public String getLcNo() {
		return lcNo;
	}

	public void setLcNo(String lcNo) {
		this.lcNo = lcNo;
	}


	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}
	
	

	public String getLcType() {
		return lcType;
	}

	public void setLcType(String lcType) {
		this.lcType = lcType;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public BigDecimal getLcAmount() {
		return lcAmount;
	}

	public void setLcAmount(BigDecimal lcAmount) {
		this.lcAmount = lcAmount;
	}

	public BigDecimal getLcBalance() {
		return lcBalance;
	}

	public void setLcBalance(BigDecimal lcBalance) {
		this.lcBalance = lcBalance;
	}

	public BigDecimal getTrUsage() {
		return trUsage;
	}

	public void setTrUsage(BigDecimal trUsage) {
		this.trUsage = trUsage;
	}

	public BigDecimal getTotalUsage() {
		return totalUsage;
	}

	public void setTotalUsage(BigDecimal totalUsage) {
		this.totalUsage = totalUsage;
	}

	public Date getLcExpriedDate() {
		return lcExpriedDate;
	}

	public void setLcExpriedDate(Date lcExpriedDate) {
		this.lcExpriedDate = lcExpriedDate;
	}

	public String getSettlementTime() {
		return settlementTime;
	}

	public void setSettlementTime(String settlementTime) {
		this.settlementTime = settlementTime;
	}

	public BigDecimal getMargin() {
		return margin;
	}

	public void setMargin(BigDecimal margin) {
		this.margin = margin;
	}
	
	
}
