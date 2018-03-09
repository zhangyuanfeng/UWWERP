package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the derivative_account database table.
 * 
 */
@Entity
@Table(name = "derivative_account")
@NamedQuery(name = "DerivativeAccount.findAll", query = "SELECT d FROM DerivativeAccount d")
public class DerivativeAccount implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "account_name")
	private String accountName;
	
	@Column(name = "account_id")
	private String accountId;

	@Column(name = "broke_name")
	private String brokeName;
	

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "team_id")
	private CompanyTeam team;
	
	@Column(name = "active")
	private Integer active;
	
	public DerivativeAccount() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getAccountName() {
		return this.accountName;
	}

	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}
	
	

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getBrokeName() {
		return brokeName;
	}

	public void setBrokeName(String brokeName) {
		this.brokeName = brokeName;
	}



	public CompanyTeam getTeam() {
		return team;
	}

	public void setTeam(CompanyTeam team) {
		this.team = team;
	}

	public Integer getActive() {
		return active;
	}

	public void setActive(Integer active) {
		this.active = active;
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
		DerivativeAccount other = (DerivativeAccount) obj;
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
		DerivativeAccount other = (DerivativeAccount) obj;
		if (accountName == null) {
			if (other.accountName != null)
				return false;
		} else if (!accountName.equals(other.accountName))
			return false;
		if (id != other.id)
			return false;
		return true;
	}

}