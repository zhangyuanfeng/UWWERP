package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.LoiDetail;

@Entity
@Table(name = "loi_detail_history")
public class LoiDetailHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "loi_id")
	private Integer loiId;

	@Column(name = "resource_id")
	private Integer resourceId;

	@Column(name = "disport_id")
	private Integer disportId;

	@Column(name = "counterparty_id")
	private Integer counterpartyId;

	@Column(name = "loi_deliver_to")
	private Integer deliverId;

	@Column(name = "loi_issued_by")
	private Integer issuerId;

	@Column(name = "loi_detail_id")
	private Integer loiDetailId;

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

	public Integer getLoiId() {
		return loiId;
	}

	public void setLoiId(Integer loiId) {
		this.loiId = loiId;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}

	public Integer getDisportId() {
		return disportId;
	}

	public void setDisportId(Integer disportId) {
		this.disportId = disportId;
	}

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Integer getDeliverId() {
		return deliverId;
	}

	public void setDeliverId(Integer deliverId) {
		this.deliverId = deliverId;
	}

	public Integer getIssuerId() {
		return issuerId;
	}

	public void setIssuerId(Integer issuerId) {
		this.issuerId = issuerId;
	}

	public Integer getLoiDetailId() {
		return loiDetailId;
	}

	public void setLoiDetailId(Integer loiDetailId) {
		this.loiDetailId = loiDetailId;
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
		LoiDetail loiDetail = (LoiDetail) obj;
		if (loiDetail.getLoi() != null) {
			this.loiId = loiDetail.getLoi().getId();
		}
		if (loiDetail.getResource() != null) {
			this.resourceId = loiDetail.getResource().getId();
		}
		if (loiDetail.getCounterparty() != null) {
			this.counterpartyId = loiDetail.getCounterparty().getId();
		}
		if (loiDetail.getDeliver() != null) {
			this.deliverId = loiDetail.getDeliver().getId();
		}
		if (loiDetail.getIssuer() != null) {
			this.issuerId = loiDetail.getIssuer().getId();
		}
		this.loiId = loiDetail.getId();
	}

}
