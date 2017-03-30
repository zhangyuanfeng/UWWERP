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

@Entity
@Table(name = "bl_transfer")
public class BLTransfer {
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

}
