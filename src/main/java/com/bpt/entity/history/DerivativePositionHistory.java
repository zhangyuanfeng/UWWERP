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
import com.bpt.entity.DerivativePosition;

/**
 * The persistent class for the derivative_position database table.
 * 
 */
@Entity
@Table(name = "derivative_position_history")
public class DerivativePositionHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Integer lot;

	private BigDecimal margin;

	@Column(name = "position_type")
	private String positionType;

	@Column(name = "product_id")
	private Integer productId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "trade_date")
	private Date tradeDate;

	private Integer volume;

	@Column(name = "account_id")
	private Integer derivativeAccountId;

	@Column(name = "derivative_position_id")
	private Integer derivativePositionId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public DerivativePositionHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getLot() {
		return this.lot;
	}

	public void setLot(Integer lot) {
		this.lot = lot;
	}

	public BigDecimal getMargin() {
		return this.margin;
	}

	public void setMargin(BigDecimal margin) {
		this.margin = margin;
	}

	public String getPositionType() {
		return this.positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType = positionType;
	}

	public Integer getProductId() {
		return this.productId;
	}

	public void setProductId(Integer productId) {
		this.productId = productId;
	}

	public Date getTradeDate() {
		return this.tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public int getVolume() {
		return this.volume;
	}

	public void setVolume(int volume) {
		this.volume = volume;
	}

	public Integer getDerivativeAccountId() {
		return derivativeAccountId;
	}

	public void setDerivativeAccountId(Integer derivativeAccountId) {
		this.derivativeAccountId = derivativeAccountId;
	}

	public Integer getDerivativePositionId() {
		return derivativePositionId;
	}

	public void setDerivativePositionId(Integer derivativePositionId) {
		this.derivativePositionId = derivativePositionId;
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

	public void setVolume(Integer volume) {
		this.volume = volume;
	}

	@Override
	public void paste(Object obj) {
		DerivativePosition derivativePosition = (DerivativePosition) obj;
		this.derivativePositionId = derivativePosition.getId();
		if (derivativePosition.getAccount() != null) {
			this.derivativeAccountId = derivativePosition.getAccount().getId();
		} else {
			this.derivativeAccountId = null;
		}
		this.lot = derivativePosition.getLot();
		this.margin = derivativePosition.getMargin();
		if(derivativePosition.getPositionType()!=null)
			this.positionType = derivativePosition.getPositionType().toString();
		this.productId = derivativePosition.getProduct().getId();
		this.tradeDate = derivativePosition.getTradeDate();
		this.volume = derivativePosition.getVolume();
	}

}