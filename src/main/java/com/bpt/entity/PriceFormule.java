package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the price_formule database table.
 * 
 */
@Entity
@Table(name = "price_formule")
@NamedQuery(name = "PriceFormule.findAll", query = "SELECT p FROM PriceFormule p")
public class PriceFormule implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private String desc;

	@Column(name = "price_formule")
	private String priceFormule;

	public PriceFormule() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDesc() {
		return this.desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getPriceFormule() {
		return this.priceFormule;
	}

	public void setPriceFormule(String priceFormule) {
		this.priceFormule = priceFormule;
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
		PriceFormule other = (PriceFormule) obj;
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
		PriceFormule other = (PriceFormule) obj;
		if (desc == null) {
			if (other.desc != null)
				return false;
		} else if (!desc.equals(other.desc))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (priceFormule == null) {
			if (other.priceFormule != null)
				return false;
		} else if (!priceFormule.equals(other.priceFormule))
			return false;
		return true;
	}

}