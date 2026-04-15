package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;
import com.bpt.listener.ContractPaymentListener;

/**
 * The persistent class for the contract_cost database table.
 *
 */
@Entity
@Table(name = "contract_payment")
@EntityListeners({ ContractPaymentListener.class })
@NamedQuery(name = "ContractPayment.findAll", query = "SELECT c FROM ContractPayment c")
public class ContractPayment implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	private String detail;

	@Column(name = "payment_ref")
	private String paymentRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_term")
	private Item paymentTerm;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "request_user")
	private User requester;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_status")
	private Item paymentStatus;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency")
	private Item currency;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank_account")
	private BankAccount bankAccount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc")
	private Letterofcredit lc;

	@Temporal(TemporalType.DATE)
	@Column(name = "payment_due_date")
	private Date paymentDueDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "request_payment_date")
	private Date requestPaymentDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "payment_date")
	private Date paymentDate;

	// bi-directional many-to-one association to Company
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty")
	private Company Counterparty;

	// 2017-02-14 BE-33
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_time")
	private Date createTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_role_id")
	private Item payRole;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "payment_party")
	private String paymentParty;
	

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "finace_payment_term")
	private Item finacePaymentTerm;
	
	@Column(name = "fx_amount")
	private BigDecimal fxAmount;
	
	@Column(name = "fx_rate")
	private BigDecimal fxRate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "fx_type")
	private Item fxType;
	
	@Column(name = "cp_account_id")
	private Integer cpAccountId;
	
	@Transient
	private BankAccount cpAccount;

	public ContractPayment() {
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

	public Item getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(Item paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public User getRequester() {
		return requester;
	}

	public void setRequester(User requester) {
		this.requester = requester;
	}

	public Item getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(Item paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public BankAccount getBankAccount() {
		return bankAccount;
	}

	public void setBankAccount(BankAccount bankAccount) {
		this.bankAccount = bankAccount;
	}

	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Company getCounterparty() {
		return Counterparty;
	}

	public void setCounterparty(Company counterparty) {
		Counterparty = counterparty;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Item getPayRole() {
		return payRole;
	}

	public void setPayRole(Item payRole) {
		this.payRole = payRole;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Date getRequestPaymentDate() {
		return requestPaymentDate;
	}

	public void setRequestPaymentDate(Date requestPaymentDate) {
		this.requestPaymentDate = requestPaymentDate;
	}

	public String getPaymentParty() {
		return paymentParty;
	}

	public void setPaymentParty(String paymentParty) {
		this.paymentParty = paymentParty;
	}

	public Item getFinacePaymentTerm() {
		return finacePaymentTerm;
	}

	public void setFinacePaymentTerm(Item finacePaymentTerm) {
		this.finacePaymentTerm = finacePaymentTerm;
	}
	
	

	public BigDecimal getFxAmount() {
		return fxAmount;
	}

	public void setFxAmount(BigDecimal fxAmount) {
		this.fxAmount = fxAmount;
	}

	public BigDecimal getFxRate() {
		return fxRate;
	}

	public void setFxRate(BigDecimal fxRate) {
		this.fxRate = fxRate;
	}

	public Item getFxType() {
		return fxType;
	}

	public void setFxType(Item fxType) {
		this.fxType = fxType;
	}

	
	
	public Integer getCpAccountId() {
		return cpAccountId;
	}

	public void setCpAccountId(Integer cpAccountId) {
		this.cpAccountId = cpAccountId;
	}

	public BankAccount getCpAccount() {
		return cpAccount;
	}

	public void setCpAccount(BankAccount cpAccount) {
		this.cpAccount = cpAccount;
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
		ContractPayment other = (ContractPayment) obj;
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
		ContractPayment other = (ContractPayment) obj;
		if (Counterparty == null) {
			if (other.Counterparty != null)
				return false;
		} else if (!Counterparty.equals(other.Counterparty))
			return false;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (bankAccount == null) {
			if (other.bankAccount != null)
				return false;
		} else if (!bankAccount.equals(other.bankAccount))
			return false;
		if (contractId == null) {
			if (other.contractId != null)
				return false;
		} else if (!contractId.equals(other.contractId))
			return false;
		if (createBy == null) {
			if (other.createBy != null)
				return false;
		} else if (!createBy.equals(other.createBy))
			return false;
		if (createTime == null) {
			if (other.createTime != null)
				return false;
		} else if (!createTime.equals(other.createTime))
			return false;
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (detail == null) {
			if (other.detail != null)
				return false;
		} else if (!detail.equals(other.detail))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (lc == null) {
			if (other.lc != null)
				return false;
		} else if (!lc.equals(other.lc))
			return false;
		if (payRole == null) {
			if (other.payRole != null)
				return false;
		} else if (!payRole.equals(other.payRole))
			return false;
		if (paymentDate == null) {
			if (other.paymentDate != null)
				return false;
		} else if (!paymentDate.equals(other.paymentDate))
			return false;
		if (paymentDueDate == null) {
			if (other.paymentDueDate != null)
				return false;
		} else if (!paymentDueDate.equals(other.paymentDueDate))
			return false;
		if (paymentRef == null) {
			if (other.paymentRef != null)
				return false;
		} else if (!paymentRef.equals(other.paymentRef))
			return false;
		if (paymentStatus == null) {
			if (other.paymentStatus != null)
				return false;
		} else if (!paymentStatus.equals(other.paymentStatus))
			return false;

		if (paymentTerm == null) {
			if (other.paymentTerm != null)
				return false;
		} else if (!paymentTerm.equals(other.paymentTerm))
			return false;
		if (requester == null) {
			if (other.requester != null)
				return false;
		} else if (!requester.equals(other.requester))
			return false;
		if (updateBy == null) {
			if (other.updateBy != null)
				return false;
		} else if (!updateBy.equals(other.updateBy))
			return false;
		if (updateTime == null) {
			if (other.updateTime != null)
				return false;
		} else if (!updateTime.equals(other.updateTime))
			return false;
		if (paymentParty == null) {
			if (other.paymentParty != null)
				return false;
		} else if (!paymentParty.equals(other.paymentParty))
			return false;
		
		return true;
	}

}