package com.bpt.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "contractresource_report_comment")
public class ContractResourceReportCmmt {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "resource_id")
	private Integer resourceId;
	
	@Column(name = "report_comment_name")
	private String reportCommentName;
	
	@Column(name = "report_comment_value")
	private String reportCommentValue;
	
	@Column(name = "create_by")
	private Integer createBy;
	
	@Column(name = "create_Time")
	private Date createTime;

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

	public String getReportCommentName() {
		return reportCommentName;
	}

	public void setReportCommentName(String reportCommentName) {
		this.reportCommentName = reportCommentName;
	}

	public String getReportCommentValue() {
		return reportCommentValue;
	}

	public void setReportCommentValue(String reportCommentValue) {
		this.reportCommentValue = reportCommentValue;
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
	
	
}
