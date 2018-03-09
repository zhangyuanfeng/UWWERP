package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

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
@Table(name = "bl_disport_mapping")
@NamedQuery(name = "BLDDMapping.findAll", query = "SELECT i FROM BLDDMapping i")
public class BLDDMapping implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_id")
	private Ladingbill bl;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dd_id")
	private DisportDeclaration disportDeclaration;

	private BigDecimal amount;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}

	public DisportDeclaration getDisportDeclaration() {
		return disportDeclaration;
	}

	public void setDisportDeclaration(DisportDeclaration disportDeclaration) {
		this.disportDeclaration = disportDeclaration;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	@Override
	public int hashCode() {
		final int prime = 41;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((bl == null) ? 0 : bl.hashCode());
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
		BLDDMapping other = (BLDDMapping) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (bl == null) {
			if (other.bl != null)
				return false;
		} else if (!bl.equals(other.bl))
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
		BLDDMapping other = (BLDDMapping) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (bl == null) {
			if (other.bl != null)
				return false;
		} else if (!bl.equals(other.bl))
			return false;
		if (disportDeclaration == null) {
			if (other.disportDeclaration != null)
				return false;
		} else if (!disportDeclaration.equals(other.disportDeclaration))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}