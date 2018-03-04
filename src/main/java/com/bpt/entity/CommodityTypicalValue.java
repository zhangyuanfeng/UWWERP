package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.listener.CommodityTypicalValueListener;
import com.bpt.listener.ContractresourceListener;

/**
 * The persistent class for the commodity_typical_value database table.
 * 
 */
@Entity
@EntityListeners({ CommodityTypicalValueListener.class })
@Table(name = "commodity_typical_value")
@NamedQuery(name = "CommodityTypicalValue.findAll", query = "SELECT c FROM CommodityTypicalValue c")
public class CommodityTypicalValue implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true)
	private Integer id;

	@Column(name = "standard_value")
	private String standardValue;

	@Column(name = "max_value")
	private String maxValue;

	@Column(name = "min_value")
	private String minValue;

	@Transient
	private Commodity commodity;

	@Column(name = "commodity_id")
	private Integer commodityId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "parameter_code_id")
	private PriceIndex priceComponent;

	public CommodityTypicalValue() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getStandardValue() {
		return this.standardValue;
	}

	public void setStandardValue(String standardValue) {
		this.standardValue = standardValue;
	}

	public Commodity getCommodity() {
		return this.commodity;
	}

	public void setCommodity(Commodity commodity) {
		if(commodity!=null){
			this.commodity = commodity;
			this.commodityId = commodity.getId();
		}else{
			this.commodity = null;
			this.commodityId = null;
		}
	}

	
	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public PriceIndex getPriceComponent() {
		return this.priceComponent;
	}

	public void setPriceComponent(PriceIndex priceComponent) {
		this.priceComponent = priceComponent;
	}

	public String getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public String getMinValue() {
		return minValue;
	}

	public void setMinValue(String minValue) {
		this.minValue = minValue;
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
		CommodityTypicalValue other = (CommodityTypicalValue) obj;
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
		CommodityTypicalValue other = (CommodityTypicalValue) obj;
		if (commodity == null) {
			if (other.commodity != null)
				return false;
		} else if (!commodity.equals(other.commodity))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (maxValue == null) {
			if (other.maxValue != null)
				return false;
		} else if (!maxValue.equals(other.maxValue))
			return false;
		if (minValue == null) {
			if (other.minValue != null)
				return false;
		} else if (!minValue.equals(other.minValue))
			return false;
		if (priceComponent == null) {
			if (other.priceComponent != null)
				return false;
		} else if (!priceComponent.equals(other.priceComponent))
			return false;
		if (standardValue == null) {
			if (other.standardValue != null)
				return false;
		} else if (!standardValue.equals(other.standardValue))
			return false;
		return true;
	}

}