package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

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

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.PriceIndex;

@Entity
@Table(name = "contract_cost_price_detail")
@NamedQuery(name = "ContractCostPriceDetail.findAll", query = "SELECT c FROM ContractCostPriceDetail c")
public class ContractCostPriceDetail implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_price_id")
	private ContractResourcePrice resourcePrice;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_index_id")
	private PriceIndex priceIndex;

	@Column(name = "price_index_value")
	private BigDecimal priceIndexValue;

	@Column(name = "price_index_cal_value")
	private BigDecimal priceIndexCalValue;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public ContractResourcePrice getResourcePrice() {
		return resourcePrice;
	}

	public void setResourcePrice(ContractResourcePrice resourcePrice) {
		this.resourcePrice = resourcePrice;
	}

	public PriceIndex getPriceIndex() {
		return priceIndex;
	}

	public void setPriceIndex(PriceIndex priceIndex) {
		this.priceIndex = priceIndex;
	}

	public BigDecimal getPriceIndexValue() {
		return priceIndexValue;
	}

	public void setPriceIndexValue(BigDecimal priceIndexValue) {
		this.priceIndexValue = priceIndexValue;
	}

	public BigDecimal getPriceIndexCalValue() {
		return priceIndexCalValue;
	}

	public void setPriceIndexCalValue(BigDecimal priceIndexCalValue) {
		this.priceIndexCalValue = priceIndexCalValue;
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
		ContractCostPriceDetail other = (ContractCostPriceDetail) obj;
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
		ContractCostPriceDetail other = (ContractCostPriceDetail) obj;
		if (resourcePrice == null) {
			if (other.resourcePrice != null)
				return false;
		} else if (!resourcePrice.equals(other.resourcePrice))
			return false;
		if (priceIndex == null) {
			if (other.priceIndex != null)
				return false;
		} else if (!priceIndex.equals(other.priceIndex))
			return false;
		if (databaseId == null) {
			if (other.databaseId != null)
				return false;
		} else if (!databaseId.equals(other.databaseId))
			return false;
		if (databaseName == null) {
			if (other.databaseName != null)
				return false;
		} else if (!databaseName.equals(other.databaseName))
			return false;
		return true;
	}
}
