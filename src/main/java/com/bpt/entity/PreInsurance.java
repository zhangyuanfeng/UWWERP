package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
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

import com.bpt.entity.Item;

@Entity
@Table(name = "pre_insurance")
@NamedQuery(name = "PreInsurance.findAll", query = "SELECT t FROM PreInsurance t")
public class PreInsurance implements Serializable{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "vessel_id")
	private Ship vessel;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "insurance_cover_id")
	private Item insuranceCover;

	@Column(name = "insured_amount")
	private BigDecimal insuredAmount;

	@Column(name = "pre_insuranced")
	private String preInsuranced;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_date")
	private Date createDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;

	@Column(name = "update_date")
	private Date updateDate;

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

	public Ship getVessel() {
		return vessel;
	}

	public void setVessel(Ship vessel) {
		this.vessel = vessel;
	}

	public Item getInsuranceCover() {
		return insuranceCover;
	}

	public void setInsuranceCover(Item insuranceCover) {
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

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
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
		PreInsurance other = (PreInsurance) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

/*	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PreInsurance other = (PreInsurance) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}*/
}
