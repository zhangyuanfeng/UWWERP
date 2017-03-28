package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the contract_status database table.
 * 
 */
@Entity
@Table(name="contract_status")
@NamedQuery(name="ContractStatus.findAll", query="SELECT c FROM ContractStatus c")
public class ContractStatus implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="status_description")
	private String statusDescription;

	@Column(name="status_name")
	private String statusName;
	
	@Column(name="active_resource_flag")
	private String activeResourceFlag;

	public ContractStatus() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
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

	
}