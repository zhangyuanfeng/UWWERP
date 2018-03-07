package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.entity.PriceIndex;

/**
 * The persistent class for the price_component_index database table.
 * 
 */
@Entity
@Table(name = "price_component_index")
@NamedQuery(name = "PriceComponentIndex.findAll", query = "SELECT p FROM PriceComponentIndex p")
public class PriceComponentIndex implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_component_id")
	private PriceComponentDetail priceComponent;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_index_id")
	private PriceIndex priceIndex;
	
	@Column(name = "precision_value")
	private Integer precisionValue;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public PriceComponentDetail getPriceComponent() {
		return priceComponent;
	}

	public void setPriceComponent(PriceComponentDetail priceComponent) {
		this.priceComponent = priceComponent;
	}

	public PriceIndex getPriceIndex() {
		return priceIndex;
	}

	public void setPriceIndex(PriceIndex priceIndex) {
		this.priceIndex = priceIndex;
	}

	public Integer getPrecisionValue() {
		return precisionValue;
	}

	public void setPrecisionValue(Integer precisionValue) {
		this.precisionValue = precisionValue;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((precisionValue == null) ? 0 : precisionValue.hashCode());
		result = prime * result + ((priceComponent == null) ? 0 : priceComponent.hashCode());
		result = prime * result + ((priceIndex == null) ? 0 : priceIndex.hashCode());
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
		PriceComponentIndex other = (PriceComponentIndex) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (precisionValue == null) {
			if (other.precisionValue != null)
				return false;
		} else if (!precisionValue.equals(other.precisionValue))
			return false;
		if (priceComponent == null) {
			if (other.priceComponent != null)
				return false;
		} else if (!priceComponent.equals(other.priceComponent))
			return false;
		if (priceIndex == null) {
			if (other.priceIndex != null)
				return false;
		} else if (!priceIndex.equals(other.priceIndex))
			return false;
		return true;
	}

	
	
}