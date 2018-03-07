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
 * The persistent class for the derivative_account_profit database table.
 *
 */
@Entity
@Table(name = "derivative_account_profit")
@NamedQuery(name = "DerivativeAccountProfit.findAll", query = "SELECT d FROM DerivativeAccountProfit d")
public class DerivativeAccountProfit implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "inital_amount")
	private BigDecimal initalAmount;

	@Column(name = "inital_date")
	private BigDecimal initalDate;

	@Column(name = "realized_profit")
	private BigDecimal realizedProfit;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "trade_date")
	private Date tradeDate;

	@Column(name = "unrealied_profit")
	private BigDecimal unrealiedProfit;

	// bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "account_id")
	private DerivativeAccount derivativeAccount;

	public DerivativeAccountProfit() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getInitalAmount() {
		return this.initalAmount;
	}

	public void setInitalAmount(BigDecimal initalAmount) {
		this.initalAmount = initalAmount;
	}

	public BigDecimal getInitalDate() {
		return this.initalDate;
	}

	public void setInitalDate(BigDecimal initalDate) {
		this.initalDate = initalDate;
	}

	public BigDecimal getRealizedProfit() {
		return this.realizedProfit;
	}

	public void setRealizedProfit(BigDecimal realizedProfit) {
		this.realizedProfit = realizedProfit;
	}

	public Date getTradeDate() {
		return this.tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public BigDecimal getUnrealiedProfit() {
		return this.unrealiedProfit;
	}

	public void setUnrealiedProfit(BigDecimal unrealiedProfit) {
		this.unrealiedProfit = unrealiedProfit;
	}

	public DerivativeAccount getDerivativeAccount() {
		return this.derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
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
		DerivativeAccountProfit other = (DerivativeAccountProfit) obj;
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
		DerivativeAccountProfit other = (DerivativeAccountProfit) obj;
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
		if (initalAmount.compareTo(other.initalAmount) != 0)
			return false;
		if (initalDate.compareTo(other.initalDate)!=0)
			return false;
		if (realizedProfit.compareTo(other.realizedProfit) !=0)
			return false;
		if (tradeDate == null) {
			if (other.tradeDate != null)
				return false;
		} else if (!tradeDate.equals(other.tradeDate))
			return false;
		if (unrealiedProfit.compareTo(other.unrealiedProfit) !=0)
			return false;
		return true;
	}

}