package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name="price_component_detail")
@NamedQuery(name="PriceComponentDetail.findAll", query="SELECT p FROM PriceComponentDetail p")
public class PriceComponentDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name="component_detail")
	private String componentDetail;

	@Column(name="component_name")
	private String componentName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="component_type")
	private Item componentType;
	
	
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
}