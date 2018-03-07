package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Ladingbill;

/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@Table(name = "ladingbill_history")
public class LadingbillHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal weight;

	@Column(name = "resource_id")
	private Integer resourceId;

	@Column(name = "bl_ref")
	private String blRef;

	@Temporal(TemporalType.DATE)
	@Column(name = "issue_date")
	private Date issueDate;
	
	@Column(name = "issued_place")
	private String issuedPlace;

	@Column(name = "vessel")
	private Integer vesselId;

	@Column(name = "loading_port")
	private Integer loadingPortId;

	@Column(name = "discharge_port")
	private Integer dischargePortId;

	@Column(name = "event_id")
	private Integer eventId;

	private String detail;

	@Column(name = "ladingbill_id")
	private Integer ladingbillId;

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

	public LadingbillHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public Integer getLadingbillId() {
		return ladingbillId;
	}

	public void setLadingbillId(Integer ladingbillId) {
		this.ladingbillId = ladingbillId;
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

	public String getIssuedPlace() {
		return issuedPlace;
	}

	public void setIssuedPlace(String issuedPlace) {
		this.issuedPlace = issuedPlace;
	}

	@Override
	public void paste(Object obj) {
		Ladingbill ladingbill = (Ladingbill) obj;
		this.weight = ladingbill.getWeight();
		if (ladingbill.getResource() != null) {
			this.resourceId = ladingbill.getResource().getId();
		}
		this.blRef = ladingbill.getBlRef();
		this.issueDate = ladingbill.getIssueDate();
		this.issuedPlace = ladingbill.getIssuedPlace();
		if (ladingbill.getVessel() != null) {
			this.vesselId = ladingbill.getVessel().getId();
		}
		if (ladingbill.getLoadingPort() != null) {
			this.loadingPortId = ladingbill.getLoadingPort().getId();
		}
		if (ladingbill.getDischargePort() != null) {
			this.dischargePortId = ladingbill.getDischargePort().getId();
		}
		if (ladingbill.getEvent() != null) {
			this.eventId = ladingbill.getEvent().getId();
		}
		this.detail = ladingbill.getDetail();
		this.ladingbillId = ladingbill.getId();
		
		this.databaseId = ladingbill.getDatabaseId();
		this.databaseName = ladingbill.getDatabaseName();
	}

}