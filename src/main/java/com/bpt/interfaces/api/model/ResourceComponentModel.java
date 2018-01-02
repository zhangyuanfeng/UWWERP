package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ResourceComponentModel {
	private BigDecimal maxValue;

	private String componentValueStage;

	private BigDecimal minValue;

	private BigDecimal value;

	private Integer priceComponentId;

	private Integer contractresourceId;

	private Integer eventId;

	private Integer blId;

	private Integer disportDeclarationId;

	private Integer databaseId;

	private String databaseName;

	public BigDecimal getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(BigDecimal maxValue) {
		this.maxValue = maxValue;
	}

	public String getComponentValueStage() {
		return componentValueStage;
	}

	public void setComponentValueStage(String componentValueStage) {
		this.componentValueStage = componentValueStage;
	}

	public BigDecimal getMinValue() {
		return minValue;
	}

	public void setMinValue(BigDecimal minValue) {
		this.minValue = minValue;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public Integer getPriceComponentId() {
		return priceComponentId;
	}

	public void setPriceComponentId(Integer priceComponentId) {
		this.priceComponentId = priceComponentId;
	}

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
	}

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public Integer getBlId() {
		return blId;
	}

	public void setBlId(Integer blId) {
		this.blId = blId;
	}

	public Integer getDisportDeclarationId() {
		return disportDeclarationId;
	}

	public void setDisportDeclarationId(Integer disportDeclarationId) {
		this.disportDeclarationId = disportDeclarationId;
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
