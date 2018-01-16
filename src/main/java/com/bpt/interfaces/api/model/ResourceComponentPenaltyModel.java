package com.bpt.interfaces.api.model;

import java.math.BigDecimal;

public class ResourceComponentPenaltyModel {

	private Integer resourceComponentId;

	private BigDecimal greaterThan;

	private BigDecimal lessThan;

	private String detail;

	private BigDecimal adjustUnit;

	private BigDecimal adjustFactorPrice;

	private Integer adjustFactorUnitId;

	private Boolean greaterInclude;

	private Boolean lessInclude;

	private Integer databaseId;

	private String databaseName;

	public Integer getResourceComponentId() {
		return resourceComponentId;
	}

	public void setResourceComponentId(Integer resourceComponentId) {
		this.resourceComponentId = resourceComponentId;
	}

	public BigDecimal getGreaterThan() {
		return greaterThan;
	}

	public void setGreaterThan(BigDecimal greaterThan) {
		this.greaterThan = greaterThan;
	}

	public BigDecimal getLessThan() {
		return lessThan;
	}

	public void setLessThan(BigDecimal lessThan) {
		this.lessThan = lessThan;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public BigDecimal getAdjustUnit() {
		return adjustUnit;
	}

	public void setAdjustUnit(BigDecimal adjustUnit) {
		this.adjustUnit = adjustUnit;
	}

	public BigDecimal getAdjustFactorPrice() {
		return adjustFactorPrice;
	}

	public void setAdjustFactorPrice(BigDecimal adjustFactorPrice) {
		this.adjustFactorPrice = adjustFactorPrice;
	}

	public Integer getAdjustFactorUnitId() {
		return adjustFactorUnitId;
	}

	public void setAdjustFactorUnitId(Integer adjustFactorUnitId) {
		this.adjustFactorUnitId = adjustFactorUnitId;
	}

	public Boolean getGreaterInclude() {
		return greaterInclude;
	}

	public void setGreaterInclude(Boolean greaterInclude) {
		this.greaterInclude = greaterInclude;
	}

	public Boolean getLessInclude() {
		return lessInclude;
	}

	public void setLessInclude(Boolean lessInclude) {
		this.lessInclude = lessInclude;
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
