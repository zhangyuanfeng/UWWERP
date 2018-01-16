package com.bpt.interfaces.api.model;

public class BLResourceMappingModel {

	private Integer databaseId;

	private String databaseName;

	private Integer contractResourceId;

	private Integer blId;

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

	public Integer getBlId() {
		return blId;
	}

	public void setBlId(Integer blId) {
		this.blId = blId;
	}

}
