package com.bpt.ui.view.finance.tr.search;

import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;

public class TrustReceiptRequest {

	// trId
	private Integer jobNo;

	// 信用证号
	private String lcRef;

	// 资源号
	private String resourceRef;

	// 状态
	private Item status;

	// 账号
	private String account;

	// 银行
	private Company bankName;

	// 金额
	private Double amount;

	// 剩余数量
	private Double remainingAmt;

	// 币种
	private Item currency;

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

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public Company getBankName() {
		return bankName;
	}

	public void setBankName(Company bankName) {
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

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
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
		return settledAmt;
	}

	public void setSettledAmt(Double settledAmt) {
		this.settledAmt = settledAmt;
	}

	public Double getSettlingAmt() {
		return settlingAmt;
	}

	public void setSettlingAmt(Double settlingAmt) {
		this.settlingAmt = settlingAmt;
	}

}
