package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;


@SuppressWarnings("serial")
@Entity
public class NoticeDebet implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "notice_type")
	private Item noticeType;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counter_party")
	private Company counterParty;
	
	private Double amount;
	
	@Column(name = "notice_date")
	private Date noticeDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;
	
	@Column(name = "create_time")
	private Date createTime;
	
	@Column(name = "debet_notice_ref")
	private String debetNoticeRef;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getNoticeType() {
		return noticeType;
	}

	public void setNoticeType(Item noticeType) {
		this.noticeType = noticeType;
	}

	public Company getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(Company counterParty) {
		this.counterParty = counterParty;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}
   	
	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDebetNoticeRef() {
		return debetNoticeRef;
	}

	public void setDebetNoticeRef(String debetNoticeRef) {
		this.debetNoticeRef = debetNoticeRef;
	}
	
	
	
	
	
}
