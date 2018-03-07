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
import javax.persistence.Transient;

import com.bpt.entity.Item;

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_stock_balance")
@NamedQuery(name = "DerivativeStockBalance.findAll", query = "SELECT d FROM DerivativeStockBalance d")
public class DerivativeStockBalance implements Serializable {
	private static final long serialVersionUID = 1L;

	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_id")
	private DerivativeAccount account;
	
	@Column(name = "total_amount")
	private BigDecimal totalAmount;
	
	@Column(name = "cash_amount")
	private BigDecimal cashAmount;
	
	@Column(name = "stock_amount")
	private BigDecimal stockAmount;
	
	@Column(name = "unreal_profit_amount")
	private BigDecimal unrealProfitAmount;
	
	@Column(name = "real_profit_amount")
	private BigDecimal realProfitAmount;
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Transient
	Item currency;
	
	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public DerivativeAccount getAccount() {
		return account;
	}

	public void setAccount(DerivativeAccount account) {
		this.account = account;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public BigDecimal getCashAmount() {
		return cashAmount;
	}

	public void setCashAmount(BigDecimal cashAmount) {
		this.cashAmount = cashAmount;
	}

	public BigDecimal getStockAmount() {
		return stockAmount;
	}

	public void setStockAmount(BigDecimal stockAmount) {
		this.stockAmount = stockAmount;
	}

	public BigDecimal getUnrealProfitAmount() {
		return unrealProfitAmount;
	}

	public void setUnrealProfitAmount(BigDecimal unrealProfitAmount) {
		this.unrealProfitAmount = unrealProfitAmount;
	}

	public BigDecimal getRealProfitAmount() {
		return realProfitAmount;
	}

	public void setRealProfitAmount(BigDecimal realProfitAmount) {
		this.realProfitAmount = realProfitAmount;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}
}
