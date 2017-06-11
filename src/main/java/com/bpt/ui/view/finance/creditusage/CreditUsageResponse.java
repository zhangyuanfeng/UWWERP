package com.bpt.ui.view.finance.creditusage;

public class CreditUsageResponse {

	//银行账户
	private String accountNo;
	//银行
	private String bank;
	//银行信用类别
	private String creditType;
	//币种
	private String currencyName;
	//总额度
	private Double totalAmount;
	//使用的额度
	private Double utilizedAmount;

	private Double remainingAmout;
	
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public String getCreditType() {
		return creditType;
	}
	public void setCreditType(String creditType) {
		this.creditType = creditType;
	}
	public String getCurrencyName() {
		return currencyName;
	}
	public void setCurrencyName(String currencyName) {
		this.currencyName = currencyName;
	}
	public Double getTotalAmount() {
		return totalAmount;
	}
	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}
	public Double getUtilizedAmount() {
		return utilizedAmount;
	}
	public void setUtilizedAmount(Double utilizedAmount) {
		this.utilizedAmount = utilizedAmount;
	}
	public Double getRemainingAmout() {
		return remainingAmout;
	}
	public void setRemainingAmout(Double remainingAmout) {
		this.remainingAmout = remainingAmout;
	}
	
}
