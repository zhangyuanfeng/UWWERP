package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.TrustReceipt;

@Entity
@Table(name = "trust_receipt_history")
public class TrustReceiptHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "lc_id")
	private Integer letterOfCreditId;

	@Column(name = "tr_status")
	private Integer statusId;

	@Column(name = "account_id")
	private Integer bankAccountId;

	private BigDecimal amount;

	@Column(name = "currency_id")
	private Integer currencyId;

	@Column(name = "usage_date")
	private Date usageDate;

	@Column(name = "expire_date")
	private Date expireDate;

	@Column(name = "create_by")
	private Integer createUser;

	@Column(name = "create_date")
	private Date createDate;

	@Column(name = "update_by")
	private Integer updateUser;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "trust_receipt_id")
	private Integer trustReceiptId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "contract_payment_id")
	private Integer contractPaymentId;

	@Column(name = "settled_amt")
	private BigDecimal settledAmt;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "settle_date")
	private Date settleDate;

	@ManyToOne
	@JoinColumn(name = "contract_invoice_id")
	private ContractInvoice contractInvoice;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getLetterOfCreditId() {
		return letterOfCreditId;
	}

	public void setLetterOfCreditId(Integer letterOfCreditId) {
		this.letterOfCreditId = letterOfCreditId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getBankAccountId() {
		return bankAccountId;
	}

	public void setBankAccountId(Integer bankAccountId) {
		this.bankAccountId = bankAccountId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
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

	public Integer getTrustReceiptId() {
		return trustReceiptId;
	}

	public void setTrustReceiptId(Integer trustReceiptId) {
		this.trustReceiptId = trustReceiptId;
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

	public Integer getContractPaymentId() {
		return contractPaymentId;
	}

	public void setContractPaymentId(Integer contractPaymentId) {
		this.contractPaymentId = contractPaymentId;
	}

	public BigDecimal getSettledAmt() {
		return settledAmt;
	}

	public void setSettledAmt(BigDecimal settledAmt) {
		this.settledAmt = settledAmt;
	}

	public Date getSettleDate() {
		return settleDate;
	}

	public void setSettleDate(Date settleDate) {
		this.settleDate = settleDate;
	}

	public ContractInvoice getContractInvoice() {
		return contractInvoice;
	}

	public void setContractInvoice(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
	}

	@Override
	public void paste(Object obj) {
		TrustReceipt trustReceipt = (TrustReceipt) obj;
		if (trustReceipt.getLetterOfCredit() != null) {
			this.letterOfCreditId = trustReceipt.getLetterOfCredit().getId();
		}
		if (trustReceipt.getStatus() != null) {
			this.statusId = trustReceipt.getStatus().getId();
		}
		if (trustReceipt.getBankAccount() != null) {
			this.bankAccountId = trustReceipt.getBankAccount().getId();
		}
		this.amount = trustReceipt.getAmount();
		if (trustReceipt.getCurrency() != null) {
			this.currencyId = trustReceipt.getCurrency().getId();
		}
		this.usageDate = trustReceipt.getUsageDate();
		this.expireDate = trustReceipt.getExpireDate();
		if (trustReceipt.getCreateUser() != null) {
			this.createUser = trustReceipt.getCreateUser().getId();
		}
		this.createDate = trustReceipt.getCreateDate();
		if (trustReceipt.getUpdateUser() != null) {
			this.updateUser = trustReceipt.getUpdateUser().getId();
		}
		this.updateTime = trustReceipt.getUpdateDate();
		this.trustReceiptId = trustReceipt.getId();
		this.settledAmt = trustReceipt.getSettledAmt();

		if (trustReceipt.getContractPayment() == null)
			this.contractPaymentId = null;
		else
			this.contractPaymentId = trustReceipt.getContractPayment().getId();

		this.settleDate = trustReceipt.getSettleDate();
		this.contractInvoice = trustReceipt.getContractInvoice();
	}

}
