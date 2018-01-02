package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ContractCostPriceDetailModel {

	private Integer databaseId;

	private String databaseName;

	private Integer resourcePriceId;

	private Integer priceIndexId;

	private BigDecimal priceIndexValue;

	private BigDecimal priceIndexCalValue;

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

	public Integer getResourcePriceId() {
		return resourcePriceId;
	}

	public void setResourcePriceId(Integer resourcePriceId) {
		this.resourcePriceId = resourcePriceId;
	}

	public Integer getPriceIndexId() {
		return priceIndexId;
	}

	public void setPriceIndexId(Integer priceIndexId) {
		this.priceIndexId = priceIndexId;
	}

	public BigDecimal getPriceIndexValue() {
		return priceIndexValue;
	}

	public void setPriceIndexValue(BigDecimal priceIndexValue) {
		this.priceIndexValue = priceIndexValue;
	}

	public BigDecimal getPriceIndexCalValue() {
		return priceIndexCalValue;
	}

	public void setPriceIndexCalValue(BigDecimal priceIndexCalValue) {
		this.priceIndexCalValue = priceIndexCalValue;
	}

}
