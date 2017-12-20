package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ContractInvoiceDetailModel {

	private Integer contractInvoiceId;

	private Integer contractCostId;

	private BigDecimal amount;

	private Integer currencyId;

	private BigDecimal percentage;

	private Integer databaseId;

	private String databaseName;

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public Integer getContractCostId() {
		return contractCostId;
	}

	public void setContractCostId(Integer contractCostId) {
		this.contractCostId = contractCostId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public BigDecimal getPercentage() {
		return percentage;
	}

	public void setPercentage(BigDecimal percentage) {
		this.percentage = percentage;
	}

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

}
