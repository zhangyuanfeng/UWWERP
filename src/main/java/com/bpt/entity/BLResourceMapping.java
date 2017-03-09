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

/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name = "bl_resource_mapping")
@NamedQuery(name = "BLResourceMapping.findAll", query = "SELECT i FROM BLResourceMapping i")
public class BLResourceMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource contractResource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_id")
	private Ladingbill bl;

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

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((bl == null) ? 0 : bl.hashCode());
		result = prime * result + ((contractResource == null) ? 0 : contractResource.hashCode());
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
		BLResourceMapping other = (BLResourceMapping) obj;
		if (bl == null) {
			if (other.bl != null)
				return false;
		} else if (!bl.equals(other.bl))
			return false;
		if (contractResource == null) {
			if (other.contractResource != null)
				return false;
		} else if (!contractResource.equals(other.contractResource))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}