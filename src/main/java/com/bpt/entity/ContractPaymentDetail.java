package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name="contract_payment_detail")
@NamedQuery(name="ContractPaymentDetail.findAll", query="SELECT c FROM ContractPaymentDetail c")
public class ContractPaymentDetail implements Serializable {
	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true, nullable=false)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="payment_id")
	private ContractPayment payment;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="contract_invoice_id")
	private ContractInvoice contractInvoice;
	
	private Double amount;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency")
	private Item currency;

	public ContractPaymentDetail() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}


	public ContractPayment getPayment() {
		return payment;
	}


	public void setPayment(ContractPayment payment) {
		this.payment = payment;
	}


	public ContractInvoice getContractInvoice() {
		return contractInvoice;
	}

	public void setContractInvoice(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
	}

	public Double getAmount() {
		return amount;
	}


	public void setAmount(Double amount) {
		this.amount = amount;
	}


	public Item getCurrency() {
		return currency;
	}


	public void setCurrency(Item currency) {
		this.currency = currency;
	}


	@Override
	public int hashCode() {
		final int prime = 42;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractPaymentDetail other = (ContractPaymentDetail) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}