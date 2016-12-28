package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the contract_invoice database table.
 * 
 */
@Entity
@Table(name="contract_invoice")
@NamedQuery(name="ContractInvoice.findAll", query="SELECT c FROM ContractInvoice c")
public class ContractInvoice implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	private double amount;

	@Column(name="counterparty_id")
	private int counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name="create_date")
	private Date createDate;

	private String detail;

	@Column(name="invoice_status_id")
	private int invoiceStatusId;

	@Column(name="invoice_type_id")
	private int invoiceTypeId;

	public ContractInvoice() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getAmount() {
		return this.amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public int getCounterpartyId() {
		return this.counterpartyId;
	}

	public void setCounterpartyId(int counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getDetail() {
		return this.detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public int getInvoiceStatusId() {
		return this.invoiceStatusId;
	}

	public void setInvoiceStatusId(int invoiceStatusId) {
		this.invoiceStatusId = invoiceStatusId;
	}

	public int getInvoiceTypeId() {
		return this.invoiceTypeId;
	}

	public void setInvoiceTypeId(int invoiceTypeId) {
		this.invoiceTypeId = invoiceTypeId;
	}

}