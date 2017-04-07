package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BLTransferDetail;

@Entity
@Table(name = "bl_transfer_detail_history")
public class BLTransferDetailHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "bl_transfer_id")
	private Integer bLTransferId;

	@Column(name = "file_id")
	private Integer contractEventFileId;

	@Column(name = "bl_transfer_detail_id")
	private Integer bLTransferDetailId;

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

	public Integer getbLTransferId() {
		return bLTransferId;
	}

	public void setbLTransferId(Integer bLTransferId) {
		this.bLTransferId = bLTransferId;
	}

	public Integer getContractEventFileId() {
		return contractEventFileId;
	}

	public void setContractEventFileId(Integer contractEventFileId) {
		this.contractEventFileId = contractEventFileId;
	}

	public Integer getbLTransferDetailId() {
		return bLTransferDetailId;
	}

	public void setbLTransferDetailId(Integer bLTransferDetailId) {
		this.bLTransferDetailId = bLTransferDetailId;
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
		BLTransferDetail bLTransferDetail = (BLTransferDetail) obj;
		this.bLTransferDetailId = bLTransferDetail.getId();
		if (bLTransferDetail.getbLTransfer() != null) {
			this.bLTransferId = bLTransferDetail.getbLTransfer().getId();
		} else {
			this.bLTransferId = null;
		}
		if (bLTransferDetail.getContractEventFile() != null) {
			this.contractEventFileId = bLTransferDetail.getContractEventFile().getId();
		} else {
			this.contractEventFileId = null;
		}
	}

}
