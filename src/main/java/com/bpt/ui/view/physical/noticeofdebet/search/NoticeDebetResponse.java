package com.bpt.ui.view.physical.noticeofdebet.search;

import java.math.BigDecimal;
import java.util.Date;

public class NoticeDebetResponse {

	//id
	private Integer debetNoticeId;
	
	//借方公告号
	private String debetNoticeRef;

	//公告类型
	private String noticeType;

	//合同方
	private String counterParty;
	
	//金额
	private BigDecimal amount;

	//创建人
	private String creatBy;
	
	//公告日期
	private Date noticeDate;
	

	public Integer getDebetNoticeId() {
		return debetNoticeId;
	}

	public void setDebetNoticeId(Integer debetNoticeId) {
		this.debetNoticeId = debetNoticeId;
	}

	public String getDebetNoticeRef() {
		return debetNoticeRef;
	}

	public void setDebetNoticeRef(String debetNoticeRef) {
		this.debetNoticeRef = debetNoticeRef;
	}

	public String getNoticeType() {
		return noticeType;
	}

	public void setNoticeType(String noticeType) {
		this.noticeType = noticeType;
	}

	public String getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(String counterParty) {
		this.counterParty = counterParty;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCreatBy() {
		return creatBy;
	}

	public void setCreatBy(String creatBy) {
		this.creatBy = creatBy;
	}

	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}
	
	
}
