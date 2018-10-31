package com.bpt.entity;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "lc_limit")
public class LCLimit {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank_id")
	private Company bank;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_type")
	private Item accountType;

	@Column(name = "limit_amount")
	private BigDecimal limitAmount;
	
	@Column(name = "used_amount")
	private BigDecimal usedAmount;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Company getBank() {
		return bank;
	}

	public void setBank(Company bank) {
		this.bank = bank;
	}

	public Item getAccountType() {
		return accountType;
	}

	public void setAccountType(Item accountType) {
		this.accountType = accountType;
	}

	public BigDecimal getLimitAmount() {
		return limitAmount;
	}

	public void setLimitAmount(BigDecimal limitAmount) {
		this.limitAmount = limitAmount;
	}

	public BigDecimal getUsedAmount() {
		return usedAmount;
	}

	public void setUsedAmount(BigDecimal usedAmount) {
		this.usedAmount = usedAmount;
	}


	
	
}
