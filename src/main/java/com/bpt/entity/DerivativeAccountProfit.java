package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

import java.util.Date;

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
	private double initalAmount;

	@Column(name = "inital_date")
	private double initalDate;

	@Column(name = "realized_profit")
	private double realizedProfit;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "trade_date")
	private Date tradeDate;

	@Column(name = "unrealied_profit")
	private double unrealiedProfit;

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

	public double getInitalAmount() {
		return this.initalAmount;
	}

	public void setInitalAmount(double initalAmount) {
		this.initalAmount = initalAmount;
	}

	public double getInitalDate() {
		return this.initalDate;
	}

	public void setInitalDate(double initalDate) {
		this.initalDate = initalDate;
	}

	public double getRealizedProfit() {
		return this.realizedProfit;
	}

	public void setRealizedProfit(double realizedProfit) {
		this.realizedProfit = realizedProfit;
	}

	public Date getTradeDate() {
		return this.tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public double getUnrealiedProfit() {
		return this.unrealiedProfit;
	}

	public void setUnrealiedProfit(double unrealiedProfit) {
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
		if (Double.doubleToLongBits(initalAmount) != Double.doubleToLongBits(other.initalAmount))
			return false;
		if (Double.doubleToLongBits(initalDate) != Double.doubleToLongBits(other.initalDate))
			return false;
		if (Double.doubleToLongBits(realizedProfit) != Double.doubleToLongBits(other.realizedProfit))
			return false;
		if (tradeDate == null) {
			if (other.tradeDate != null)
				return false;
		} else if (!tradeDate.equals(other.tradeDate))
			return false;
		if (Double.doubleToLongBits(unrealiedProfit) != Double.doubleToLongBits(other.unrealiedProfit))
			return false;
		return true;
	}

}