package com.bpt.ui.view.finance.creditusage;

import java.math.BigDecimal;
import java.util.Date;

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
	private BigDecimal totalAmount;
	//使用的额度
	private BigDecimal utilizedAmount;

	private BigDecimal remainingAmout;
	
	private Date lcExpriedDate;
	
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
	public BigDecimal getTotalAmount() {
		return totalAmount;
	}
	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}
	public BigDecimal getUtilizedAmount() {
		return utilizedAmount;
	}
	public void setUtilizedAmount(BigDecimal utilizedAmount) {
		this.utilizedAmount = utilizedAmount;
	}
	public BigDecimal getRemainingAmout() {
		return remainingAmout;
	}
	public void setRemainingAmout(BigDecimal remainingAmout) {
		this.remainingAmout = remainingAmout;
	}
	public Date getLcExpriedDate() {
		return lcExpriedDate;
	}
	public void setLcExpriedDate(Date lcExpriedDate) {
		this.lcExpriedDate = lcExpriedDate;
	}
	
	
}
