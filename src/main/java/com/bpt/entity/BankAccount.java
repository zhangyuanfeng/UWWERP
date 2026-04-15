package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "bank_account")
@NamedQuery(name = "BankAccount.findAll", query = "SELECT c FROM BankAccount c")
public class BankAccount implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "company")
	private Company company;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bank")
	private Company bank;

	@Column(name = "account_no")
	private String accountNo;

	@Column(name = "swiftcode")
	private String swiftCode;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_ccy_type")
	private Item accountCcyType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_type")
	private Item accountType;

	@Column(name = "ufida_account_code")
	private String ufidaAccountCode;

	@Column(name = "ufida_account_name")
	private String ufidaAccountName;
	
	@Column(name = "transfer_bank")
	private String transferBank;

	public BankAccount() {
	}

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

	public String getSwiftCode() {
		return swiftCode;
	}

	public void setSwiftCode(String swiftCode) {
		this.swiftCode = swiftCode;
	}

	public String getUfidaAccountCode() {
		return ufidaAccountCode;
	}

	public void setUfidaAccountCode(String ufidaAccountCode) {
		this.ufidaAccountCode = ufidaAccountCode;
	}

	public String getUfidaAccountName() {
		return ufidaAccountName;
	}

	public void setUfidaAccountName(String ufidaAccountName) {
		this.ufidaAccountName = ufidaAccountName;
	}

	public void setAccountCcyType(Item accountCcyType) {
		this.accountCcyType = accountCcyType;
	}

	public Item getAccountCcyType() {
		return accountCcyType;
	}

	public Item getAccountType() {
		return accountType;
	}

	public void setAccountType(Item accountType) {
		this.accountType = accountType;
	}
	
	
	public String getTransferBank() {
		return transferBank;
	}

	public void setTransferBank(String transferBank) {
		this.transferBank = transferBank;
	}
	
	@Override
	public String toString() {
		String accountInfo = "";
		
		accountInfo += "Bank: "+ bank.getCompanyName()+ "; ";
		if(swiftCode!=null)
			accountInfo += "Swift: "+swiftCode+"; ";
		accountInfo += "Account: "+accountNo+"; ";
		if(transferBank!=null&&!transferBank.equalsIgnoreCase(""))
			accountInfo += "中转行: "+transferBank+"; ";
		accountInfo += "Currency: "+accountCcyType.getName();
		
		return accountInfo;
	}

	@Override
	public int hashCode() {
		final int prime = 32;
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
		BankAccount other = (BankAccount) obj;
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
		BankAccount other = (BankAccount) obj;
		if (accountNo == null) {
			if (other.accountNo != null)
				return false;
		} else if (!accountNo.equals(other.accountNo))
			return false;
		if (accountCcyType == null) {
			if (other.accountCcyType != null)
				return false;
		} else if (!accountCcyType.equals(other.accountCcyType))
			return false;
		if (accountType == null) {
			if (other.accountType != null)
				return false;
		} else if (!accountType.equals(other.accountType))
			return false;
		if (bank == null) {
			if (other.bank != null)
				return false;
		} else if (!bank.equals(other.bank))
			return false;
		if (company == null) {
			if (other.company != null)
				return false;
		} else if (!company.equals(other.company))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (swiftCode == null) {
			if (other.swiftCode != null)
				return false;
		} else if (!swiftCode.equals(other.swiftCode))
			return false;
		return true;
	}

}