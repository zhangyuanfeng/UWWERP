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
import com.bpt.entity.DerivativeBalance;

@Entity
@Table(name = "derivative_account_profit_history")
public class DerivativeBalanceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;

	@Column(name = "account_id")
	private Integer derivativeAccountId;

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
	
	@Column(name = "derivative_balance_id")
	private Integer derivativeBalanceId;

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

	public Integer getDerivativeAccountId() {
		return derivativeAccountId;
	}

	public void setDerivativeAccountId(Integer derivativeAccountId) {
		this.derivativeAccountId = derivativeAccountId;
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

	public Integer getDerivativeBalanceId() {
		return derivativeBalanceId;
	}

	public void setDerivativeBalanceId(Integer derivativeBalanceId) {
		this.derivativeBalanceId = derivativeBalanceId;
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
		DerivativeBalance derivativeBalance = (DerivativeBalance) obj;
		this.tradeDate = derivativeBalance.getTradeDate();
		if (derivativeBalance.getDerivativeAccount() != null) {
			this.derivativeAccountId = derivativeBalance.getDerivativeAccount().getId();
		} else {
			this.derivativeAccountId = null;
		}
		this.balanceAmount = derivativeBalance.getBalanceAmount();
		this.realizedAmount = derivativeBalance.getRealizedAmount();
		this.unrealizedAmount = derivativeBalance.getUnrealizedAmount();
		this.depositAmount = derivativeBalance.getDepositAmount();
		this.tradeCost = derivativeBalance.getTradeCost();
		this.derivativeBalanceId = derivativeBalance.getId();
	}
}
