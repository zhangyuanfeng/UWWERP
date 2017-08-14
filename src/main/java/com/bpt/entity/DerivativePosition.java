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

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the derivative_position database table.
 *
 */
@Entity
@Table(name = "derivative_position")
@NamedQuery(name = "DerivativePosition.findAll", query = "SELECT d FROM DerivativePosition d")
public class DerivativePosition implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Integer lot;

	private BigDecimal margin;

	@Column(name = "position_type")
	private String positionType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product_id")
	private DerivativeProduct product;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "trade_date")
	private Date tradeDate;

	private int volume;

	// bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "account_id")
	private DerivativeAccount derivativeAccount;

	public DerivativePosition() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getLot() {
		return this.lot;
	}

	public void setLot(int lot) {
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

	public DerivativeProduct getProduct() {
		return product;
	}

	public void setProduct(DerivativeProduct product) {
		this.product = product;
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

	public DerivativeAccount getDerivativeAccount() {
		return this.derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativePosition other = (DerivativePosition) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativePosition other = (DerivativePosition) obj;
		if (derivativeAccount == null) {
			if (other.derivativeAccount != null)
				return false;
		} else if (!derivativeAccount.equals(other.derivativeAccount))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (lot == null) {
			if (other.lot != null)
				return false;
		} else if (!lot.equals(other.lot))
			return false;
		if (margin.compareTo(other.margin)!=0)
			return false;
		if (positionType == null) {
			if (other.positionType != null)
				return false;
		} else if (!positionType.equals(other.positionType))
			return false;
		if (tradeDate == null) {
			if (other.tradeDate != null)
				return false;
		} else if (!tradeDate.equals(other.tradeDate))
			return false;
		if (volume != other.volume)
			return false;
		return true;
	}

}