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
import com.bpt.entity.BankCreditLimitAjust;

@Entity
@Table(name = "bank_credit_limit_adjust_history")
public class BankCreditLimitAjustHistory implements BaseEntityHistory {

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

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_start_time")
	private Date effectiveStartTime;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_end_time")
	private Date effectiveEndTime;

	@Column(name = "bank_credit_limit_adjust_id")
	private Integer bankCreditLimitAjustId;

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

	public Date getEffectiveStartTime() {
		return effectiveStartTime;
	}

	public void setEffectiveStartTime(Date effectiveStartTime) {
		this.effectiveStartTime = effectiveStartTime;
	}

	public Date getEffectiveEndTime() {
		return effectiveEndTime;
	}

	public void setEffectiveEndTime(Date effectiveEndTime) {
		this.effectiveEndTime = effectiveEndTime;
	}

	public Integer getBankCreditLimitAjustId() {
		return bankCreditLimitAjustId;
	}

	public void setBankCreditLimitAjustId(Integer bankCreditLimitAjustId) {
		this.bankCreditLimitAjustId = bankCreditLimitAjustId;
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
		BankCreditLimitAjust bankCreditLimitAjust = (BankCreditLimitAjust) obj;
		this.bankCreditLimitAjustId = bankCreditLimitAjust.getId();
		this.amount = bankCreditLimitAjust.getAmount();
		if (bankCreditLimitAjust.getBankaccount() != null) {
			this.bankAccountId = bankCreditLimitAjust.getBankaccount().getId();
		} else {
			this.bankAccountId = null;
		}
		if (bankCreditLimitAjust.getBankCreditType() != null) {
			this.bankCreditTypeId = bankCreditLimitAjust.getBankCreditType().getId();
		} else {
			this.bankCreditTypeId = null;
		}
		if (bankCreditLimitAjust.getCurrencyId() != null) {
			this.currencyId = bankCreditLimitAjust.getCurrencyId().getId();
		} else {
			this.currencyId = null;
		}
		this.effectiveStartTime = bankCreditLimitAjust.getEffectiveStartTime();
		this.effectiveEndTime = bankCreditLimitAjust.getEffectiveEndTime();
	}

}
