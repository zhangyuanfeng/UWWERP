package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ContractInvoiceOffsetModel {

	private Integer contractInvoiceId;

	private Integer linkContractInvoiceId;

	private BigDecimal amount;

	private Integer databaseId;

	private String databaseName;

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public Integer getLinkContractInvoiceId() {
		return linkContractInvoiceId;
	}

	public void setLinkContractInvoiceId(Integer linkContractInvoiceId) {
		this.linkContractInvoiceId = linkContractInvoiceId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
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
