package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BLTransfer;

@Entity
@Table(name = "bl_transfer_history")
public class BLTransferHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "transfer_ref")
	private String transferRef;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "payment_method_id")
	private Integer paymentMethodId;

	@Column(name = "payment_stage_id")
	private Integer paymentStageId;

	@Column(name = "send_date")
	private Date sendDate;

	@Column(name = "dhl_no")
	private String dhlNo;

	@Column(name = "status")
	private Integer statusId;

	@Column(name = "import_lc")
	private Integer importLetterofcreditId;

	@Column(name = "export_lc")
	private Integer exportLetterofcreditId;

	@Column(name = "operation_user")
	private Integer operationUserId;

	@Column(name = "finance_user")
	private Integer finaceUserId;

	@Column(name = "create_by")
	private Integer createUserId;

	@Column(name = "transfer_type")
	private Integer transferTypeId;

	@Column(name = "create_time")
	private Date createDate;
	
	private String notes;

	@Column(name = "bl_transfer_id")
	private Integer bLTransferId;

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

	public String getTransferRef() {
		return transferRef;
	}

	public void setTransferRef(String transferRef) {
		this.transferRef = transferRef;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getPaymentMethodId() {
		return paymentMethodId;
	}

	public void setPaymentMethodId(Integer paymentMethodId) {
		this.paymentMethodId = paymentMethodId;
	}

	public Integer getPaymentStageId() {
		return paymentStageId;
	}

	public void setPaymentStageId(Integer paymentStageId) {
		this.paymentStageId = paymentStageId;
	}

	public Date getSendDate() {
		return sendDate;
	}

	public void setSendDate(Date sendDate) {
		this.sendDate = sendDate;
	}

	public String getDhlNo() {
		return dhlNo;
	}

	public void setDhlNo(String dhlNo) {
		this.dhlNo = dhlNo;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getImportLetterofcreditId() {
		return importLetterofcreditId;
	}

	public void setImportLetterofcreditId(Integer importLetterofcreditId) {
		this.importLetterofcreditId = importLetterofcreditId;
	}

	public Integer getExportLetterofcreditId() {
		return exportLetterofcreditId;
	}

	public void setExportLetterofcreditId(Integer exportLetterofcreditId) {
		this.exportLetterofcreditId = exportLetterofcreditId;
	}

	public Integer getOperationUserId() {
		return operationUserId;
	}

	public void setOperationUserId(Integer operationUserId) {
		this.operationUserId = operationUserId;
	}

	public Integer getFinaceUserId() {
		return finaceUserId;
	}

	public void setFinaceUserId(Integer finaceUserId) {
		this.finaceUserId = finaceUserId;
	}

	public Integer getCreateUserId() {
		return createUserId;
	}

	public void setCreateUserId(Integer createUserId) {
		this.createUserId = createUserId;
	}

	public Integer getTransferTypeId() {
		return transferTypeId;
	}

	public void setTransferTypeId(Integer transferTypeId) {
		this.transferTypeId = transferTypeId;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public Integer getbLTransferId() {
		return bLTransferId;
	}

	public void setbLTransferId(Integer bLTransferId) {
		this.bLTransferId = bLTransferId;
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
		BLTransfer bLTransfer = (BLTransfer) obj;
		this.bLTransferId = bLTransfer.getId();
		if (bLTransfer.getContract() != null) {
			this.contractId = bLTransfer.getContract().getId();
		} else {
			this.contractId = null;
		}
		this.createDate = bLTransfer.getCreateDate();
		if (bLTransfer.getCreateUser() != null) {
			this.createUserId = bLTransfer.getCreateUser().getId();
		} else {
			this.createUserId = null;
		}
		this.dhlNo = bLTransfer.getDhlNo();
		if (bLTransfer.getExportLetterofcredit() != null) {
			this.exportLetterofcreditId = bLTransfer.getExportLetterofcredit().getId();
		} else {
			this.exportLetterofcreditId = null;
		}
		if (bLTransfer.getImportLetterofcredit() != null) {
			this.importLetterofcreditId = bLTransfer.getImportLetterofcredit().getId();
		} else {
			this.importLetterofcreditId = null;
		}
		if (bLTransfer.getPaymentMethod() != null) {
			this.paymentMethodId = bLTransfer.getPaymentMethod().getId();
		} else {
			this.paymentMethodId = null;
		}
		if (bLTransfer.getPaymentStage() != null) {
			this.paymentStageId = bLTransfer.getPaymentStage().getId();
		} else {
			this.paymentStageId = null;
		}
		this.sendDate = bLTransfer.getSendDate();
		if (bLTransfer.getFinaceUser() != null) {
			this.finaceUserId = bLTransfer.getFinaceUser().getId();
		} else {
			this.finaceUserId = null;
		}
		if (bLTransfer.getStatus() != null) {
			this.statusId = bLTransfer.getStatus().getId();
		} else {
			this.statusId = null;
		}
		this.transferRef = bLTransfer.getTransferRef();
		if (bLTransfer.getTransferType() != null) {
			this.transferTypeId = bLTransfer.getTransferType().getId();
		} else {
			this.transferTypeId = null;
		}
		if (bLTransfer.getOperationUser() != null) {
			this.operationUserId = bLTransfer.getOperationUser().getId();
		} else {
			this.operationUserId = null;
		}
		this.notes = bLTransfer.getNotes();
	}

}
