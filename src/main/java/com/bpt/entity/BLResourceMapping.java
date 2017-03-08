package com.bpt.entity;

import java.io.Serializable;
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
import javax.persistence.OneToMany;
import javax.persistence.Table;


/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name="bl_resource_mapping")
@NamedQuery(name="BLResourceMapping.findAll", query="SELECT i FROM BLResourceMapping i")
public class BLResourceMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="resource_id")
	private Contractresource contractResource;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bl_id")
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
	
	
}