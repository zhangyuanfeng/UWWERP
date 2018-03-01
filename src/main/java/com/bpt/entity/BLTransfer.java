package com.bpt.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@Entity
@Table(name = "bl_transfer")
public class BLTransfer implements BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "transfer_ref")
	private String transferRef;

	@ManyToOne
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne
	@JoinColumn(name = "payment_method_id")
	private Item paymentMethod;

	@ManyToOne
	@JoinColumn(name = "payment_stage_id")
	private Item paymentStage;

	@Column(name = "send_date")
	private Date sendDate;

	@Column(name = "dhl_no")
	private String dhlNo;

	@ManyToOne
	@JoinColumn(name = "status")
	private Item status;

	@ManyToOne
	@JoinColumn(name = "import_lc")
	private Letterofcredit importLetterofcredit;

	@ManyToOne
	@JoinColumn(name = "export_lc")
	private Letterofcredit exportLetterofcredit;

	@ManyToOne
	@JoinColumn(name = "operation_user")
	private User operationUser;

	@ManyToOne
	@JoinColumn(name = "finance_user")
	private User finaceUser;

	@ManyToOne
	@JoinColumn(name = "create_by")
	private User createUser;

	@ManyToOne
	@JoinColumn(name = "transfer_type")
	private Item transferType;

	@Column(name = "create_time")
	private Date createDate;
	
	private String notes;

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

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public Item getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(Item paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public Item getPaymentStage() {
		return paymentStage;
	}

	public void setPaymentStage(Item paymentStage) {
		this.paymentStage = paymentStage;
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

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Letterofcredit getImportLetterofcredit() {
		return importLetterofcredit;
	}

	public void setImportLetterofcredit(Letterofcredit importLetterofcredit) {
		this.importLetterofcredit = importLetterofcredit;
	}

	public Letterofcredit getExportLetterofcredit() {
		return exportLetterofcredit;
	}

	public void setExportLetterofcredit(Letterofcredit exportLetterofcredit) {
		this.exportLetterofcredit = exportLetterofcredit;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public User getFinaceUser() {
		return finaceUser;
	}

	public void setFinaceUser(User finaceUser) {
		this.finaceUser = finaceUser;
	}

	public User getCreateUser() {
		return createUser;
	}

	public void setCreateUser(User createUser) {
		this.createUser = createUser;
	}

	public Item getTransferType() {
		return transferType;
	}

	public void setTransferType(Item transferType) {
		this.transferType = transferType;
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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BLTransfer other = (BLTransfer) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BLTransfer other = (BLTransfer) obj;
		if (contract == null) {
			if (other.contract != null)
				return false;
		} else if (!contract.equals(other.contract))
			return false;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (createUser == null) {
			if (other.createUser != null)
				return false;
		} else if (!createUser.equals(other.createUser))
			return false;
		if (dhlNo == null) {
			if (other.dhlNo != null)
				return false;
		} else if (!dhlNo.equals(other.dhlNo))
			return false;
		if (exportLetterofcredit == null) {
			if (other.exportLetterofcredit != null)
				return false;
		} else if (!exportLetterofcredit.equals(other.exportLetterofcredit))
			return false;
		if (finaceUser == null) {
			if (other.finaceUser != null)
				return false;
		} else if (!finaceUser.equals(other.finaceUser))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (importLetterofcredit == null) {
			if (other.importLetterofcredit != null)
				return false;
		} else if (!importLetterofcredit.equals(other.importLetterofcredit))
			return false;
		if (operationUser == null) {
			if (other.operationUser != null)
				return false;
		} else if (!operationUser.equals(other.operationUser))
			return false;
		if (paymentMethod == null) {
			if (other.paymentMethod != null)
				return false;
		} else if (!paymentMethod.equals(other.paymentMethod))
			return false;
		if (paymentStage == null) {
			if (other.paymentStage != null)
				return false;
		} else if (!paymentStage.equals(other.paymentStage))
			return false;
		if (sendDate == null) {
			if (other.sendDate != null)
				return false;
		} else if (!sendDate.equals(other.sendDate))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (transferRef == null) {
			if (other.transferRef != null)
				return false;
		} else if (!transferRef.equals(other.transferRef))
			return false;
		if (transferType == null) {
			if (other.transferType != null)
				return false;
		} else if (!transferType.equals(other.transferType))
			return false;
		if (notes == null) {
			if (other.notes != null)
				return false;
		} else if (!notes.equals(other.notes))
			return false;
		return true;
	}

}
