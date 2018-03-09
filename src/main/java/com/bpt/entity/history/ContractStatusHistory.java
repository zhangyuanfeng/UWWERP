package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractStatus;

/**
 * The persistent class for the contract_status database table.
 * 
 */
@Entity
@Table(name = "contract_status_history")
public class ContractStatusHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "status_description")
	private String statusDescription;

	@Column(name = "status_name")
	private String statusName;

	@Column(name = "active_resource_flag")
	private String activeResourceFlag;

	@Column(name = "contract_status_id")
	private Integer contractStatusId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public ContractStatusHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getStatusDescription() {
		return this.statusDescription;
	}

	public void setStatusDescription(String statusDescription) {
		this.statusDescription = statusDescription;
	}

	public String getStatusName() {
		return this.statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getActiveResourceFlag() {
		return activeResourceFlag;
	}

	public void setActiveResourceFlag(String activeResourceFlag) {
		this.activeResourceFlag = activeResourceFlag;
	}

	public Integer getContractStatusId() {
		return contractStatusId;
	}

	public void setContractStatusId(Integer contractStatusId) {
		this.contractStatusId = contractStatusId;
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
		ContractStatus contractStatus = (ContractStatus) obj;
		this.contractStatusId = contractStatus.getId();
		this.statusName = contractStatus.getStatusName();
		this.statusDescription = contractStatus.getStatusDescription();
		this.activeResourceFlag = contractStatus.getActiveResourceFlag();
	}

}