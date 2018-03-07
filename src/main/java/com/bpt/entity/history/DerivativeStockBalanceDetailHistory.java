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
import com.bpt.entity.DerivativeStockBalanceDetail;

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_stock_balance_detail_history")
public class DerivativeStockBalanceDetailHistory implements BaseEntityHistory {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@Column(name = "account_id")
	private Integer accountId;
	
	@Column(name = "product_id")
	private Integer productId;
	
	private Integer lot;
	
	@Column(name = "profit_amount")
	private BigDecimal profitAmount;
	
	@Column(name = "profit_percent")
	private BigDecimal profitPercent;
	
	@Column(name = "market_amount")
	private BigDecimal marketAmount;
	
	@Column(name = "market_price")
	private BigDecimal marketPrice;
	
	@Column(name = "cost_price")
	private BigDecimal costPrice;
	
	@Column(name = "derivative_stock_balance_detail_id")
	private Integer stockBalanceDetailId;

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

	public Integer getProductId() {
		return productId;
	}

	public void setProductId(Integer productId) {
		this.productId = productId;
	}

	public Integer getLot() {
		return lot;
	}

	public void setLot(Integer lot) {
		this.lot = lot;
	}

	public BigDecimal getProfitAmount() {
		return profitAmount;
	}

	public void setProfitAmount(BigDecimal profitAmount) {
		this.profitAmount = profitAmount;
	}

	public BigDecimal getProfitPercent() {
		return profitPercent;
	}

	public void setProfitPercent(BigDecimal profitPercent) {
		this.profitPercent = profitPercent;
	}

	public BigDecimal getMarketAmount() {
		return marketAmount;
	}

	public void setMarketAmount(BigDecimal marketAmount) {
		this.marketAmount = marketAmount;
	}

	public BigDecimal getMarketPrice() {
		return marketPrice;
	}

	public void setMarketPrice(BigDecimal marketPrice) {
		this.marketPrice = marketPrice;
	}

	public BigDecimal getCostPrice() {
		return costPrice;
	}

	public void setCostPrice(BigDecimal costPrice) {
		this.costPrice = costPrice;
	}

	public Integer getStockBalanceDetailId() {
		return stockBalanceDetailId;
	}

	public void setStockBalanceDetailId(Integer stockBalanceDetailId) {
		this.stockBalanceDetailId = stockBalanceDetailId;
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
		DerivativeStockBalanceDetail stockBalanceDetail = (DerivativeStockBalanceDetail) obj;
		this.tradeDate = stockBalanceDetail.getTradeDate();
		if (stockBalanceDetail.getAccount() != null) {
			this.accountId = stockBalanceDetail.getAccount().getId();
		} else {
			this.accountId = null;
		}
		if (stockBalanceDetail.getProduct() != null) {
			this.productId = stockBalanceDetail.getProduct().getId();
		} else {
			this.productId = null;
		}
		this.lot = stockBalanceDetail.getLot();
		this.profitAmount = stockBalanceDetail.getProfitAmount();
		this.profitPercent = stockBalanceDetail.getProfitPercent();
		this.marketAmount = stockBalanceDetail.getMarketAmount();
		this.marketPrice = stockBalanceDetail.getMarketPrice();
		this.costPrice = stockBalanceDetail.getCostPrice();
		this.stockBalanceDetailId = stockBalanceDetail.getId();
	}
}
