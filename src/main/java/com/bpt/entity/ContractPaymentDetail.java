package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.List;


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
	@JoinColumn(name="contract_cost_id")
	private ContractCost contractCost;
	
	private Double amount;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency_id")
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


	public ContractCost getContractCost() {
		return contractCost;
	}


	public void setContractCost(ContractCost contractCost) {
		this.contractCost = contractCost;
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


}