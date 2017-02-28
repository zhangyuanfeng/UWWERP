package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the lc_resource_mapping database table.
 * 
 */
@Entity
@Table(name="lc_resource_mapping")
@NamedQuery(name="LcResourceMapping.findAll", query="SELECT l FROM LcResourceMapping l")
public class LcResourceMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	private Double amount;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double qunatity;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="lc_id")
	private Letterofcredit letterofcredit;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="resource_id")
	private Contractresource resource;
	
	// 2017-02-28 BE-73
	@Column(name="quantity_positive_tolerance")
	private Double PositiveTolerance;
	
	@Column(name="quantity_negative_tolerance")
	private Double NegativeTolerance;

	@Column(name="provisional_price_calculation")
	private String ProvisionalPriceCalculation;

	public LcResourceMapping() {
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getQunatity() {
		return qunatity;
	}

	public void setQunatity(Double qunatity) {
		this.qunatity = qunatity;
	}

	public Letterofcredit getLetterofcredit() {
		return letterofcredit;
	}

	public void setLetterofcredit(Letterofcredit letterofcredit) {
		this.letterofcredit = letterofcredit;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public Double getPositiveTolerance() {
		return PositiveTolerance;
	}

	public void setPositiveTolerance(Double positiveTolerance) {
		PositiveTolerance = positiveTolerance;
	}

	public Double getNegativeTolerance() {
		return NegativeTolerance;
	}

	public void setNegativeTolerance(Double negativeTolerance) {
		NegativeTolerance = negativeTolerance;
	}

	public String getProvisionalPriceCalculation() {
		return ProvisionalPriceCalculation;
	}

	public void setProvisionalPriceCalculation(String provisionalPriceCalculation) {
		ProvisionalPriceCalculation = provisionalPriceCalculation;
	}

	@Override
	public int hashCode() {
		final int prime = 41;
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
		LcResourceMapping other = (LcResourceMapping) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}