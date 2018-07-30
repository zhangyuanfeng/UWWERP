package com.bpt.ui.view.physical.noticeofdebet.search;

import java.util.Date;

public class NoticeDebetRequest {
	
	private String debetNoticeRef;

	private String contractResourceRef;
	
	private Integer noticeTypeId;
	
	private Integer counterPartyId;
	
	private Date startNoticeDate;
	
	private Date endNoticeDate;

	private Integer companyTeamId;
	
	private Integer currentUserId;

	public Integer getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(Integer currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public String getDebetNoticeRef() {
		return debetNoticeRef;
	}

	public void setDebetNoticeRef(String debetNoticeRef) {
		this.debetNoticeRef = debetNoticeRef;
	}

	public String getContractResourceRef() {
		return contractResourceRef;
	}

	public void setContractResourceRef(String contractResourceRef) {
		this.contractResourceRef = contractResourceRef;
	}

	public Integer getNoticeTypeId() {
		return noticeTypeId;
	}

	public void setNoticeTypeId(Integer noticeTypeId) {
		this.noticeTypeId = noticeTypeId;
	}

	public Integer getCounterPartyId() {
		return counterPartyId;
	}

	public void setCounterPartyId(Integer counterPartyId) {
		this.counterPartyId = counterPartyId;
	}

	public Date getStartNoticeDate() {
		return startNoticeDate;
	}

	public void setStartNoticeDate(Date startNoticeDate) {
		this.startNoticeDate = startNoticeDate;
	}

	public Date getEndNoticeDate() {
		return endNoticeDate;
	}

	public void setEndNoticeDate(Date endNoticeDate) {
		this.endNoticeDate = endNoticeDate;
	}

}
