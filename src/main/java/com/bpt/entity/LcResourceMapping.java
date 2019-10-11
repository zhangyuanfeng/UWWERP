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
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the lc_resource_mapping database table.
 *
 */
@Entity
@Table(name = "lc_resource_mapping")
@NamedQuery(name = "LcResourceMapping.findAll", query = "SELECT l FROM LcResourceMapping l")
public class LcResourceMapping implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal qunatity;
	private BigDecimal amount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_id")
	private Letterofcredit letterofcredit;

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

	@Column(name = "moisture")
	private BigDecimal moisture;

	@Column(name = "provisional_price")
	private BigDecimal provisionalPrice;

	@Transient
	private BigDecimal calculationTotal;

	public LcResourceMapping() {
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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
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

	public BigDecimal getMoisture() {
		return moisture;
	}

	public void setMoisture(BigDecimal moisture) {
		this.moisture = moisture;
	}

	public BigDecimal getProvisionalPrice() {
		return provisionalPrice;
	}

	public void setProvisionalPrice(BigDecimal provisionalPrice) {
		this.provisionalPrice = provisionalPrice;
	}

	public void paste(Object obj) {
		LcResourceHistMapping lcMap = (LcResourceHistMapping) obj;

		this.letterofcredit = lcMap.getLetterofcreditHist().getLc();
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
		LcResourceMapping other = (LcResourceMapping) obj;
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

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		LcResourceMapping other = (LcResourceMapping) obj;
		if (NegativeTolerance == null) {
			if (other.NegativeTolerance != null)
				return false;
		} else if (!NegativeTolerance.equals(other.NegativeTolerance))
			return false;
		if (PositiveTolerance == null) {
			if (other.PositiveTolerance != null)
				return false;
		} else if (!PositiveTolerance.equals(other.PositiveTolerance))
			return false;
		if (ProvisionalPriceCalculation == null) {
			if (other.ProvisionalPriceCalculation != null)
				return false;
		} else if (!ProvisionalPriceCalculation.equals(other.ProvisionalPriceCalculation))
			return false;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (latestShipmentDate == null) {
			if (other.latestShipmentDate != null)
				return false;
		} else if (!latestShipmentDate.equals(other.latestShipmentDate))
			return false;
		if (letterofcredit == null) {
			if (other.letterofcredit != null)
				return false;
		} else if (!letterofcredit.equals(other.letterofcredit))
			return false;
		if (qunatity == null) {
			if (other.qunatity != null)
				return false;
		} else if (!qunatity.equals(other.qunatity))
			return false;
		if (resource == null) {
			if (other.resource != null)
				return false;
		} else if (!resource.equals(other.resource))
			return false;
		return true;
	}

}