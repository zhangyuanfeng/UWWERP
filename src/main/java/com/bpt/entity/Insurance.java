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
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name="insurance")
@NamedQuery(name="Insurance.findAll", query="SELECT t FROM Insurance t")
public class Insurance implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="resource_id")
	private Contractresource resource;
	
	@Column(name="insurance_ref")
	private String insuranceRef;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="insurance_status")
	private Item status;
	
	@Column(name="issue_date")
	private Date issueDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="insurance_company")
	private Company company;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="resource_cost_id")
	private ContractCost resourceCost;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="insurance_cost_id")
	private ContractCost insuranceCost;
	
	@Column(name="insurance_ratio")
	private Double ratio;
	     
	@Column(name="insurance_fee")
	private Double fee;
	
	@Column(name="payment_date")
	private Date paymentDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="create_by")
	private User createBy;
	
	@Column(name="create_date")
	private Date createTime;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="update_by")
	private User updateBy;
	
	@Column(name="update_date")
	private Date updateTime;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contractresource getResource() {
		return resource;
	}

	public void setResource(Contractresource resource) {
		this.resource = resource;
	}

	public String getInsuranceRef() {
		return insuranceRef;
	}

	public void setInsuranceRef(String insuranceRef) {
		this.insuranceRef = insuranceRef;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public ContractCost getResourceCost() {
		return resourceCost;
	}

	public void setResourceCost(ContractCost resourceCost) {
		this.resourceCost = resourceCost;
	}

	public ContractCost getInsuranceCost() {
		return insuranceCost;
	}

	public void setInsuranceCost(ContractCost insuranceCost) {
		this.insuranceCost = insuranceCost;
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

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	} 
	
	@Override
	public int hashCode() {
		final int prime = 32;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Insurance other = (Insurance) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}
