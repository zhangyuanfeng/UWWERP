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

/**
 * The persistent class for the derivative_transaction database table.
 *
 */
@Entity
@Table(name = "derivative_trust")
@NamedQuery(name = "DerivativeTrust.findAll", query = "SELECT d FROM DerivativeTrust d")
public class DerivativeTrust implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_id")
	private DerivativeAccount derivativeAccount;
	
	@Column(name = "trust_name")
	private String trustName;

	@Column(name = "trust_code")
	private String trustCode;
	
	@Column(name = "initial_amount")
	private BigDecimal initialAmount;
	
	@Column(name = "initial_future_amount")
	private BigDecimal initialFutureAmount;
	
	@Column(name = "initial_other_amount")
	private BigDecimal initialOtherAmount;
	
	@Column(name = "intital_quantity")
	private BigDecimal intitalQuantity;
	
	@Column(name = "manage_fee_rate")
	private BigDecimal manageFeeRate;
	
	@Column(name = "trust_fee_rate")
	private BigDecimal trustFeeRate;
	
	@Column(name = "outsourcing_fee_rate")
	private BigDecimal outsourcingFeeRate;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "intital_date")
	private Date intitalDate;
	
	public DerivativeTrust() {
	}

	

	public DerivativeAccount getDerivativeAccount() {
		return derivativeAccount;
	}



	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}



	public String getTrustName() {
		return trustName;
	}



	public void setTrustName(String trustName) {
		this.trustName = trustName;
	}



	public String getTrustCode() {
		return trustCode;
	}



	public void setTrustCode(String trustCode) {
		this.trustCode = trustCode;
	}



	public BigDecimal getInitialAmount() {
		return initialAmount;
	}



	public void setInitialAmount(BigDecimal initialAmount) {
		this.initialAmount = initialAmount;
	}



	public BigDecimal getInitialFutureAmount() {
		return initialFutureAmount;
	}



	public void setInitialFutureAmount(BigDecimal initialFutureAmount) {
		this.initialFutureAmount = initialFutureAmount;
	}



	public BigDecimal getInitialOtherAmount() {
		return initialOtherAmount;
	}



	public void setInitialOtherAmount(BigDecimal initialOtherAmount) {
		this.initialOtherAmount = initialOtherAmount;
	}



	public BigDecimal getIntitalQuantity() {
		return intitalQuantity;
	}



	public void setIntitalQuantity(BigDecimal intitalQuantity) {
		this.intitalQuantity = intitalQuantity;
	}



	public BigDecimal getManageFeeRate() {
		return manageFeeRate;
	}



	public void setManageFeeRate(BigDecimal manageFeeRate) {
		this.manageFeeRate = manageFeeRate;
	}



	public BigDecimal getTrustFeeRate() {
		return trustFeeRate;
	}



	public void setTrustFeeRate(BigDecimal trustFeeRate) {
		this.trustFeeRate = trustFeeRate;
	}



	public BigDecimal getOutsourcingFeeRate() {
		return outsourcingFeeRate;
	}



	public void setOutsourcingFeeRate(BigDecimal outsourcingFeeRate) {
		this.outsourcingFeeRate = outsourcingFeeRate;
	}



	public Date getIntitalDate() {
		return intitalDate;
	}



	public void setIntitalDate(Date intitalDate) {
		this.intitalDate = intitalDate;
	}



	public void setId(Integer id) {
		this.id = id;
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
		DerivativeTrust other = (DerivativeTrust) obj;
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
		DerivativeTrust other = (DerivativeTrust) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (derivativeAccount == null) {
			if (other.derivativeAccount != null)
				return false;
		} else if (!derivativeAccount.equals(other.derivativeAccount))
			return false;
		return true;
	}


	@Override
	public Integer getId() {
		// TODO Auto-generated method stub
		return id;
	}

}