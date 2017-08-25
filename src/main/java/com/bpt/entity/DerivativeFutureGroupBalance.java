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

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_future_group_balance")
@NamedQuery(name = "DerivativeFutureGroupBalance.findAll", query = "SELECT d FROM DerivativeFutureGroupBalance d")
public class DerivativeFutureGroupBalance implements Serializable {
	private static final long serialVersionUID = 1L;

	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "future_group")
	private DerivativeProduct product;
	
	@Column(name = "total_gross_profit")
	private BigDecimal totalGrossProfit;
	
	@Column(name = "total_cost")
	private BigDecimal totalCost;
	
	@Column(name = "total_net_profit")
	private BigDecimal totalNetProfit;
	
	@Column(name = "today_gross_profit")
	private BigDecimal todayGrossProfit;
	
	@Column(name = "today_cost")
	private BigDecimal todaycost;
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public DerivativeProduct getProduct() {
		return product;
	}

	public void setProduct(DerivativeProduct product) {
		this.product = product;
	}

	public BigDecimal getTotalGrossProfit() {
		return totalGrossProfit;
	}

	public void setTotalGrossProfit(BigDecimal totalGrossProfit) {
		this.totalGrossProfit = totalGrossProfit;
	}

	public BigDecimal getTotalCost() {
		return totalCost;
	}

	public void setTotalCost(BigDecimal totalCost) {
		this.totalCost = totalCost;
	}

	public BigDecimal getTotalNetProfit() {
		return totalNetProfit;
	}

	public void setTotalNetProfit(BigDecimal totalNetProfit) {
		this.totalNetProfit = totalNetProfit;
	}

	public BigDecimal getTodayGrossProfit() {
		return todayGrossProfit;
	}

	public void setTodayGrossProfit(BigDecimal todayGrossProfit) {
		this.todayGrossProfit = todayGrossProfit;
	}

	public BigDecimal getTodaycost() {
		return todaycost;
	}

	public void setTodaycost(BigDecimal todaycost) {
		this.todaycost = todaycost;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
}
