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
 * The persistent class for the derivative_position database table.
 *
 */
@Entity
@Table(name = "derivative_balance")
@NamedQuery(name = "DerivativeBalance.findAll", query = "SELECT d FROM DerivativeBalance d")
public class DerivativeBalance implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "tradedate")
	private Date tradeDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_id")
	private DerivativeAccount derivativeAccount;

	@Column(name = "balance_amount")
	private BigDecimal balanceAmount;
	
	@Column(name = "realized_amount")
	private BigDecimal realizedAmount;
	
	@Column(name = "unrealized_amount")
	private BigDecimal unrealizedAmount;
	
	@Column(name = "deposit_amount")
	private BigDecimal depositAmount;
	
	@Column(name = "trade_cost")
	private BigDecimal tradeCost;

	public DerivativeBalance() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public DerivativeAccount getDerivativeAccount() {
		return derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

	public BigDecimal getBalanceAmount() {
		return balanceAmount;
	}

	public void setBalanceAmount(BigDecimal balanceAmount) {
		this.balanceAmount = balanceAmount;
	}

	public BigDecimal getRealizedAmount() {
		return realizedAmount;
	}

	public void setRealizedAmount(BigDecimal realizedAmount) {
		this.realizedAmount = realizedAmount;
	}

	public BigDecimal getUnrealizedAmount() {
		return unrealizedAmount;
	}

	public void setUnrealizedAmount(BigDecimal unrealizedAmount) {
		this.unrealizedAmount = unrealizedAmount;
	}

	public BigDecimal getDepositAmount() {
		return depositAmount;
	}

	public void setDepositAmount(BigDecimal depositAmount) {
		this.depositAmount = depositAmount;
	}

	public BigDecimal getTradeCost() {
		return tradeCost;
	}

	public void setTradeCost(BigDecimal tradeCost) {
		this.tradeCost = tradeCost;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativeBalance other = (DerivativeBalance) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativeBalance other = (DerivativeBalance) obj;
		if (tradeDate == null) {
			if (other.tradeDate != null)
				return false;
		} else if (!tradeDate.equals(other.tradeDate))
			return false;
		if (derivativeAccount == null) {
			if (other.derivativeAccount != null)
				return false;
		} else if (!derivativeAccount.equals(other.derivativeAccount))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (balanceAmount.compareTo(other.balanceAmount)!=0)
			return false;
		if (realizedAmount.compareTo(other.realizedAmount)!=0)
			return false;
		if (unrealizedAmount.compareTo(other.unrealizedAmount)!=0)
			return false;
		if (depositAmount.compareTo(other.depositAmount)!=0)
			return false;
		if (tradeCost.compareTo(other.tradeCost)!=0)
			return false;
		return true;
	}
}