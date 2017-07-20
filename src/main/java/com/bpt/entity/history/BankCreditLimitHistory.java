package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BankCreditLimit;

@Entity
@Table(name = "bank_credit_limit_history")
public class BankCreditLimitHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@Column(name = "bank_account_id")
	private Integer bankAccountId;

	@Column(name = "bank_credit_type_id")
	private Integer bankCreditTypeId;

	private BigDecimal amount;

	@Column(name = "currency_id")
	private Integer currencyId;

	@Column(name = "bank_credit_limit_id")
	private Integer bankCreditLimitId;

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

	public Integer getBankAccountId() {
		return bankAccountId;
	}

	public void setBankAccountId(Integer bankAccountId) {
		this.bankAccountId = bankAccountId;
	}

	public Integer getBankCreditTypeId() {
		return bankCreditTypeId;
	}

	public void setBankCreditTypeId(Integer bankCreditTypeId) {
		this.bankCreditTypeId = bankCreditTypeId;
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

	public Integer getBankCreditLimitId() {
		return bankCreditLimitId;
	}

	public void setBankCreditLimitId(Integer bankCreditLimitId) {
		this.bankCreditLimitId = bankCreditLimitId;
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
		BankCreditLimit bankCreditLimit = (BankCreditLimit) obj;
		if (bankCreditLimit.getBankaccount() != null) {
			this.bankAccountId = bankCreditLimit.getBankaccount().getId();
		} else {
			this.bankAccountId = null;
		}
		if (bankCreditLimit.getBankCreditType() != null) {
			this.bankCreditTypeId = bankCreditLimit.getBankCreditType().getId();
		} else {
			this.bankCreditTypeId = null;
		}
		this.amount = bankCreditLimit.getAmount();
		if (bankCreditLimit.getCurrencyId() != null) {
			this.currencyId = bankCreditLimit.getCurrencyId().getId();
		} else {
			this.currencyId = null;
		}
		this.bankCreditLimitId = bankCreditLimit.getId();
	}

}
