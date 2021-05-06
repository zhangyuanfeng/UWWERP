package com.bpt.ui.view.finance.creditusage;

import com.bpt.entity.Company;
import com.bpt.entity.Item;

public class LCCreditResponse {

	private Company bank;
	
	private Item type;
	
	private String bankName;
	
	private String creditType;
	
	private String totalCredit;
	
	private String availLimit;
	
	private String totalUtilized;
	
	private String pendingIssue;
	
	private String finalAvaLimit;
	
	private String margin;
	
	

	public Item getType() {
		return type;
	}

	public void setType(Item type) {
		this.type = type;
	}

	public Company getBank() {
		return bank;
	}

	public void setBank(Company bank) {
		this.bank = bank;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getCreditType() {
		return creditType;
	}

	public void setCreditType(String creditType) {
		this.creditType = creditType;
	}

	public String getTotalCredit() {
		return totalCredit;
	}

	public void setTotalCredit(String totalCredit) {
		this.totalCredit = totalCredit;
	}

	public String getAvailLimit() {
		return availLimit;
	}

	public void setAvailLimit(String availLimit) {
		this.availLimit = availLimit;
	}

	public String getTotalUtilized() {
		return totalUtilized;
	}

	public void setTotalUtilized(String totalUtilized) {
		this.totalUtilized = totalUtilized;
	}

	public String getPendingIssue() {
		return pendingIssue;
	}

	public void setPendingIssue(String pendingIssue) {
		this.pendingIssue = pendingIssue;
	}

	public String getFinalAvaLimit() {
		return finalAvaLimit;
	}

	public void setFinalAvaLimit(String finalAvaLimit) {
		this.finalAvaLimit = finalAvaLimit;
	}

	public String getMargin() {
		return margin;
	}

	public void setMargin(String margin) {
		this.margin = margin;
	}
	
	
}
