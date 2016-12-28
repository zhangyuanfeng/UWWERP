package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the derivative_account_profit database table.
 * 
 */
@Entity
@Table(name="derivative_account_profit")
@NamedQuery(name="DerivativeAccountProfit.findAll", query="SELECT d FROM DerivativeAccountProfit d")
public class DerivativeAccountProfit implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="inital_amount")
	private double initalAmount;

	@Column(name="inital_date")
	private double initalDate;

	@Column(name="realized_profit")
	private double realizedProfit;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="trade_date")
	private Date tradeDate;

	@Column(name="unrealied_profit")
	private double unrealiedProfit;

	//bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="account_id")
	private DerivativeAccount derivativeAccount;

	public DerivativeAccountProfit() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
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

}