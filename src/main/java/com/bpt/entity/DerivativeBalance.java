package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_balance")
@NamedQuery(name = "DerivativeBalance.findAll", query = "SELECT d FROM DerivativeBalance d")
public class DerivativeBalance implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Column(name = "trade_cost")
	private BigDecimal tradeCost;
	
	@Column(name = "deposit_amount")
	private BigDecimal depositAmount;
	
	@Column(name = "unrealized_amount")
	private BigDecimal unrealizedAmount;
	
	@Column(name = "realized_amount")
	private BigDecimal realizedAmount;
	
	@Column(name = "balance_amount")
	private BigDecimal balanceAmount;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_id")
	private DerivativeAccount account;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	public DerivativeBalance() {
	}
	
	

	public BigDecimal getTradeCost() {
		return tradeCost;
	}



	public void setTradeCost(BigDecimal tradeCost) {
		this.tradeCost = tradeCost;
	}



	public BigDecimal getDepositAmount() {
		return depositAmount;
	}



	public void setDepositAmount(BigDecimal depositAmount) {
		this.depositAmount = depositAmount;
	}



	public BigDecimal getUnrealizedAmount() {
		return unrealizedAmount;
	}



	public void setUnrealizedAmount(BigDecimal unrealizedAmount) {
		this.unrealizedAmount = unrealizedAmount;
	}



	public BigDecimal getRealizedAmount() {
		return realizedAmount;
	}



	public void setRealizedAmount(BigDecimal realizedAmount) {
		this.realizedAmount = realizedAmount;
	}



	public BigDecimal getBalanceAmount() {
		return balanceAmount;
	}



	public void setBalanceAmount(BigDecimal balanceAmount) {
		this.balanceAmount = balanceAmount;
	}



	public DerivativeAccount getAccount() {
		return account;
	}



	public void setAccount(DerivativeAccount account) {
		this.account = account;
	}



	public Date getTradeDate() {
		return tradeDate;
	}



	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}



	public void setId(Integer id) {
		this.id = id;
	}



	@Override
	public boolean entityEqual(Object obj) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Integer getId() {
		// TODO Auto-generated method stub
		return null;
	}


}