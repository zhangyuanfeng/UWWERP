package com.bpt.entity;

import java.io.Serializable;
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

import com.bpt.entity.Item;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "contractresource_price_amend")
@NamedQuery(name = "ContractResourcePriceAmend.findAll", query = "SELECT p FROM ContractResourcePriceAmend p")
public class ContractResourcePriceAmend implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_id")
	private ContractresourceAmend contractResourceAmend;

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

	// 用于临时存储增加的priceQp信息
	@Transient
	private List<ResourcePriceQpAmend> resourcePriceQpAmends = new ArrayList<ResourcePriceQpAmend>();

	public ContractResourcePriceAmend() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public ContractresourceAmend getContractResourceAmend() {
		return contractResourceAmend;
	}

	public void setContractResourceAmend(ContractresourceAmend contractResourceAmend) {
		this.contractResourceAmend = contractResourceAmend;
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

	public void addResourcePriceQpAmend(ResourcePriceQpAmend resourcePriceQpAmend) {
		this.resourcePriceQpAmends.add(resourcePriceQpAmend);
	}

	public void addResourcePriceQpAmend(List<ResourcePriceQpAmend> resourcePriceQpAmends) {
		for (ResourcePriceQpAmend qp : resourcePriceQpAmends) {
			this.resourcePriceQpAmends.add(qp);
		}
	}

	public List<ResourcePriceQpAmend> getResourcePriceQpAmends() {
		return resourcePriceQpAmends;
	}

	public void setResourcePriceQpAmends(List<ResourcePriceQpAmend> resourcePriceQpAmends) {
		this.resourcePriceQpAmends = resourcePriceQpAmends;
	}

	public void clearResourcePriceQpAmend() {
		this.resourcePriceQpAmends.clear();
	}

	@Override
	public int hashCode() {
		final int prime = 62;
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
		ContractResourcePriceAmend other = (ContractResourcePriceAmend) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractResourcePriceAmend other = (ContractResourcePriceAmend) obj;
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
		if (contractResourceAmend == null) {
			if (other.contractResourceAmend != null)
				return false;
		} else if (!contractResourceAmend.equals(other.contractResourceAmend))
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
		if (resourcePriceQpAmends == null) {
			if (other.resourcePriceQpAmends != null)
				return false;
		} else if (!resourcePriceQpAmends.equals(other.resourcePriceQpAmends))
			return false;
		if (uomType == null) {
			if (other.uomType != null)
				return false;
		} else if (!uomType.equals(other.uomType))
			return false;
		return true;
	}

}