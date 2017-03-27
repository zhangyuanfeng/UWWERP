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
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true)
	private Integer id;
	
	@Column(name="standard_value")
	private String standardValue;
	
	@Column(name="max_value")
	private String maxValue;
	
	@Column(name="min_value")
	private String minValue;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="commodity_id")
	private Commodity commodity;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="parameter_code_id")
	private PriceIndex priceComponent;

	public CommodityTypicalValue() {
	}



	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getStandardValue() {
		return this.standardValue;
	}

	public void setStandardValue(String standardValue) {
		this.standardValue = standardValue;
	}

	public Commodity getCommodity() {
		return this.commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}

	public PriceIndex getPriceComponent() {
		return this.priceComponent;
	}

	public void setPriceComponent(PriceIndex priceComponent) {
		this.priceComponent = priceComponent;
	}



	public String getMaxValue() {
		return maxValue;
	}



	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}



	public String getMinValue() {
		return minValue;
	}



	public void setMinValue(String minValue) {
		this.minValue = minValue;
	}

	
}