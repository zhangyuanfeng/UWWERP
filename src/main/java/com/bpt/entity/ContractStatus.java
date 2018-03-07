package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the contract_status database table.
 * 
 */
@Entity
@Table(name = "contract_status")
@NamedQuery(name = "ContractStatus.findAll", query = "SELECT c FROM ContractStatus c")
public class ContractStatus implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "status_description")
	private String statusDescription;

	@Column(name = "status_name")
	private String statusName;

	@Column(name = "active_resource_flag")
	private String activeResourceFlag;

	public ContractStatus() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getStatusDescription() {
		return this.statusDescription;
	}

	public void setStatusDescription(String statusDescription) {
		this.statusDescription = statusDescription;
	}

	public String getStatusName() {
		return this.statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getActiveResourceFlag() {
		return activeResourceFlag;
	}

	public void setActiveResourceFlag(String activeResourceFlag) {
		this.activeResourceFlag = activeResourceFlag;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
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
		ContractStatus other = (ContractStatus) obj;
		if (id != other.id)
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
		ContractStatus other = (ContractStatus) obj;
		if (activeResourceFlag == null) {
			if (other.activeResourceFlag != null)
				return false;
		} else if (!activeResourceFlag.equals(other.activeResourceFlag))
			return false;
		if (id != other.id)
			return false;
		if (statusDescription == null) {
			if (other.statusDescription != null)
				return false;
		} else if (!statusDescription.equals(other.statusDescription))
			return false;
		if (statusName == null) {
			if (other.statusName != null)
				return false;
		} else if (!statusName.equals(other.statusName))
			return false;
		return true;
	}

}