package com.bpt.ui.view.physical.Contract.Payment.search;

import com.bpt.entity.Company;

public class InvoiceSearchFiled {

	// counterparty
	private Company counterparty;

	// 发票号
	private String invoiceRef;

	// 合同号
	private String conractRef;

	// 资源号
	private String resourceRef;

	public Company getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(Company counterparty) {
		this.counterparty = counterparty;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public String getConractRef() {
		return conractRef;
	}

	public void setConractRef(String conractRef) {
		this.conractRef = conractRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}
}
