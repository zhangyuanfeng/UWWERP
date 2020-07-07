package com.bpt.ui.view.finance.tr.search;

import java.math.BigDecimal;
import java.util.Date;

public class TrustReceiptResponse {

	// trID
	private Integer jobNo;

	// 信用证号
	private String lcRef;

	// 资源号
	private String resourceRef;
	
	// profitCenter
	private String profitCenter;

	// 状态
	private String statusName;

	// 账号
	private String account;

	// 银行
	private String bankName;

	// 金额
	private BigDecimal amount;

	// 剩余数量
	private BigDecimal remainingAmt;

	// 币种
	private String currency;

	// 使用日期
	private Date usageDate;

	// 到期日
	private Date expireDate;
	
	// 到期日
	private Date settleDate;

	//
	private BigDecimal settledAmt;

	private BigDecimal settlingAmt;
	
	private String invRef;
	
	public Integer getJobNo() {
		return jobNo;
	}

	public void setJobNo(Integer jobNo) {
		this.jobNo = jobNo;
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

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getRemainingAmt() {
		return remainingAmt;
	}

	public void setRemainingAmt(BigDecimal remainingAmt) {
		this.remainingAmt = remainingAmt;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public Date getUsageDate() {
		return usageDate;
	}

	public void setUsageDate(Date usageDate) {
		this.usageDate = usageDate;
	}

	public Date getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}

	public BigDecimal getSettledAmt() {
		return settledAmt == null ? new BigDecimal("0") : settledAmt;
	}

	public void setSettledAmt(BigDecimal settledAmt) {
		this.settledAmt = settledAmt;
	}

	public BigDecimal getSettlingAmt() {
		return settlingAmt == null ? this.amount.subtract(this.settledAmt == null ? new BigDecimal("0") : this.settledAmt) : settlingAmt;
	}

	public void setSettlingAmt(BigDecimal settlingAmt) {
		this.settlingAmt = settlingAmt;
	}

	public String getInvRef() {
		return invRef;
	}

	public void setInvRef(String invRef) {
		this.invRef = invRef;
	}

	public Date getSettleDate() {
		return settleDate;
	}

	public void setSettleDate(Date settleDate) {
		this.settleDate = settleDate;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}

	
}
