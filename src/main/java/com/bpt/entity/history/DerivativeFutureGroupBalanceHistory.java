package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.DerivativeFutureGroupBalance;

@Entity
@Table(name = "derivative_future_group_balance_history")
public class DerivativeFutureGroupBalanceHistory implements BaseEntityHistory{
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@JoinColumn(name = "future_group")
	private Integer futureGroupId;
	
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

	@Column(name = "derivative_future_group_balance_id")
	private Integer futureGroupBalanceId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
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

	public Integer getFutureGroupBalanceId() {
		return futureGroupBalanceId;
	}

	public void setFutureGroupBalanceId(Integer futureGroupBalanceId) {
		this.futureGroupBalanceId = futureGroupBalanceId;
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

	public Integer getFutureGroupId() {
		return futureGroupId;
	}

	public void setFutureGroupId(Integer futureGroupId) {
		this.futureGroupId = futureGroupId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	@Override
	public void paste(Object obj) {
		DerivativeFutureGroupBalance futureGroupBalance = (DerivativeFutureGroupBalance) obj;
		this.tradeDate = futureGroupBalance.getTradeDate();
		if (futureGroupBalance.getFutureGroup() != null)
			this.futureGroupBalanceId = futureGroupBalance.getFutureGroup().getId().intValue();
		else
			this.futureGroupBalanceId = null;
		this.totalGrossProfit = futureGroupBalance.getTodayGrossProfit();
		this.totalCost = futureGroupBalance.getTodaycost();
		this.totalNetProfit = futureGroupBalance.getTotalNetProfit();
		this.todayGrossProfit = futureGroupBalance.getTodayGrossProfit();
		this.todaycost = futureGroupBalance.getTodaycost();
		this.futureGroupBalanceId = futureGroupBalance.getId();
	}
}
