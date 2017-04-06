package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Insurance;

@Entity
@Table(name = "insurance_history")
public class InsuranceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "resource_id")
	private Integer resourceId;

	@Column(name = "insurance_ref")
	private String insuranceRef;

	@Column(name = "insurance_status")
	private Integer statusId;

	@Column(name = "issue_date")
	private Date issueDate;

	@Column(name = "insurance_company")
	private Integer companyId;

	@Column(name = "resource_cost_id")
	private Integer resourceCostId;

	@Column(name = "insurance_cost_id")
	private Integer insuranceCostId;

	@Column(name = "insurance_ratio")
	private Double ratio;

	@Column(name = "insurance_fee")
	private Double fee;

	@Column(name = "payment_date")
	private Date paymentDate;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_date")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "insurance_id")
	private Integer insuranceId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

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

	public String getInsuranceRef() {
		return insuranceRef;
	}

	public void setInsuranceRef(String insuranceRef) {
		this.insuranceRef = insuranceRef;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public Integer getResourceCostId() {
		return resourceCostId;
	}

	public void setResourceCostId(Integer resourceCostId) {
		this.resourceCostId = resourceCostId;
	}

	public Integer getInsuranceCostId() {
		return insuranceCostId;
	}

	public void setInsuranceCostId(Integer insuranceCostId) {
		this.insuranceCostId = insuranceCostId;
	}

	public Double getRatio() {
		return ratio;
	}

	public void setRatio(Double ratio) {
		this.ratio = ratio;
	}

	public Double getFee() {
		return fee;
	}

	public void setFee(Double fee) {
		this.fee = fee;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Integer updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getInsuranceId() {
		return insuranceId;
	}

	public void setInsuranceId(Integer insuranceId) {
		this.insuranceId = insuranceId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	@Override
	public void paste(Object obj) {
		Insurance insurance = (Insurance) obj;
		if (insurance.getResource() != null) {
			this.resourceId = insurance.getResource().getId();
		} else {
			this.resourceId = null;
		}
		this.insuranceRef = insurance.getInsuranceRef();
		if (insurance.getStatus() != null) {
			this.statusId = insurance.getStatus().getId();
		} else {
			this.statusId = null;
		}
		this.issueDate = insurance.getIssueDate();
		if (insurance.getCompany() != null) {
			this.companyId = insurance.getCompany().getId();
		} else {
			this.companyId = null;
		}
		if (insurance.getResourceCost() != null) {
			this.resourceCostId = insurance.getResourceCost().getId();
		} else {
			this.resourceCostId = null;
		}
		if (insurance.getInsuranceCost() != null) {
			this.insuranceCostId = insurance.getInsuranceCost().getId();
		} else {
			this.insuranceCostId = null;
		}
		this.ratio = insurance.getRatio();
		this.fee = insurance.getFee();
		this.paymentDate = insurance.getPaymentDate();
		if (insurance.getCreateBy() != null) {
			this.createBy = insurance.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.createTime = insurance.getCreateTime();
		if (insurance.getUpdateBy() != null) {
			this.updateBy = insurance.getUpdateBy().getId();
		} else {
			this.updateBy = null;
		}
		this.updateDate = insurance.getUpdateTime();
		this.insuranceId = insurance.getId();
	}

}
