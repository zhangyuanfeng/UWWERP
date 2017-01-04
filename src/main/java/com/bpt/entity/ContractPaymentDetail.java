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


	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true, nullable=false)
	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}


}