package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the ladingbill database table.
 * 
 */
@Entity
@NamedQuery(name="Ladingbill.findAll", query="SELECT l FROM Ladingbill l")
public class Ladingbill implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	private double amount;

	@Column(name="bill_type_id")
	private int billTypeId;

	@Column(name="contract_id")
	private int contractId;

	@Column(name="counterparty_id")
	private int counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name="create_date")
	private Date createDate;

	@Column(name="resource_id")
	private int resourceId;

	public Ladingbill() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getAmount() {
		return this.amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public int getBillTypeId() {
		return this.billTypeId;
	}

	public void setBillTypeId(int billTypeId) {
		this.billTypeId = billTypeId;
	}

	public int getContractId() {
		return this.contractId;
	}

	public void setContractId(int contractId) {
		this.contractId = contractId;
	}

	public int getCounterpartyId() {
		return this.counterpartyId;
	}

	public void setCounterpartyId(int counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Date getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public int getResourceId() {
		return this.resourceId;
	}

	public void setResourceId(int resourceId) {
		this.resourceId = resourceId;
	}

}