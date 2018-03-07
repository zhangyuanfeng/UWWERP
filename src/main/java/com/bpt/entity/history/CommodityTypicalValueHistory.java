package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.CommodityTypicalValue;

/**
 * The persistent class for the commodity_typical_value database table.
 * 
 */
@Entity
@Table(name = "commodity_typical_value_history")
public class CommodityTypicalValueHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true)
	private Integer id;

	@Column(name = "standard_value")
	private String standardValue;

	@Column(name = "max_value")
	private String maxValue;

	@Column(name = "min_value")
	private String minValue;

	@Column(name = "commodity_id")
	private Integer commodityId;

	@Column(name = "parameter_code_id")
	private Integer priceComponentId;

	@Column(name = "commodity_typical_value_id")
	private Integer commodityTypicalValueId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getStandardValue() {
		return standardValue;
	}

	public void setStandardValue(String standardValue) {
		this.standardValue = standardValue;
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

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public Integer getPriceComponentId() {
		return priceComponentId;
	}

	public void setPriceComponentId(Integer priceComponentId) {
		this.priceComponentId = priceComponentId;
	}

	public Integer getCommodityTypicalValueId() {
		return commodityTypicalValueId;
	}

	public void setCommodityTypicalValueId(Integer commodityTypicalValueId) {
		this.commodityTypicalValueId = commodityTypicalValueId;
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

	@Override
	public void paste(Object obj) {
		CommodityTypicalValue commodityTypicalValue = (CommodityTypicalValue) obj;
		if (commodityTypicalValue.getCommodityId() != null) {
			this.commodityId = commodityTypicalValue.getCommodityId();
		} else {
			this.commodityId = null;
		}
		this.commodityTypicalValueId = commodityTypicalValue.getId();
		this.maxValue = commodityTypicalValue.getMaxValue();
		this.minValue = commodityTypicalValue.getMinValue();
		if (commodityTypicalValue.getPriceComponent() != null) {
			this.priceComponentId = commodityTypicalValue.getPriceComponent().getId();
		} else {
			this.priceComponentId = null;
		}
		this.standardValue = commodityTypicalValue.getStandardValue();
	}

}