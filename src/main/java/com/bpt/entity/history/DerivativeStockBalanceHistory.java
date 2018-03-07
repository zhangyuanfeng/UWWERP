package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.DerivativeStockBalance;

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_stock_balance_history")
public class DerivativeStockBalanceHistory implements BaseEntityHistory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@Column(name = "account_id")
	private Integer accountId;
	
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
	
	@Column(name = "derivative_stock_balance_id")
	private Integer stockBalanceId;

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

	public Integer getAccountId() {
		return accountId;
	}

	public void setAccountId(Integer accountId) {
		this.accountId = accountId;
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

	public Integer getStockBalanceId() {
		return stockBalanceId;
	}

	public void setStockBalanceId(Integer stockBalanceId) {
		this.stockBalanceId = stockBalanceId;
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
		DerivativeStockBalance stockBalance = (DerivativeStockBalance) obj;
		this.tradeDate = stockBalance.getTradeDate();
		if (stockBalance.getAccount() != null) {
			this.accountId = stockBalance.getAccount().getId();
		} else {
			this.accountId = null;
		}
		this.totalAmount = stockBalance.getTotalAmount();
		this.cashAmount = stockBalance.getCashAmount();
		this.stockAmount = stockBalance.getStockAmount();
		this.unrealProfitAmount = stockBalance.getUnrealProfitAmount();
		this.realProfitAmount = stockBalance.getRealProfitAmount();
		this.stockBalanceId = stockBalance.getId();
	}
}
