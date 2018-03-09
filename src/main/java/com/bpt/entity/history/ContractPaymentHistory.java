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
import com.bpt.entity.ContractPayment;

/**
 * The persistent class for the contract_cost database table.
 * 
 */
@Entity
@Table(name = "contract_payment_history")
public class ContractPaymentHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	private String detail;

	@Column(name = "payment_ref")
	private String paymentRef;

	@Column(name = "payment_term")
	private Integer paymentTermId;

	@Column(name = "request_user")
	private Integer requester;

	@Column(name = "payment_status")
	private Integer paymentStatusId;

	@Column(name = "currency")
	private Integer currencyId;

	@Column(name = "bank_account")
	private Integer bankAccountId;

	@Column(name = "lc")
	private Integer lcId;

	@Temporal(TemporalType.DATE)
	@Column(name = "payment_due_date")
	private Date paymentDueDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "request_payment_date")
	private Date requestPaymentDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "payment_date")
	private Date paymentDate;

	@Column(name = "counterparty")
	private Integer counterpartyId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "payment_role_id")
	private Integer payRoleId;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "contract_payment_id")
	private Integer contractPaymentId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "payment_party")
	private String paymentParty;

	public ContractPaymentHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getPaymentRef() {
		return paymentRef;
	}

	public void setPaymentRef(String paymentRef) {
		this.paymentRef = paymentRef;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public Integer getPaymentTermId() {
		return paymentTermId;
	}

	public void setPaymentTermId(Integer paymentTermId) {
		this.paymentTermId = paymentTermId;
	}

	public Integer getRequester() {
		return requester;
	}

	public void setRequester(Integer requester) {
		this.requester = requester;
	}

	public Integer getPaymentStatusId() {
		return paymentStatusId;
	}

	public void setPaymentStatusId(Integer paymentStatusId) {
		this.paymentStatusId = paymentStatusId;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getBankAccountId() {
		return bankAccountId;
	}

	public void setBankAccountId(Integer bankAccountId) {
		this.bankAccountId = bankAccountId;
	}

	public Integer getLcId() {
		return lcId;
	}

	public void setLcId(Integer lcId) {
		this.lcId = lcId;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Date getRequestPaymentDate() {
		return requestPaymentDate;
	}

	public void setRequestPaymentDate(Date requestPaymentDate) {
		this.requestPaymentDate = requestPaymentDate;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Integer updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getPayRoleId() {
		return payRoleId;
	}

	public void setPayRoleId(Integer payRoleId) {
		this.payRoleId = payRoleId;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getContractPaymentId() {
		return contractPaymentId;
	}

	public void setContractPaymentId(Integer contractPaymentId) {
		this.contractPaymentId = contractPaymentId;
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

	public String getPaymentParty() {
		return paymentParty;
	}

	public void setPaymentParty(String paymentParty) {
		this.paymentParty = paymentParty;
	}

	@Override
	public void paste(Object obj) {
		ContractPayment contractPayment = (ContractPayment) obj;
		this.amount = contractPayment.getAmount();
		if (contractPayment.getBankAccount() != null) {
			this.bankAccountId = contractPayment.getBankAccount().getId();
		} else {
			this.bankAccountId = null;
		}
		if (contractPayment.getContractId() != null) {
			this.contractId = contractPayment.getContractId();
		} else {
			this.contractId = null;
		}
		this.contractPaymentId = contractPayment.getId();
		if (contractPayment.getCounterparty() != null) {
			this.counterpartyId = contractPayment.getCounterparty().getId();
		} else {
			this.counterpartyId = null;
		}
		if (contractPayment.getCreateBy() != null) {
			this.createBy = contractPayment.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.createTime = contractPayment.getCreateTime();
		if (contractPayment.getCurrency() != null) {
			this.currencyId = contractPayment.getCurrency().getId();
		} else {
			this.currencyId = null;
		}
		this.detail = contractPayment.getDetail();
		if (contractPayment.getLc() != null) {
			this.lcId = contractPayment.getLc().getId();
		} else {
			this.lcId = null;
		}
		this.paymentDate = contractPayment.getPaymentDate();
		this.paymentDueDate = contractPayment.getPaymentDueDate();
		this.paymentRef = contractPayment.getPaymentRef();
		if (contractPayment.getPaymentStatus() != null) {
			this.paymentStatusId = contractPayment.getPaymentStatus().getId();
		} else {
			this.paymentStatusId = null;
		}
		if (contractPayment.getPaymentTerm() != null) {
			this.paymentTermId = contractPayment.getPaymentTerm().getId();
		} else {
			this.paymentTermId = null;
		}
		if (contractPayment.getPayRole() != null) {
			this.payRoleId = contractPayment.getPayRole().getId();
		} else {
			this.payRoleId = null;
		}
		if (contractPayment.getRequester() != null) {
			this.requester = contractPayment.getRequester().getId();
		} else {
			this.requester = null;
		}
		if (contractPayment.getUpdateBy() != null) {
			this.updateBy = contractPayment.getUpdateBy().getId();
		} else {
			this.updateBy = null;
		}
		this.updateTime = contractPayment.getUpdateTime();
		this.paymentParty = contractPayment.getPaymentParty();
	}

}