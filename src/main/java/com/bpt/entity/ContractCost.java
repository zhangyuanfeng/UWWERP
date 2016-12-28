package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the contract_cost database table.
 * 
 */
@Entity
@Table(name="contract_cost")
@NamedQuery(name="ContractCost.findAll", query="SELECT c FROM ContractCost c")
public class ContractCost implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double amount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="cost_type")
	private Item costType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency_id")
	private Item currency;

	@Temporal(TemporalType.DATE)
	private Date date;

	private String detail;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="payment_term_id")
	private Item paymentTerm;

	//bi-directional many-to-one association to Company
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="counterparty_id")
	private Company company;

	//bi-directional many-to-one association to Contract
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="contract_id")
	private Contract contract;

	public ContractCost() {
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

	public Item getCostType() {
		return costType;
	}

	public void setCostType(Item costType) {
		this.costType = costType;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public Item getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(Item paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	

}