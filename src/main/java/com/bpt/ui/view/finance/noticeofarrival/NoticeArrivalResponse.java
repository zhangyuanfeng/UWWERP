package com.bpt.ui.view.finance.noticeofarrival;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.bpt.entity.Contract;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;

public class NoticeArrivalResponse {

	private Integer id;
	
	private String contractRef;

	private String lcRef;
	
	private String resouceRef;

	private String operatorId;
	
	private String paymentStatus;

	private Date paymentDueDate;

	private Date createDate;

	private String notice;
	
	private Date noticeDate;
	

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getResouceRef() {
		return resouceRef;
	}

	public void setResouceRef(String resouceRef) {
		this.resouceRef = resouceRef;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getLcRef() {
		return lcRef;
	}

	public void setLcRef(String lcRef) {
		this.lcRef = lcRef;
	}

	public String getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(String operatorId) {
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

	public String getNotice() {
		return notice;
	}

	public void setNotice(String notice) {
		this.notice = notice;
	}

	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}
	
	
}
