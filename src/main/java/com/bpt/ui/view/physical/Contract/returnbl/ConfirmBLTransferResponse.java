package com.bpt.ui.view.physical.Contract.returnbl;

import java.util.Date;

public class ConfirmBLTransferResponse {
	
	private String resourceRef;
	
	private String vesslName;
	
	private String fileName;
	
	private String couterparty;
	
	private String dhl;
	
	private Date uploadTime;
	
	private Date sendTime;
	
	private String sendTo;
	
	private String submitBy;
	
	private Integer blId;

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getVesslName() {
		return vesslName;
	}

	public void setVesslName(String vesslName) {
		this.vesslName = vesslName;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public Date getUploadTime() {
		return uploadTime;
	}

	public void setUploadTime(Date uploadTime) {
		this.uploadTime = uploadTime;
	}

	public String getCouterparty() {
		return couterparty;
	}

	public void setCouterparty(String couterparty) {
		this.couterparty = couterparty;
	}

	public String getDhl() {
		return dhl;
	}

	public void setDhl(String dhl) {
		this.dhl = dhl;
	}

	public Date getSendTime() {
		return sendTime;
	}

	public void setSendTime(Date sendTime) {
		this.sendTime = sendTime;
	}

	public String getSendTo() {
		return sendTo;
	}

	public void setSendTo(String sendTo) {
		this.sendTo = sendTo;
	}

	public String getSubmitBy() {
		return submitBy;
	}

	public void setSubmitBy(String submitBy) {
		this.submitBy = submitBy;
	}

	public Integer getBlId() {
		return blId;
	}

	public void setBlId(Integer blId) {
		this.blId = blId;
	}
	
	
}
	