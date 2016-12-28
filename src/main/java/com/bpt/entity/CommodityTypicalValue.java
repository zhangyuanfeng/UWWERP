package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the commodity_typical_value database table.
 * 
 */
@Entity
@Table(name="commodity_typical_value")
@NamedQuery(name="CommodityTypicalValue.findAll", query="SELECT c FROM CommodityTypicalValue c")
public class CommodityTypicalValue implements Serializable {
	private static final long serialVersionUID = 1L;
	private Integer id;
	private Double standardValue;
	private Commodity commodity;
	private PriceComponent priceComponent;

	public CommodityTypicalValue() {
	}


	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true, nullable=false)
	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}


	@Column(name="standard_value")
	public Double getStandardValue() {
		return this.standardValue;
	}

	public void setStandardValue(Double standardValue) {
		this.standardValue = standardValue;
	}


	//bi-directional many-to-one association to Commodity
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="commodity_id")
	public Commodity getCommodity() {
		return this.commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}


	//bi-directional many-to-one association to PriceComponent
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="parameter_code_id")
	public PriceComponent getPriceComponent() {
		return this.priceComponent;
	}

	public void setPriceComponent(PriceComponent priceComponent) {
		this.priceComponent = priceComponent;
	}

}