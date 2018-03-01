package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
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

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@Entity
@Table(name = "bank_credit_limit_adjust")
@NamedQuery(name = "BankCreditLimitAjust.findAll", query = "SELECT c FROM BankCreditLimitAjust c")
public class BankCreditLimitAjust implements Serializable, BaseEntity {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank_account_id")
	private BankAccount bankaccount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank_credit_type_id")
	private Item bankCreditType;

	private BigDecimal amount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency_id")
	private Item currencyId;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_start_time")
	private Date effectiveStartTime;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_end_time")
	private Date effectiveEndTime;

	public BankCreditLimitAjust() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BankAccount getBankaccount() {
		return bankaccount;
	}

	public void setBankaccount(BankAccount bankaccount) {
		this.bankaccount = bankaccount;
	}

	public Item getBankCreditType() {
		return bankCreditType;
	}

	public void setBankCreditType(Item bankCreditType) {
		this.bankCreditType = bankCreditType;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Item getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Item currencyId) {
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
		BankCreditLimitAjust other = (BankCreditLimitAjust) obj;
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
		BankCreditLimitAjust other = (BankCreditLimitAjust) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (bankCreditType == null) {
			if (other.bankCreditType != null)
				return false;
		} else if (!bankCreditType.equals(other.bankCreditType))
			return false;
		if (bankaccount == null) {
			if (other.bankaccount != null)
				return false;
		} else if (!bankaccount.equals(other.bankaccount))
			return false;
		if (currencyId == null) {
			if (other.currencyId != null)
				return false;
		} else if (!currencyId.equals(other.currencyId))
			return false;
		if (effectiveEndTime == null) {
			if (other.effectiveEndTime != null)
				return false;
		} else if (!effectiveEndTime.equals(other.effectiveEndTime))
			return false;
		if (effectiveStartTime == null) {
			if (other.effectiveStartTime != null)
				return false;
		} else if (!effectiveStartTime.equals(other.effectiveStartTime))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
