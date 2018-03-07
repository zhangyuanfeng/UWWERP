package com.bpt.entity;

import java.io.Serializable;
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

/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name = "bl_mapping")
@NamedQuery(name = "BLMapping.findAll", query = "SELECT i FROM BLMapping i")
public class BLMapping implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "c_bl_id")
	private Ladingbill childBL;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "p_bl_id")
	private Ladingbill parentBL;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Ladingbill getChildBL() {
		return childBL;
	}

	public void setChildBL(Ladingbill childBL) {
		this.childBL = childBL;
	}

	public Ladingbill getParentBL() {
		return parentBL;
	}

	public void setParentBL(Ladingbill parentBL) {
		this.parentBL = parentBL;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((childBL == null) ? 0 : childBL.hashCode());
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((parentBL == null) ? 0 : parentBL.hashCode());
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
		BLMapping other = (BLMapping) obj;
		if (childBL == null) {
			if (other.childBL != null)
				return false;
		} else if (!childBL.equals(other.childBL))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (parentBL == null) {
			if (other.parentBL != null)
				return false;
		} else if (!parentBL.equals(other.parentBL))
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
		BLMapping other = (BLMapping) obj;
		if (childBL == null) {
			if (other.childBL != null)
				return false;
		} else if (!childBL.equals(other.childBL))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (parentBL == null) {
			if (other.parentBL != null)
				return false;
		} else if (!parentBL.equals(other.parentBL))
			return false;
		return true;
	}

}