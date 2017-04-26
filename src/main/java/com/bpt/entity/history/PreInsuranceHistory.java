package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.PreInsurance;

@Entity
@Table(name = "pre_insurance_history")
public class PreInsuranceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@JoinColumn(name = "resource_id")
	private Integer resourceId;
	
	@JoinColumn(name = "vessel_id")
	private Integer vesselId;
	
	@JoinColumn(name = "insurance_cover_id")
	private Integer insuranceCoverId;
	
	@Column(name = "insured_amount")
	private Double insuredAmount;

	@Column(name = "pre_insuranced")
	private String preInsuranced;

	@JoinColumn(name = "create_by")
	private Integer createBy;

	@Column(name = "create_date")
	private Date createDate;

	@JoinColumn(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_date")
	private Date updateDate;
	
	private Integer version;
	
	@Column(name = "operation_type")
	private Integer operationType;
	
	@Column(name = "update_user_id")
	private Integer updateUserId;
	
	@Column(name = "pre_insurance_id")
	private Integer preInsuranceId;

	public PreInsuranceHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}

	public Integer getVesselId() {
		return vesselId;
	}

	public void setVesselId(Integer vesselId) {
		this.vesselId = vesselId;
	}

	public Integer getInsuranceCoverId() {
		return insuranceCoverId;
	}

	public void setInsuranceCoverId(Integer insuranceCoverId) {
		this.insuranceCoverId = insuranceCoverId;
	}

	public Double getInsuredAmount() {
		return insuredAmount;
	}

	public void setInsuredAmount(Double insuredAmount) {
		this.insuredAmount = insuredAmount;
	}

	public String getPreInsuranced() {
		return preInsuranced;
	}

	public void setPreInsuranced(String preInsuranced) {
		this.preInsuranced = preInsuranced;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Integer getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Integer updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Integer getPreInsuranceId() {
		return preInsuranceId;
	}

	public void setPreInsuranceId(Integer preInsuranceId) {
		this.preInsuranceId = preInsuranceId;
	}

	@Override
	public void paste(Object obj) {
		PreInsurance preInsurance = (PreInsurance) obj;
		
		this.preInsuranceId = preInsurance.getId();
		
		if (preInsurance.getResource() != null)
			this.resourceId = preInsurance.getResource().getId();
		
		if (preInsurance.getVessel() != null)
			this.vesselId = preInsurance.getVessel().getId();
		
		if (preInsurance.getInsuranceCover() != null)
			this.insuranceCoverId = preInsurance.getInsuranceCover().getId();
		
		if (preInsurance.getInsuredAmount() != null)
			this.insuredAmount = preInsurance.getInsuredAmount();
		
		this.preInsuranced = preInsurance.getPreInsuranced();
		
		if (preInsurance.getCreateBy() != null)
			this.createBy = preInsurance.getCreateBy().getId();
		
		this.createDate = preInsurance.getCreateDate();
		
		if (preInsurance.getUpdateBy() != null)
			this.updateBy = preInsurance.getUpdateBy().getId();
		
		this.updateDate = preInsurance.getUpdateDate();
	}
}
