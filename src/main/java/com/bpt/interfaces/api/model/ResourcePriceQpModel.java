package com.bpt.interfaces.api.model;

import java.util.Date;

public class ResourcePriceQpModel {

	private Integer precisionValue;

	private Integer dayAfter;

	private Integer dayBefore;

	private Date startDay;

	private Date endDay;

	private Integer periodTypeId;

	private Integer priceIndexNameId;

	private String priceIndexName;

	private Integer referenceEventId;

	private Integer contractResourcePriceId;

	private Integer databaseId;

	private String databaseName;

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

}
