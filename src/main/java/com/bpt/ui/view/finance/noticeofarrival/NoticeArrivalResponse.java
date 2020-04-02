package com.bpt.ui.view.finance.noticeofarrival;

import java.util.Date;

public class NoticeArrivalResponse {

	private Integer id;

	private String resourceRef;
	
	private String profitCenter;
	
	private String commodityGroup;
	
	private String contractRef;

	private String lcReference;

	private String loadValue;
	
	private String vesselName;

	private String paymentStatusName;

	private String noticeUserName;

	private String noticeOperatorUserName;

	private String contractOperatorUserName;

	private Date noticeDate;

	private Date createDate;

	private String notice;

	private Date paymentDueDate;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}

	public String getCommodityGroup() {
		return commodityGroup;
	}

	public void setCommodityGroup(String commodityGroup) {
		this.commodityGroup = commodityGroup;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public String getNotice() {
		return notice;
	}

	public void setNotice(String notice) {
		this.notice = notice;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getLcReference() {
		return lcReference;
	}

	public void setLcReference(String lcReference) {
		this.lcReference = lcReference;
	}

	public String getLoadValue() {
		return loadValue;
	}

	public void setLoadValue(String loadValue) {
		this.loadValue = loadValue;
	}

	public String getPaymentStatusName() {
		return paymentStatusName;
	}

	public void setPaymentStatusName(String paymentStatusName) {
		this.paymentStatusName = paymentStatusName;
	}

	public String getNoticeUserName() {
		return noticeUserName;
	}

	public void setNoticeUserName(String noticeUserName) {
		this.noticeUserName = noticeUserName;
	}

	public Date getNoticeDate() {
		return noticeDate;
	}

	public void setNoticeDate(Date noticeDate) {
		this.noticeDate = noticeDate;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public String getNoticeOperatorUserName() {
		return noticeOperatorUserName;
	}

	public void setNoticeOperatorUserName(String noticeOperatorUserName) {
		this.noticeOperatorUserName = noticeOperatorUserName;
	}

	public String getContractOperatorUserName() {
		return contractOperatorUserName;
	}

	public void setContractOperatorUserName(String contractOperatorUserName) {
		this.contractOperatorUserName = contractOperatorUserName;
	}

}
