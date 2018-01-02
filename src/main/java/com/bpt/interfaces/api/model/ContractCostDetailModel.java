package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ContractCostDetailModel {

	private Integer databaseId;

	private String databaseName;

	private Integer costId;

	private String componentName;

	private String componentDetail;

	private String calculateFormula;

	private BigDecimal calculateUnitValue;

	private BigDecimal calculateTotalValue;

	private Integer uomTypeId;

	private Integer precision;

	private Integer priceTypeId;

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

	public Integer getCostId() {
		return costId;
	}

	public void setCostId(Integer costId) {
		this.costId = costId;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public String getComponentDetail() {
		return componentDetail;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getCalculateFormula() {
		return calculateFormula;
	}

	public void setCalculateFormula(String calculateFormula) {
		this.calculateFormula = calculateFormula;
	}

	public BigDecimal getCalculateUnitValue() {
		return calculateUnitValue;
	}

	public void setCalculateUnitValue(BigDecimal calculateUnitValue) {
		this.calculateUnitValue = calculateUnitValue;
	}

	public BigDecimal getCalculateTotalValue() {
		return calculateTotalValue;
	}

	public void setCalculateTotalValue(BigDecimal calculateTotalValue) {
		this.calculateTotalValue = calculateTotalValue;
	}

	public Integer getUomTypeId() {
		return uomTypeId;
	}

	public void setUomTypeId(Integer uomTypeId) {
		this.uomTypeId = uomTypeId;
	}

	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public Integer getPriceTypeId() {
		return priceTypeId;
	}

	public void setPriceTypeId(Integer priceTypeId) {
		this.priceTypeId = priceTypeId;
	}

}
