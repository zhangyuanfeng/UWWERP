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
import com.bpt.entity.DerivativeAccountProfit;

/**
 * The persistent class for the derivative_account_profit database table.
 * 
 */
@Entity
@Table(name = "derivative_account_profit_history")
public class DerivativeAccountProfitHistory implements BaseEntityHistory {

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

	@Column(name = "account_id")
	private Integer derivativeAccountId;

	@Column(name = "derivative_account_profit_id")
	private Integer derivativeAccountProfitId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public DerivativeAccountProfitHistory() {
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

	public Integer getDerivativeAccountId() {
		return derivativeAccountId;
	}

	public void setDerivativeAccountId(Integer derivativeAccountId) {
		this.derivativeAccountId = derivativeAccountId;
	}

	public Integer getDerivativeAccountProfitId() {
		return derivativeAccountProfitId;
	}

	public void setDerivativeAccountProfitId(Integer derivativeAccountProfitId) {
		this.derivativeAccountProfitId = derivativeAccountProfitId;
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
		DerivativeAccountProfit derivativeAccountProfit = (DerivativeAccountProfit) obj;
		this.derivativeAccountProfitId = derivativeAccountProfit.getId();
		if (derivativeAccountProfit.getDerivativeAccount() != null) {
			this.derivativeAccountId = derivativeAccountProfit.getDerivativeAccount().getId();
		} else {
			this.derivativeAccountId = null;
		}
		this.initalAmount = derivativeAccountProfit.getInitalAmount();
		this.initalDate = derivativeAccountProfit.getInitalDate();
		this.realizedProfit = derivativeAccountProfit.getRealizedProfit();
		this.tradeDate = derivativeAccountProfit.getTradeDate();
		this.unrealiedProfit = derivativeAccountProfit.getUnrealiedProfit();
	}

}