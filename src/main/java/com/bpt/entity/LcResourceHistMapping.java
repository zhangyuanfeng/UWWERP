package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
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
 * The persistent class for the lc_resource_mapping database table.
 *
 */
@Entity
@Table(name = "lc_resource_mapping_history")
@NamedQuery(name = "LcResourceHistMapping.findAll", query = "SELECT l FROM LcResourceHistMapping l")
public class LcResourceHistMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	private BigDecimal amount;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal qunatity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_history_id")
	private LetterofcreditHist letterofcreditHist;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	// 2017-02-28 BE-73
	@Column(name = "quantity_positive_tolerance")
	private BigDecimal PositiveTolerance;

	@Column(name = "quantity_negative_tolerance")
	private BigDecimal NegativeTolerance;

	@Column(name = "provisional_price_calculation")
	private String ProvisionalPriceCalculation;

	@Column(name = "latest_shipment_date")
	private Date latestShipmentDate;

	@Column(name = "provisional_price")
	private BigDecimal provisionalPrice;

	@Column(name = "moisture")
	private BigDecimal moisture;

	public BigDecimal getProvisionalPrice() {
		return provisionalPrice;
	}

	public void setProvisionalPrice(BigDecimal provisionalPrice) {
		this.provisionalPrice = provisionalPrice;
	}

	public BigDecimal getMoisture() {
		return moisture;
	}

	public void setMoisture(BigDecimal moisture) {
		this.moisture = moisture;
	}

	public LcResourceHistMapping() {
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getQunatity() {
		return qunatity;
	}

	public void setQunatity(BigDecimal qunatity) {
		this.qunatity = qunatity;
	}

	public LetterofcreditHist getLetterofcreditHist() {
		return letterofcreditHist;
	}

	public void setLetterofcreditHist(LetterofcreditHist letterofcreditHist) {
		this.letterofcreditHist = letterofcreditHist;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public BigDecimal getPositiveTolerance() {
		return PositiveTolerance;
	}

	public void setPositiveTolerance(BigDecimal positiveTolerance) {
		PositiveTolerance = positiveTolerance;
	}

	public BigDecimal getNegativeTolerance() {
		return NegativeTolerance;
	}

	public void setNegativeTolerance(BigDecimal negativeTolerance) {
		NegativeTolerance = negativeTolerance;
	}

	public String getProvisionalPriceCalculation() {
		return ProvisionalPriceCalculation;
	}

	public void setProvisionalPriceCalculation(String provisionalPriceCalculation) {
		ProvisionalPriceCalculation = provisionalPriceCalculation;
	}

	public Date getLatestShipmentDate() {
		return latestShipmentDate;
	}

	public void setLatestShipmentDate(Date latestShipmentDate) {
		this.latestShipmentDate = latestShipmentDate;
	}

	@Override
	public int hashCode() {
		final int prime = 41;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((resource == null) ? 0 : resource.hashCode());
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
		LcResourceHistMapping other = (LcResourceHistMapping) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (resource == null) {
			if (other.resource != null)
				return false;
		} else if (!resource.equals(other.resource))
			return false;
		return true;
	}

	public void paste(Object obj) {
		LcResourceMapping lcMap = (LcResourceMapping) obj;

		this.qunatity = lcMap.getQunatity();
		this.resource = lcMap.getResource();
		this.amount = lcMap.getAmount();
		this.PositiveTolerance = lcMap.getPositiveTolerance();
		this.NegativeTolerance = lcMap.getNegativeTolerance();
		this.ProvisionalPriceCalculation = lcMap.getProvisionalPriceCalculation();
		this.moisture = lcMap.getMoisture();
		this.provisionalPrice = lcMap.getProvisionalPrice();
		this.latestShipmentDate = lcMap.getLatestShipmentDate();
	}

	public boolean isLike(LcResourceHistMapping mapping) {
		if (mapping == null)
			return false;
		if (!this.resource.getId().equals(mapping.getResource().getId())) {
			return false;
		}
		if (qunatity == null) {
			if (mapping.getQunatity() != null)
				return false;
		} else if (!qunatity.equals(mapping.getQunatity())) {
			return false;
		}
		if (amount == null) {
			if (mapping.getAmount() != null)
				return false;
		} else if (!amount.equals(mapping.getAmount())) {
			return false;
		}
		if (PositiveTolerance == null) {
			if (mapping.getPositiveTolerance() != null)
				return false;
		} else if (!PositiveTolerance.equals(mapping.getPositiveTolerance())) {
			return false;
		}
		if (NegativeTolerance == null) {
			if (mapping.getNegativeTolerance() != null)
				return false;
		} else if (!NegativeTolerance.equals(mapping.getNegativeTolerance())) {
			return false;
		}
		if (ProvisionalPriceCalculation == null) {
			if (mapping.getProvisionalPriceCalculation() != null)
				return false;
		} else if (!ProvisionalPriceCalculation.equals(mapping.getProvisionalPriceCalculation())) {
			return false;
		}
		if (latestShipmentDate == null) {
			if (mapping.getLatestShipmentDate() != null)
				return false;
		} else if (!latestShipmentDate.equals(mapping.getLatestShipmentDate())) {
			return false;
		}
		if (provisionalPrice == null) {
			if (mapping.getProvisionalPrice() != null)
				return false;
		} else if (!provisionalPrice.equals(mapping.getProvisionalPrice())) {
			return false;
		}
		if (moisture == null) {
			if (mapping.getMoisture() != null)
				return false;
		} else if (!moisture.equals(mapping.getMoisture())) {
			return false;
		}
		return true;
	}

}