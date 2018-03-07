package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the price_component database table.
 *
 */
@Entity
@Table(name = "contractresource_price")
@NamedQuery(name = "ContractResourcePrice.findAll", query = "SELECT p FROM ContractResourcePrice p")
public class ContractResourcePrice implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_id")
	private Contractresource contractResource;

	@Column(name = "component_detail")
	private String componentDetail;

	@Column(name = "component_name")
	private String componentName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_type")
	private Item priceType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "uom_type")
	private Item uomType;

	@Column(name = "value_precision")
	private Integer precision;

	@Column(name = "is_floor_price")
	private Boolean isFloorPrice;

	@Transient
	private BigDecimal value;

	@Transient
	private BigDecimal totalValue;

	// 用于临时存储增加的priceQp信息
	@Transient
	private List<ResourcePriceQp> resourcePriceQps = new ArrayList<ResourcePriceQp>();

	@Transient
	private String calculateExpress;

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

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public BigDecimal getTotalValue() {
		return totalValue;
	}

	public void setTotalValue(BigDecimal totalValue) {
		this.totalValue = totalValue;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contractresource getContractResource() {
		return contractResource;
	}

	public void setContractResource(Contractresource contractResource) {
		this.contractResource = contractResource;
	}

	public String getComponentDetail() {
		return componentDetail;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Item getPriceType() {
		return priceType;
	}

	public void setPriceType(Item priceType) {
		this.priceType = priceType;
	}

	public Item getUomType() {
		return uomType;
	}

	public void setUomType(Item uomType) {
		this.uomType = uomType;
	}

	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public Boolean getIsFloorPrice() {
		return isFloorPrice;
	}

	public void setIsFloorPrice(Boolean isFloorPrice) {
		this.isFloorPrice = isFloorPrice;
	}

	public void addResourcePriceQp(ResourcePriceQp resourcePriceQp) {
		this.resourcePriceQps.add(resourcePriceQp);
	}

	public void addResourcePriceQp(List<ResourcePriceQp> resourcePriceQps) {
		for (ResourcePriceQp qp : resourcePriceQps) {
			this.resourcePriceQps.add(qp);
		}
	}

	public List<ResourcePriceQp> getResourcePriceQps() {
		return this.resourcePriceQps;
	}

	public void setResourcePriceQps(List<ResourcePriceQp> resourcePriceQps) {
		this.resourcePriceQps = resourcePriceQps;
	}

	public void clearResourcePriceQp() {
		this.resourcePriceQps.clear();
	}

	/*
	 * @Override public int hashCode() { final int prime = 62; int result = 1;
	 * result = prime * result + ((id == null) ? 0 : id.hashCode()); return result;
	 * }
	 */

	/*
	 * @Override public boolean equals(Object obj) { if (this == obj) return true;
	 * if (obj == null) return false; if (getClass() != obj.getClass()) return
	 * false; ContractResourcePrice other = (ContractResourcePrice) obj; if (id ==
	 * null) { if (other.id != null) return false; } else if (!id.equals(other.id))
	 * return false; return true; }
	 */

	public String getCalculateExpress() {
		return calculateExpress;
	}

	public void setCalculateExpress(String calculateExpress) {
		this.calculateExpress = calculateExpress;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractResourcePrice other = (ContractResourcePrice) obj;
		if (componentDetail == null) {
			if (other.componentDetail != null)
				return false;
		} else if (!componentDetail.equals(other.componentDetail))
			return false;
		if (componentName == null) {
			if (other.componentName != null)
				return false;
		} else if (!componentName.equals(other.componentName))
			return false;
		if (contractResource == null) {
			if (other.contractResource != null)
				return false;
		} else if (!contractResource.equals(other.contractResource))
			return false;
		if (isFloorPrice == null) {
			if (other.isFloorPrice != null)
				return false;
		} else if (!isFloorPrice.equals(other.isFloorPrice))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (precision == null) {
			if (other.precision != null)
				return false;
		} else if (!precision.equals(other.precision))
			return false;
		if (priceType == null) {
			if (other.priceType != null)
				return false;
		} else if (!priceType.equals(other.priceType))
			return false;
		if (resourcePriceQps == null) {
			if (other.resourcePriceQps != null)
				return false;
		} else if (!resourcePriceQps.equals(other.resourcePriceQps))
			return false;
		if (uomType == null) {
			if (other.uomType != null)
				return false;
		} else if (!uomType.equals(other.uomType))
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