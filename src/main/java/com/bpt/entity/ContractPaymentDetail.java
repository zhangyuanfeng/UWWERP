package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "contract_payment_detail")
@NamedQuery(name = "ContractPaymentDetail.findAll", query = "SELECT c FROM ContractPaymentDetail c")
public class ContractPaymentDetail implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_id")
	private ContractPayment payment;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_invoice_id")
	private ContractInvoice contractInvoice;

	private Double amount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency")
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

/*	@Override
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
	}*/

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractPaymentDetail other = (ContractPaymentDetail) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (contractInvoice == null) {
			if (other.contractInvoice != null)
				return false;
		} else if (!contractInvoice.equals(other.contractInvoice))
			return false;
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (payment == null) {
			if (other.payment != null)
				return false;
		} else if (!payment.equals(other.payment))
			return false;
		return true;
	}

}