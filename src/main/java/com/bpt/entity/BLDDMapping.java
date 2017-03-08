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
@Table(name="bl_disport_mapping")
@NamedQuery(name="BLDDMapping.findAll", query="SELECT i FROM BLDDMapping i")
public class BLDDMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bl_id")
	private Ladingbill bl;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="dd_id")
	private DisportDeclaration disportDeclaration;
	
	private Double amount;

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

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}



}