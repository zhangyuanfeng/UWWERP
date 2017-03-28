package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


@Entity
@Table(name="bank_credit_limit")
@NamedQuery(name="BankCreditLimit.findAll", query="SELECT c FROM BankCreditLimit c")
public class BankCreditLimit implements Serializable {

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
	
	
	public BankCreditLimit(){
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

	
}
