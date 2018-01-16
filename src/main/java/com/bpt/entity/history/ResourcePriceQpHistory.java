package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ResourcePriceQp;

/**
 * The persistent class for the resource_price_qp database table.
 * 
 */
@Entity
@Table(name = "resource_price_qp_history")
public class ResourcePriceQpHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "precision_value")
	private Integer precisionValue;

	@Column(name = "day_after")
	private Integer dayAfter;

	@Column(name = "day_before")
	private Integer dayBefore;

	@Column(name = "period_start_date")
	private Date startDay;

	@Column(name = "period_end_date")
	private Date endDay;

	@Column(name = "period_type_id")
	private Integer periodTypeId;

	@Column(name = "price_index_name_id")
	private Integer priceIndexNameId;

	@Column(name = "price_index_name")
	private String priceIndexName;

	@Column(name = "reference_event_id")
	private Integer referenceEventId;

	@Column(name = "contractresource_price_id")
	private Integer contractResourcePriceId;

	@Column(name = "resource_price_qp_id")
	private Integer resourcePriceQpId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public ResourcePriceQpHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPrecisionValue() {
		return precisionValue;
	}

	public void setPrecisionValue(Integer precisionValue) {
		this.precisionValue = precisionValue;
	}

	public Integer getDayAfter() {
		return dayAfter;
	}

	public void setDayAfter(Integer dayAfter) {
		this.dayAfter = dayAfter;
	}

	public Integer getDayBefore() {
		return dayBefore;
	}

	public void setDayBefore(Integer dayBefore) {
		this.dayBefore = dayBefore;
	}

	public Date getStartDay() {
		return startDay;
	}

	public void setStartDay(Date startDay) {
		this.startDay = startDay;
	}

	public Date getEndDay() {
		return endDay;
	}

	public void setEndDay(Date endDay) {
		this.endDay = endDay;
	}

	public Integer getPeriodTypeId() {
		return periodTypeId;
	}

	public void setPeriodTypeId(Integer periodTypeId) {
		this.periodTypeId = periodTypeId;
	}

	public Integer getPriceIndexNameId() {
		return priceIndexNameId;
	}

	public void setPriceIndexNameId(Integer priceIndexNameId) {
		this.priceIndexNameId = priceIndexNameId;
	}

	public String getPriceIndexName() {
		return priceIndexName;
	}

	public void setPriceIndexName(String priceIndexName) {
		this.priceIndexName = priceIndexName;
	}

	public Integer getReferenceEventId() {
		return referenceEventId;
	}

	public void setReferenceEventId(Integer referenceEventId) {
		this.referenceEventId = referenceEventId;
	}

	public Integer getContractResourcePriceId() {
		return contractResourcePriceId;
	}

	public void setContractResourcePriceId(Integer contractResourcePriceId) {
		this.contractResourcePriceId = contractResourcePriceId;
	}

	public Integer getResourcePriceQpId() {
		return resourcePriceQpId;
	}

	public void setResourcePriceQpId(Integer resourcePriceQpId) {
		this.resourcePriceQpId = resourcePriceQpId;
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
		ResourcePriceQp resourcePriceQp = (ResourcePriceQp) obj;
		this.precisionValue = resourcePriceQp.getPrecisionValue();
		this.dayAfter = resourcePriceQp.getDayAfter();
		this.dayBefore = resourcePriceQp.getDayBefore();
		this.startDay = resourcePriceQp.getStartDay();
		this.endDay = resourcePriceQp.getEndDay();
		if (resourcePriceQp.getPeriodTypeId() != null) {
			this.periodTypeId = resourcePriceQp.getPeriodTypeId().getId();
		}
		if (resourcePriceQp.getPriceIndexNameId() != null) {
			this.priceIndexNameId = resourcePriceQp.getPriceIndexNameId().getId();
		}
		this.priceIndexName = resourcePriceQp.getPriceIndexName();
		if (resourcePriceQp.getReferenceEventId() != null) {
			this.referenceEventId = resourcePriceQp.getReferenceEventId().getId();
		}
		if (resourcePriceQp.getContractResourcePrice() != null) {
			this.contractResourcePriceId = resourcePriceQp.getContractResourcePrice().getId();
		}
		this.resourcePriceQpId = resourcePriceQp.getId();

		this.databaseId = resourcePriceQp.getDatabaseId();
		this.databaseName = resourcePriceQp.getDatabaseName();
	}

}