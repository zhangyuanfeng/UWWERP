package com.bpt.entity;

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

@Entity
@Table(name = "arrival_notice")
public class ArrivalNotice {
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contractId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_id")
	private Letterofcredit lcId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "operator_id")
	private User operatorId;
	
	@Column(name = "last_payment_date")
	private Date lastPaymentDate;
	
	@Column(name = "create_time")
	private Date createDate;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contract getContractId() {
		return contractId;
	}

	public void setContractId(Contract contractId) {
		this.contractId = contractId;
	}

	public Letterofcredit getLcId() {
		return lcId;
	}

	public void setLcId(Letterofcredit lcId) {
		this.lcId = lcId;
	}

	public User getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(User operatorId) {
		this.operatorId = operatorId;
	}

	public Date getLastPaymentDate() {
		return lastPaymentDate;
	}

	public void setLastPaymentDate(Date lastPaymentDate) {
		this.lastPaymentDate = lastPaymentDate;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

}
