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
import com.bpt.entity.DerivativeTransaction;

/**
 * The persistent class for the derivative_transaction database table.
 * 
 */
@Entity
@Table(name = "derivative_transaction_history")
public class DerivativeTransactionHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "clearing_fee")
	private BigDecimal clearingFee;

	private BigDecimal commission;

	private Integer lot;

	@Column(name = "position_type")
	private String positionType;

	private BigDecimal price;

	@Column(name = "product_id")
	private Integer productId;

	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;

	@Column(name = "trade_type_id")
	private Integer tradeTypeId;

	@Column(name = "broker_id")
	private Integer companyId;

	@Column(name = "account_id")
	private Integer accountId;

	@Column(name = "derivative_transaction_id")
	private Integer derivativeTransactionId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public DerivativeTransactionHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getClearingFee() {
		return clearingFee;
	}

	public void setClearingFee(BigDecimal clearingFee) {
		this.clearingFee = clearingFee;
	}

	public BigDecimal getCommission() {
		return commission;
	}

	public void setCommission(BigDecimal commission) {
		this.commission = commission;
	}

	public int getLot() {
		return lot;
	}

	public void setLot(int lot) {
		this.lot = lot;
	}

	public String getPositionType() {
		return positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType = positionType;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getProductId() {
		return productId;
	}

	public void setProductId(Integer productId) {
		this.productId = productId;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public Integer getTradeTypeId() {
		return tradeTypeId;
	}

	public void setTradeTypeId(Integer tradeTypeId) {
		this.tradeTypeId = tradeTypeId;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public Integer getAccountId() {
		return accountId;
	}

	public void setAccountId(Integer accountId) {
		this.accountId = accountId;
	}

	public Integer getDerivativeTransactionId() {
		return derivativeTransactionId;
	}

	public void setDerivativeTransactionId(Integer derivativeTransactionId) {
		this.derivativeTransactionId = derivativeTransactionId;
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

	public void setLot(Integer lot) {
		this.lot = lot;
	}

	@Override
	public void paste(Object obj) {
		DerivativeTransaction derivativeTransaction = (DerivativeTransaction) obj;
		this.derivativeTransactionId = derivativeTransaction.getId();
		this.clearingFee = derivativeTransaction.getClearingFee();
		this.commission = derivativeTransaction.getCommission();
		this.lot = derivativeTransaction.getLot();
		this.positionType = derivativeTransaction.getPositionType().getName();
		this.price = derivativeTransaction.getPrice();
		if (derivativeTransaction.getProduct() != null) {
			this.productId = derivativeTransaction.getProduct().getId();
		} else {
			this.productId = null;
		}
		this.tradeDate = derivativeTransaction.getTradeDate();
		if (derivativeTransaction.getTradeType() != null) {
			this.tradeTypeId = derivativeTransaction.getTradeType().getId();
		} else {
			this.tradeTypeId = null;
		}
		if (derivativeTransaction.getCompany() != null) {
			this.companyId = derivativeTransaction.getCompany().getId();
		} else {
			this.companyId = null;
		}
		if (derivativeTransaction.getAccount() != null) {
			this.accountId = derivativeTransaction.getAccount().getId();
		} else {
			this.accountId = null;
		}
	}

}