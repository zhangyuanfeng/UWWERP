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
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@SuppressWarnings("serial")
@Entity
@Table(name = "bl_pool")
public class BLPool implements Serializable, BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_id")
	private Ladingbill ladingbill;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private Item status;

	@Column(name = "create_date")
	private Date createDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "operator_user_id")
	private User operator;

	@Column(name = "dhl_no")
	private String dhlNo;
	
	@Column(name = "dp_fixed_duedate")
	private Date dpFixedDueDate;
	
	@Column(name = "update_time")
	private Date updateTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;
	
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_id")
	private Letterofcredit lc;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Ladingbill getLadingbill() {
		return ladingbill;
	}

	public void setLadingbill(Ladingbill ladingbill) {
		this.ladingbill = ladingbill;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public User getOperator() {
		return operator;
	}

	public void setOperator(User operator) {
		this.operator = operator;
	}

	public String getDhlNo() {
		return dhlNo;
	}

	public void setDhlNo(String dhlNo) {
		this.dhlNo = dhlNo;
	}

	
	
	public Date getDpFixedDueDate() {
		return dpFixedDueDate;
	}

	public void setDpFixedDueDate(Date dpFixedDueDate) {
		this.dpFixedDueDate = dpFixedDueDate;
	}
	
	

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	
	
	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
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
		BLPool other = (BLPool) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BLPool other = (BLPool) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (ladingbill == null) {
			if (other.ladingbill != null)
				return false;
		} else if (!ladingbill.equals(other.ladingbill))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;

		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;

		if (operator == null) {
			if (other.operator != null)
				return false;
		} else if (!operator.equals(other.operator))
			return false;
		return true;
	}

}
