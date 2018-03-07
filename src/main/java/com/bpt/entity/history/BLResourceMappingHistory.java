package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BLResourceMapping;

@Entity
@Table(name = "bl_resource_mapping_history")
public class BLResourceMappingHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "resource_id")
	private Integer contractResourceId;

	@Column(name = "bl_id")
	private Integer blId;

	@Column(name = "bl_resource_mapping_id")
	private Integer bLResourceMappingId;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getbLResourceMappingId() {
		return bLResourceMappingId;
	}

	public void setbLResourceMappingId(Integer bLResourceMappingId) {
		this.bLResourceMappingId = bLResourceMappingId;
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
		BLResourceMapping bLResourceMapping = (BLResourceMapping) obj;
		this.bLResourceMappingId = bLResourceMapping.getId();
		if (bLResourceMapping.getBl() != null) {
			this.blId = bLResourceMapping.getBl().getId();
		} else {
			this.blId = null;
		}
		if (bLResourceMapping.getContractResource() != null) {
			this.contractResourceId = bLResourceMapping.getContractResource().getId();
		} else {
			this.contractResourceId = null;
		}

		this.databaseId = bLResourceMapping.getDatabaseId();
		this.databaseName = bLResourceMapping.getDatabaseName();
	}

}