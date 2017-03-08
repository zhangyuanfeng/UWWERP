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
@Table(name="bl_mapping")
@NamedQuery(name="BLMapping.findAll", query="SELECT i FROM BLMapping i")
public class BLMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="c_bl_id")
	private Ladingbill childBL;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="p_bl_id")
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

}