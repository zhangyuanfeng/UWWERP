package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@Entity
@Table(name = "trust_receipt")
@NamedQuery(name = "TrustReceipt.findAll", query = "SELECT t FROM TrustReceipt t")
public class TrustReceipt implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "lc_id")
	private Letterofcredit letterOfCredit;

	@ManyToOne
	@JoinColumn(name = "tr_status")
	private Item status;

	@ManyToOne
	@JoinColumn(name = "account_id")
	private BankAccount bankAccount;

	private BigDecimal amount;

	@ManyToOne
	@JoinColumn(name = "currency_id")
	private Item currency;

	@Column(name = "usage_date")
	private Date usageDate;

	@Column(name = "expire_date")
	private Date expireDate;

	@ManyToOne
	@JoinColumn(name = "create_by")
	private User createUser;

	@Column(name = "create_date")
	private Date createDate;

	@ManyToOne
	@JoinColumn(name = "update_by")
	private User updateUser;

	@Column(name = "update_time")
	private Date updateDate;

	@Column(name = "settled_amt")
	private BigDecimal settledAmt;

	@Transient
	private BigDecimal settlingAmt;

	@OneToOne
	@JoinColumn(name = "contract_payment_id")
	private ContractPayment contractPayment;

	@Column(name = "settle_date")
	private Date settleDate;
	
	@ManyToOne
	@JoinColumn(name = "expire_date_type")
	private Item expireDateType;
	
	@Column(name = "expirt_date_number")
	private Integer expireDateNumber;

	@Column(name = "expire_event_date")
	private Date expireEventDate;
	
	@ManyToOne
	@JoinColumn(name = "contract_invoice_id")
	private ContractInvoice contractInvoice;
	
	public ContractInvoice getContractInvoice() {
		return contractInvoice;
	}

	public void setContractInvoice(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
	}

	public BigDecimal getSettlingAmt() {
		return settlingAmt == null
				? this.amount.subtract(this.settledAmt == null ? new BigDecimal("0") : this.settledAmt)
				: settlingAmt;
	}

	public void setSettlingAmt(BigDecimal settlingAmt) {
		this.settlingAmt = settlingAmt;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Letterofcredit getLetterOfCredit() {
		return letterOfCredit;
	}

	public void setLetterOfCredit(Letterofcredit letterOfCredit) {
		this.letterOfCredit = letterOfCredit;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public BankAccount getBankAccount() {
		return bankAccount;
	}

	public void setBankAccount(BankAccount bankAccount) {
		this.bankAccount = bankAccount;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public Date getUsageDate() {
		return usageDate;
	}

	public void setUsageDate(Date usageDate) {
		this.usageDate = usageDate;
	}

	public Date getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}

	public User getCreateUser() {
		return createUser;
	}

	public void setCreateUser(User createUser) {
		this.createUser = createUser;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public User getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(User updateUser) {
		this.updateUser = updateUser;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public BigDecimal getSettledAmt() {
		return settledAmt == null ? new BigDecimal("0") : settledAmt;
	}

	public void setSettledAmt(BigDecimal settledAmt) {
		this.settledAmt = settledAmt;
	}

	public ContractPayment getContractPayment() {
		return contractPayment;
	}

	public void setContractPayment(ContractPayment contractPayment) {
		this.contractPayment = contractPayment;
	}

	public Date getSettleDate() {
		return settleDate;
	}

	public void setSettleDate(Date settleDate) {
		this.settleDate = settleDate;
	}

	
	
	public Item getExpireDateType() {
		return expireDateType;
	}

	public void setExpireDateType(Item expireDateType) {
		this.expireDateType = expireDateType;
	}

	public Integer getExpireDateNumber() {
		return expireDateNumber;
	}

	public void setExpireDateNumber(Integer expireDateNumber) {
		this.expireDateNumber = expireDateNumber;
	}
	
	

	public Date getExpireEventDate() {
		return expireEventDate;
	}

	public void setExpireEventDate(Date expireEventDate) {
		this.expireEventDate = expireEventDate;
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
		TrustReceipt other = (TrustReceipt) obj;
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
		TrustReceipt other = (TrustReceipt) obj;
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
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (expireDate == null) {
			if (other.expireDate != null)
				return false;
		} else if (!expireDate.equals(other.expireDate))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (letterOfCredit == null) {
			if (other.letterOfCredit != null)
				return false;
		} else if (!letterOfCredit.equals(other.letterOfCredit))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (updateDate == null) {
			if (other.updateDate != null)
				return false;
		} else if (!updateDate.equals(other.updateDate))
			return false;
		if (updateUser == null) {
			if (other.updateUser != null)
				return false;
		} else if (!updateUser.equals(other.updateUser))
			return false;
		if (usageDate == null) {
			if (other.usageDate != null)
				return false;
		} else if (!usageDate.equals(other.usageDate))
			return false;

		if (settledAmt == null) {
			if (other.settledAmt != null)
				return false;
		} else if (!settledAmt.equals(other.settledAmt))
			return false;

		if (contractPayment == null) {
			if (other.contractPayment != null)
				return false;
		} else if (!contractPayment.equals(other.contractPayment))
			return false;

		if (settleDate == null) {
			if (other.settleDate != null)
				return false;
		} else if (!settleDate.equals(other.settleDate))
			return false;

		return true;
	}

}
