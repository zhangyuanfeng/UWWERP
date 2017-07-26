package com.bpt.ui.view.physical.insurance.requestrespond;

import java.math.BigDecimal;
import java.util.Date;

public class PreInsuranceResponse {

	private Integer preInsuranceId;
	private String resourceRef;
	private String vesselName;
	private String insuranceCover;
	private BigDecimal insuredAmount;
	private String preInsuranced;
	private Date createDate;
	
	public Integer getPreInsuranceId() {
		return preInsuranceId;
	}
	public void setPreInsuranceId(Integer preInsuranceId) {
		this.preInsuranceId = preInsuranceId;
	}
	public Date getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}
	public String getResourceRef() {
		return resourceRef;
	}
	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}
	public String getVesselName() {
		return vesselName;
	}
	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}
	public String getInsuranceCover() {
		return insuranceCover;
	}
	public void setInsuranceCover(String insuranceCover) {
		this.insuranceCover = insuranceCover;
	}
	public BigDecimal getInsuredAmount() {
		return insuredAmount;
	}
	public void setInsuredAmount(BigDecimal insuredAmount) {
		this.insuredAmount = insuredAmount;
	}
	public String getPreInsuranced() {
		return preInsuranced;
	}
	public void setPreInsuranced(String preInsuranced) {
		this.preInsuranced = preInsuranced;
	}
}
