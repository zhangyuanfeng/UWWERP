package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the derivative_product database table.
 *
 */
@Entity
@Table(name = "derivative_product")
@NamedQuery(name = "DerivativeProduct.findAll", query = "SELECT d FROM DerivativeProduct d")
public class DerivativeProduct implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Column(name = "commision_rate")
	private BigDecimal commisionRate;

	@Column(name = "commission_type")
	private String commissionType;

	@Column(name = "currency_id")
	private int currencyId;

	@Column(name = "exchange_id")
	private int exchangeId;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "lot_volume")
	private Integer lotVolume;

	@Column(name = "margin_rate")
	private BigDecimal marginRate;

	@Column(name = "product_code")
	private String productCode;

	@Column(name = "product_name")
	private String productName;

	@Column(name = "product_type_id")
	private Integer productTypeId;
	
	@Column(name = "future_group")
	private Integer futureGroup;

	public DerivativeProduct() {
	}

	public BigDecimal getCommisionRate() {
		return this.commisionRate;
	}

	public void setCommisionRate(BigDecimal commisionRate) {
		this.commisionRate = commisionRate;
	}

	public String getCommissionType() {
		return this.commissionType;
	}

	public void setCommissionType(String commissionType) {
		this.commissionType = commissionType;
	}

	public int getCurrencyId() {
		return this.currencyId;
	}

	public void setCurrencyId(int currencyId) {
		this.currencyId = currencyId;
	}

	public int getExchangeId() {
		return this.exchangeId;
	}

	public void setExchangeId(int exchangeId) {
		this.exchangeId = exchangeId;
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getLotVolume() {
		return this.lotVolume;
	}

	public void setLotVolume(int lotVolume) {
		this.lotVolume = lotVolume;
	}

	public BigDecimal getMarginRate() {
		return this.marginRate;
	}

	public void setMarginRate(BigDecimal marginRate) {
		this.marginRate = marginRate;
	}

	public String getProductCode() {
		return this.productCode;
	}

	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}

	public String getProductName() {
		return this.productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Integer getProductTypeId() {
		return this.productTypeId;
	}

	public void setProductTypeId(Integer productTypeId) {
		this.productTypeId = productTypeId;
	}

	public Integer getFutureGroup() {
		return futureGroup;
	}

	public void setFutureGroup(Integer futureGroup) {
		this.futureGroup = futureGroup;
	}

	public void setLotVolume(Integer lotVolume) {
		this.lotVolume = lotVolume;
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
		DerivativeProduct other = (DerivativeProduct) obj;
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
		DerivativeProduct other = (DerivativeProduct) obj;
		if (commisionRate.compareTo(other.commisionRate)!=0)
			return false;
		if (commissionType == null) {
			if (other.commissionType != null)
				return false;
		} else if (!commissionType.equals(other.commissionType))
			return false;
		if (currencyId != other.currencyId)
			return false;
		if (exchangeId != other.exchangeId)
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (lotVolume == null) {
			if (other.lotVolume != null)
				return false;
		} else if (!lotVolume.equals(other.lotVolume))
			return false;
		if (marginRate.compareTo(other.marginRate)!=0)
			return false;
		if (productCode == null) {
			if (other.productCode != null)
				return false;
		} else if (!productCode.equals(other.productCode))
			return false;
		if (productName == null) {
			if (other.productName != null)
				return false;
		} else if (!productName.equals(other.productName))
			return false;
		if (productTypeId != other.productTypeId)
			return false;
		return true;
	}

}