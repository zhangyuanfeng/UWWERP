package com.bpt.ui.view.finance.tr.search;

import java.util.Date;

public class TrustReceiptResponse {

	// trID
	private Integer jobNo;

	// 信用证号
	private String lcRef;

	// 资源号
	private String resourceRef;

	// 状态
	private String statusName;

	// 账号
	private String account;

	// 银行
	private String bankName;

	// 金额
	private Double amount;

	// 剩余数量
	private Double remainingAmt;

	// 币种
	private String currency;

	// 使用日期
	private Date usageDate;

	// 到期日
	private Date expireDate;

	//
	private Double settledAmt;

	private Double settlingAmt;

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

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Double getRemainingAmt() {
		return remainingAmt;
	}

	public void setRemainingAmt(Double remainingAmt) {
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

	public Double getSettledAmt() {
		return settledAmt == null ? 0D : settledAmt;
	}

	public void setSettledAmt(Double settledAmt) {
		this.settledAmt = settledAmt;
	}

	public Double getSettlingAmt() {
		return settlingAmt == null ? this.amount - (this.settledAmt == null ? 0D : this.settledAmt) : settlingAmt;
	}

	public void setSettlingAmt(Double settlingAmt) {
		this.settlingAmt = settlingAmt;
	}

}
