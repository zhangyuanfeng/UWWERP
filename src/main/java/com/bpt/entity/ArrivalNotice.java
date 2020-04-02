package com.bpt.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.listener.ArrivalNoticeListener;
import com.bpt.listener.ContractresourceListener;

@Entity
@EntityListeners({ ArrivalNoticeListener.class })
@Table(name = "arrival_notice")
public class ArrivalNotice {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contractId;

	@Transient
	private Letterofcredit lcId;
	
	@Column(name = "lc_id")
	private Integer lcid;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "operator_id")
	private User operatorId;

	@Column(name = "payment_due_date")
	private Date paymentDueDate;

	@Column(name = "create_time")
	private Date createDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "notice")
	private User notice;
	
	@Column(name = "notice_time")
	private Date noticeDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_id")
	private ContractPayment payment;
	
	@Column(name = "event_id")
	private Integer eventId;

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

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public User getNotice() {
		return notice;
	}

	public void setNotice(User notice) {
		this.notice = notice;
	}

	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}

	public ContractPayment getPayment() {
		return payment;
	}

	public void setPayment(ContractPayment payment) {
		this.payment = payment;
	}

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public Integer getLcid() {
		return lcid;
	}

	public void setLcid(Integer lcid) {
		this.lcid = lcid;
	}



}
