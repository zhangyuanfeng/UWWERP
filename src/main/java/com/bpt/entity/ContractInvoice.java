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
	private Integer id;

	private Double amount;
	
	@Column(name="invoice_ref")
	private String invoiceRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="counterparty_id")
	private Company counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name="create_date")
	private Date createDate;

	private String detail;

	@Column(name="invoice_status_id")
	private Item invoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency")
	private Item currency;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="contract_id")
	private Contract contract;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="invoice_type_id")
	private Item invoiceType;
	
	public ContractInvoice() {
	}


	public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public Double getAmount() {
		return amount;
	}


	public void setAmount(Double amount) {
		this.amount = amount;
	}


	public String getInvoiceRef() {
		return invoiceRef;
	}


	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

/*
	public Company getCounterpartyId() {
		return counterpartyId;
	}


	public void setCounterpartyId(Company counterpartyId) {
		this.counterpartyId = counterpartyId;
	}
*/

	public Date getCreateDate() {
		return createDate;
	}


	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}


	public String getDetail() {
		return detail;
	}


	public void setDetail(String detail) {
		this.detail = detail;
	}


	public Item getInvoiceStatusId() {
		return invoiceStatusId;
	}


	public void setInvoiceStatusId(Item invoiceStatusId) {
		this.invoiceStatusId = invoiceStatusId;
	}


	public Contract getContract() {
		return contract;
	}


	public void setContract(Contract contract) {
		this.contract = contract;
	}


	public Item getInvoiceType() {
		return invoiceType;
	}


	public void setInvoiceType(Item invoiceType) {
		this.invoiceType = invoiceType;
	}


	public Item getCurrency() {
		return currency;
	}


	public void setCurrency(Item currency) {
		this.currency = currency;
	}


	public Company getCounterpartyId() {
		return counterpartyId;
	}


	public void setCounterpartyId(Company counterpartyId) {
		this.counterpartyId = counterpartyId;
	}


}