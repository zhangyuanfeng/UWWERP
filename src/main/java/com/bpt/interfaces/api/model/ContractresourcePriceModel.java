package com.bpt.interfaces.api.model;

public class ContractresourcePriceModel {

	private Integer databaseId;

	private String databaseName;

	private Integer contractResourceId;

	private String componentDetail;

	private String componentName;

	private Integer priceTypeId;

	private Integer uomTypeId;

	private Integer precision;

	private Boolean isFloorPrice;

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

	public Integer getContractResourceId() {
		return contractResourceId;
	}

	public void setContractResourceId(Integer contractResourceId) {
		this.contractResourceId = contractResourceId;
	}

	public String getComponentDetail() {
		return componentDetail;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Integer getPriceTypeId() {
		return priceTypeId;
	}

	public void setPriceTypeId(Integer priceTypeId) {
		this.priceTypeId = priceTypeId;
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

	public Boolean getIsFloorPrice() {
		return isFloorPrice;
	}

	public void setIsFloorPrice(Boolean isFloorPrice) {
		this.isFloorPrice = isFloorPrice;
	}

}
