package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Loi;

@Entity
@Table(name = "loi_history")
public class LoiHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "agent_id")
	private Integer agentId;

	@Column(name = "loi_status")
	private Integer statusId;

	@Column(name = "loi_deliver_to")
	private Integer deliverId;

	@Column(name = "create_by")
	private Integer createUser;

	@Column(name = "create_date")
	private Date createDate;

	@Column(name = "update_by")
	private Integer updateUser;

	@Column(name = "update_time")
	private Date updateTime;

	private String remark;

	@Column(name = "loi_id")
	private Integer loiId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getAgentId() {
		return agentId;
	}

	public void setAgentId(Integer agentId) {
		this.agentId = agentId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getDeliverId() {
		return deliverId;
	}

	public void setDeliverId(Integer deliverId) {
		this.deliverId = deliverId;
	}

	public Integer getCreateUser() {
		return createUser;
	}

	public void setCreateUser(Integer createUser) {
		this.createUser = createUser;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Integer getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(Integer updateUser) {
		this.updateUser = updateUser;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Integer getLoiId() {
		return loiId;
	}

	public void setLoiId(Integer loiId) {
		this.loiId = loiId;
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
		Loi loi = (Loi) obj;
		if (loi.getContract() != null) {
			this.contractId = loi.getContract().getId();
		}
		if (loi.getAgent() != null) {
			this.agentId = loi.getAgent().getId();
		}
		if (loi.getStatus() != null) {
			this.statusId = loi.getStatus().getId();
		}
		if (loi.getDeliver() != null) {
			this.deliverId = loi.getDeliver().getId();
		}
		this.createDate = loi.getCreateDate();
		if (loi.getCreateUser() != null) {
			this.createUser = loi.getCreateUser().getId();
		}
		this.updateTime = loi.getUpdateDate();
		if (loi.getUpdateUser() != null) {
			this.updateUser = loi.getUpdateUser().getId();
		}
		this.remark = loi.getRemark();
		this.loiId = loi.getId();
	}

}
