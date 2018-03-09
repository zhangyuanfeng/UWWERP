package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BankAccount;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "bank_account_history")
public class BankAccountHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@Column(name = "company")
	private Integer company;

	@Column(name = "bank")
	private Integer bank;

	@Column(name = "account_no")
	private String accountNo;

	@Column(name = "swiftcode")
	private String swiftCode;

	@Column(name = "account_type")
	private Integer accountType;

	@Column(name = "account_ccy_type")
	private Integer accountCcyType;

	@Column(name = "bank_account_id")
	private Integer bankAccountId;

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

	public Integer getCompany() {
		return company;
	}

	public void setCompany(Integer company) {
		this.company = company;
	}

	public Integer getBank() {
		return bank;
	}

	public void setBank(Integer bank) {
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

	public Integer getAccountCcyType() {
		return accountCcyType;
	}

	public void setAccountCcyType(Integer accountCcyType) {
		this.accountCcyType = accountCcyType;
	}

	public Integer getAccountType() {
		return accountType;
	}

	public void setAccountType(Integer accountType) {
		this.accountType = accountType;
	}

	public Integer getBankAccountId() {
		return bankAccountId;
	}

	public void setBankAccountId(Integer bankAccountId) {
		this.bankAccountId = bankAccountId;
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
		BankAccount bankAccount = (BankAccount) obj;
		this.bankAccountId = bankAccount.getId();
		this.accountNo = bankAccount.getAccountNo();
		if (bankAccount.getAccountType() != null) {
			this.accountType = bankAccount.getAccountType().getId();
		}
		if (bankAccount.getCompany() != null) {
			this.company = bankAccount.getCompany().getId();
		} else {
			this.company = null;
		}
		if (bankAccount.getBank() != null) {
			this.bank = bankAccount.getBank().getId();
		} else {
			this.bank = null;
		}
		if (bankAccount.getAccountCcyType() != null)
			this.accountCcyType = bankAccount.getAccountCcyType().getId();
		this.swiftCode = bankAccount.getSwiftCode();
	}

}