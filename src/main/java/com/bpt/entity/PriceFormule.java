package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the price_formule database table.
 * 
 */
@Entity
@Table(name="price_formule")
@NamedQuery(name="PriceFormule.findAll", query="SELECT p FROM PriceFormule p")
public class PriceFormule implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	private String desc;

	@Column(name="price_formule")
	private String priceFormule;

	//bi-directional many-to-one association to Commodity
	@ManyToOne(fetch=FetchType.LAZY)
	private Commodity commodity;

	public PriceFormule() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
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

	public Commodity getCommodity() {
		return this.commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}

}