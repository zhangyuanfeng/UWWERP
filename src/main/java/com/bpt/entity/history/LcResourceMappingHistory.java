package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.LcResourceMapping;

/**
 * The persistent class for the lc_resource_mapping database table.
 * 
 */
@Entity
@Table(name = "lc_resource_mapping_copy")
public class LcResourceMappingHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	private BigDecimal qunatity;

	@Column(name = "lc_id")
	private Integer letterofcreditId;

	@Column(name = "resource_id")
	private Integer resourceId;

	@Column(name = "quantity_positive_tolerance")
	private BigDecimal positiveTolerance;

	@Column(name = "quantity_negative_tolerance")
	private BigDecimal negativeTolerance;

	@Column(name = "provisional_price_calculation")
	private String provisionalPriceCalculation;

	@Column(name = "latest_shipment_date")
	private Date latestShipmentDate;

	@Column(name = "lc_resource_mapping_id")
	private Integer lcResourceMappingId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	private BigDecimal moisture;
	
	@Column(name = "provisional_price")
	private BigDecimal provisionalPrice;

	public LcResourceMappingHistory() {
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

	public Integer getLetterofcreditId() {
		return letterofcreditId;
	}

	public void setLetterofcreditId(Integer letterofcreditId) {
		this.letterofcreditId = letterofcreditId;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}

	public BigDecimal getPositiveTolerance() {
		return positiveTolerance;
	}

	public void setPositiveTolerance(BigDecimal positiveTolerance) {
		this.positiveTolerance = positiveTolerance;
	}

	public BigDecimal getNegativeTolerance() {
		return negativeTolerance;
	}

	public void setNegativeTolerance(BigDecimal negativeTolerance) {
		this.negativeTolerance = negativeTolerance;
	}

	public String getProvisionalPriceCalculation() {
		return provisionalPriceCalculation;
	}

	public void setProvisionalPriceCalculation(String provisionalPriceCalculation) {
		this.provisionalPriceCalculation = provisionalPriceCalculation;
	}

	public Date getLatestShipmentDate() {
		return latestShipmentDate;
	}

	public void setLatestShipmentDate(Date latestShipmentDate) {
		this.latestShipmentDate = latestShipmentDate;
	}

	public Integer getLcResourceMappingId() {
		return lcResourceMappingId;
	}

	public void setLcResourceMappingId(Integer lcResourceMappingId) {
		this.lcResourceMappingId = lcResourceMappingId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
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

	@Override
	public void paste(Object obj) {
		LcResourceMapping lcResourceMapping = (LcResourceMapping) obj;
		this.provisionalPrice = lcResourceMapping.getProvisionalPrice();
		this.qunatity = lcResourceMapping.getQunatity();
		this.moisture = lcResourceMapping.getMoisture();
		this.amount = lcResourceMapping.getAmount();
		if (lcResourceMapping.getLetterofcredit() != null) {
			this.letterofcreditId = lcResourceMapping.getLetterofcredit().getId();
		}
		if (lcResourceMapping.getResource() != null) {
			this.resourceId = lcResourceMapping.getResource().getId();
		}
		this.positiveTolerance = lcResourceMapping.getPositiveTolerance();
		this.negativeTolerance = lcResourceMapping.getNegativeTolerance();
		this.provisionalPriceCalculation = lcResourceMapping.getProvisionalPriceCalculation();
		this.latestShipmentDate = lcResourceMapping.getLatestShipmentDate();
		this.lcResourceMappingId = lcResourceMapping.getId();
	}

}