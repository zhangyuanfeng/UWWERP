package com.bpt.interfaces.api.model;

import java.math.BigDecimal;
import java.util.Date;

public class LadingbillModel {

	private Integer databaseId;

	private String databaseName;

	private BigDecimal weight;

	private Integer resourceId;

	private String blRef;

	private Date issueDate;

	private String issuedPlace;

	private Integer vesselId;

	private Integer loadingPortId;

	private Integer dischargePortId;

	private Integer eventId;

	private Integer status;

	private String detail;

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

	public BigDecimal getWeight() {
		return weight;
	}

	public void setWeight(BigDecimal weight) {
		this.weight = weight;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}

	public String getBlRef() {
		return blRef;
	}

	public void setBlRef(String blRef) {
		this.blRef = blRef;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public String getIssuedPlace() {
		return issuedPlace;
	}

	public void setIssuedPlace(String issuedPlace) {
		this.issuedPlace = issuedPlace;
	}

	public Integer getVesselId() {
		return vesselId;
	}

	public void setVesselId(Integer vesselId) {
		this.vesselId = vesselId;
	}

	public Integer getLoadingPortId() {
		return loadingPortId;
	}

	public void setLoadingPortId(Integer loadingPortId) {
		this.loadingPortId = loadingPortId;
	}

	public Integer getDischargePortId() {
		return dischargePortId;
	}

	public void setDischargePortId(Integer dischargePortId) {
		this.dischargePortId = dischargePortId;
	}

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

}
