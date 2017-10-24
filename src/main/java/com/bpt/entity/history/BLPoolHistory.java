package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BLPool;

@Entity
@Table(name = "bl_pool_history")
public class BLPoolHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "bl_id")
	private Integer ladingbillId;

	@Column(name = "bl_pool_id")
	private Integer bLPoolId;

	@Column(name = "status_id")
	private Integer statusId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "create_date")
	private Date createDate;

	@Column(name = "operator_user_id")
	private Integer operatorId;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getLadingbillId() {
		return ladingbillId;
	}

	public void setLadingbillId(Integer ladingbillId) {
		this.ladingbillId = ladingbillId;
	}

	public Integer getbLPoolId() {
		return bLPoolId;
	}

	public void setbLPoolId(Integer bLPoolId) {
		this.bLPoolId = bLPoolId;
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

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Integer getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(Integer operatorId) {
		this.operatorId = operatorId;
	}

	@Override
	public void paste(Object obj) {
		BLPool bLPool = (BLPool) obj;
		this.bLPoolId = bLPool.getId();
		this.ladingbillId = bLPool.getLadingbill().getId();
		this.statusId = bLPool.getStatus().getId();
		this.createDate = bLPool.getCreateDate();
		this.operatorId = bLPool.getOperator().getId();
	}

}
