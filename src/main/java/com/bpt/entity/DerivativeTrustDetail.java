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
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * The persistent class for the derivative_transaction database table.
 *
 */
@Entity
@Table(name = "derivative_trust_detail")
public class DerivativeTrustDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trust_id")
	private DerivativeTrust derivativeTrust;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@Column(name = "trust_total_amount")
	private BigDecimal trustTotalAmount;
	
	@Column(name = "manage_fee")
	private BigDecimal manageFee;
	
	@Column(name = "trust_fee")
	private BigDecimal trustFee;
	
	@Column(name = "outsourcing_fee")
	private BigDecimal outsourcingFee;
	
	@Column(name = "gc_amount")
	private BigDecimal gcAmount;
	
	@Column(name = "leverage")
	private BigDecimal leverage;
	
	@Column(name = "deposit")
	private BigDecimal deposit;
	
	public DerivativeTrustDetail() {
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId() {
		// TODO Auto-generated method stub
		return id;
	}

	public DerivativeTrust getDerivativeTrust() {
		return derivativeTrust;
	}

	public void setDerivativeTrust(DerivativeTrust derivativeTrust) {
		this.derivativeTrust = derivativeTrust;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public BigDecimal getTrustTotalAmount() {
		return trustTotalAmount;
	}

	public void setTrustTotalAmount(BigDecimal trustTotalAmount) {
		this.trustTotalAmount = trustTotalAmount;
	}

	public BigDecimal getManageFee() {
		return manageFee;
	}

	public void setManageFee(BigDecimal manageFee) {
		this.manageFee = manageFee;
	}

	public BigDecimal getTrustFee() {
		return trustFee;
	}

	public void setTrustFee(BigDecimal trustFee) {
		this.trustFee = trustFee;
	}

	public BigDecimal getOutsourcingFee() {
		return outsourcingFee;
	}

	public void setOutsourcingFee(BigDecimal outsourcingFee) {
		this.outsourcingFee = outsourcingFee;
	}

	public BigDecimal getGcAmount() {
		return gcAmount;
	}

	public void setGcAmount(BigDecimal gcAmount) {
		this.gcAmount = gcAmount;
	}

	public BigDecimal getLeverage() {
		return leverage;
	}

	public void setLeverage(BigDecimal leverage) {
		this.leverage = leverage;
	}

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	
}