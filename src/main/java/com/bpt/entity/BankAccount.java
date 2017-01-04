package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.List;


/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name="bank_account")
@NamedQuery(name="BankAccount.findAll", query="SELECT c FROM BankAccount c")
public class BankAccount implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="company")
	private Company company;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bank")
	private Company bank;
	
	@Column(name="account_no")
	private String accountNo;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="account_type")
	private Item companyTypeId;

	public BankAccount() {
	}


	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(unique=true, nullable=false)
	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}


	public Company getCompany() {
		return company;
	}


	public void setCompany(Company company) {
		this.company = company;
	}


	public Company getBank() {
		return bank;
	}


	public void setBank(Company bank) {
		this.bank = bank;
	}


	public String getAccountNo() {
		return accountNo;
	}


	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}


	public Item getCompanyTypeId() {
		return companyTypeId;
	}


	public void setCompanyTypeId(Item companyTypeId) {
		this.companyTypeId = companyTypeId;
	}



}