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
import javax.persistence.OneToOne;
import javax.persistence.Table;

@SuppressWarnings("serial")
@Entity
@Table(name = "lc_request")
public class LCRequest implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource resource;

	@Column(name = "request_date")
	private Date requestDate;
	
	@Column(name = "update_date")
	private Date updateDate;
	
	@Column(name = "latest_issue_date")
	private Date latestIssueDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "request_user_id")
	private User requestUser;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_user_id")
	private User updateUser;

	@Column(name = "edit_time")
	private Integer version;
	
	@Column(name = "lc_price")
	private BigDecimal lcPrice;

	@Column(name = "comment")
	private String comment;
	
	@Column(name = "pic_comment")
	private String picComment;

	@Column(name = "edit_status")
	private Integer editStatus;
	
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

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Date getLatestIssueDate() {
		return latestIssueDate;
	}

	public void setLatestIssueDate(Date latestIssueDate) {
		this.latestIssueDate = latestIssueDate;
	}

	public User getRequestUser() {
		return requestUser;
	}

	public void setRequestUser(User requestUser) {
		this.requestUser = requestUser;
	}

	public User getUpdateUser() {
		return updateUser;
	}

	public void setUpdateUser(User updateUser) {
		this.updateUser = updateUser;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public BigDecimal getLcPrice() {
		return lcPrice;
	}

	public void setLcPrice(BigDecimal lcPrice) {
		this.lcPrice = lcPrice;
	}
	
	

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public Integer getEditStatus() {
		return editStatus;
	}

	public void setEditStatus(Integer editStatus) {
		this.editStatus = editStatus;
	}

	
	public String getPicComment() {
		return picComment;
	}

	public void setPicComment(String picComment) {
		this.picComment = picComment;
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
		LCRequest other = (LCRequest) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

}
