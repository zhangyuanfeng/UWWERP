package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "price_component_detail")
@NamedQuery(name = "PriceComponentDetail.findAll", query = "SELECT p FROM PriceComponentDetail p")
public class PriceComponentDetail implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "component_detail")
	private String componentDetail;

	@Column(name = "component_name")
	private String componentName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "component_type")
	private Item componentType;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "uom_id")
	private Item uom;
	
	@Column(name = "precision_value")
	private Integer precisionValue;
	
	@Column(name = "main_component")
	private Integer mainComponent;

	public PriceComponentDetail() {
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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getComponentType() {
		return componentType;
	}

	public void setComponentType(Item componentType) {
		this.componentType = componentType;
	}

	public Item getUom() {
		return uom;
	}

	public void setUom(Item uom) {
		this.uom = uom;
	}

	public Integer getPrecisionValue() {
		return precisionValue;
	}

	public void setPrecisionValue(Integer precisionValue) {
		this.precisionValue = precisionValue;
	}

	public Integer getMainComponent() {
		return mainComponent;
	}

	public void setMainComponent(Integer mainComponent) {
		this.mainComponent = mainComponent;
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
		PriceComponentDetail other = (PriceComponentDetail) obj;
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
		PriceComponentDetail other = (PriceComponentDetail) obj;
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
		if (componentType == null) {
			if (other.componentType != null)
				return false;
		} else if (!componentType.equals(other.componentType))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}