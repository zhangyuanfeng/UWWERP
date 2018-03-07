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

	@Column(name = "product_id")
	private Integer product;
	
	@Column(name = "position_type_id")
	private Integer positionTypeId;
	
	@Column(name = "trade_type_id")
	private Integer tradeTypeId;
	
	private Integer lot;
	
	private BigDecimal price;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@Column(name = "account_id")
	private Integer derivativeAccountId;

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

	public Integer getProduct() {
		return product;
	}

	public void setProduct(Integer product) {
		this.product = product;
	}

	public Integer getPositionTypeId() {
		return positionTypeId;
	}

	public void setPositionTypeId(Integer positionTypeId) {
		this.positionTypeId = positionTypeId;
	}

	public Integer getTradeTypeId() {
		return tradeTypeId;
	}

	public void setTradeTypeId(Integer tradeTypeId) {
		this.tradeTypeId = tradeTypeId;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public Integer getLot() {
		return lot;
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

	public Integer getDerivativeAccountId() {
		return derivativeAccountId;
	}

	public void setDerivativeAccountId(Integer derivativeAccountId) {
		this.derivativeAccountId = derivativeAccountId;
	}

	@Override
	public void paste(Object obj) {
		DerivativeTransaction derivativeTransaction = (DerivativeTransaction) obj;
		this.derivativeTransactionId = derivativeTransaction.getId();
		this.lot = derivativeTransaction.getLot();
		this.price = derivativeTransaction.getPrice();
		if (derivativeTransaction.getProduct() != null) {
			this.derivativeTransactionId = derivativeTransaction.getProduct().getId();
		} else {
			this.derivativeTransactionId = null;
		}
		if (derivativeTransaction.getPositionType() != null) {
			this.positionTypeId = derivativeTransaction.getPositionType().getId();
		} else {
			this.positionTypeId = null;
		}
		if (derivativeTransaction.getTradeType() != null) {
			this.tradeTypeId = derivativeTransaction.getTradeType().getId();
		} else {
			this.tradeTypeId = null;
		}
		this.lot = derivativeTransaction.getLot();
		this.price = derivativeTransaction.getPrice();
		this.tradeDate = derivativeTransaction.getTradeDate();
		if (derivativeTransaction.getDerivativeAccount() != null) {
			this.derivativeAccountId = derivativeTransaction.getDerivativeAccount().getId();
		} else {
			this.derivativeAccountId = null;
		}
		this.derivativeTransactionId = derivativeTransaction.getId();
	}

}