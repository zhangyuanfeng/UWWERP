package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;


@Entity
@Table(name="bank_credit_limit_adjust")
@NamedQuery(name="BankCreditLimitAjust.findAll", query="SELECT c FROM BankCreditLimitAjust c")
public class BankCreditLimitAjust implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true,nullable=false)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bank_account_id")
	private BankAccount bankaccount;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bank_credit_type_id")
	private Item bankCreditType;
	
	private Double amount;
	
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency_id")
	private Item currencyId;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "effective_start_time")
	private Date effectiveStartTime;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_end_time")
	private Date effectiveEndTime;
	
	
	public BankCreditLimitAjust(){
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


	public Double getAmount() {
		return amount;
	}


	public void setAmount(Double amount) {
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
	
	
	
}
