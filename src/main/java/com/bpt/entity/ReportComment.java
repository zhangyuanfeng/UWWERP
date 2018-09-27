package com.bpt.entity;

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
import javax.persistence.Table;

@Entity
@Table(name = "report_comment")
public class ReportComment {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "report_name")
	private String reportName;

	@Column(name = "key_name")
	private String keyName;
	
	@Column(name = "key_comment")
	private String keyComment;
	
	@Column(name = "key_date")
	private Date keyDate;
	
	@Column(name = "key_value")
	private BigDecimal keyVaule;
	
	@Column(name = "key_amount")
	private BigDecimal keyAmount;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getReportName() {
		return reportName;
	}

	public void setReportName(String reportName) {
		this.reportName = reportName;
	}

	public String getKeyName() {
		return keyName;
	}

	public void setKeyName(String keyName) {
		this.keyName = keyName;
	}

	public String getKeyComment() {
		return keyComment;
	}

	public void setKeyComment(String keyComment) {
		this.keyComment = keyComment;
	}

	public Date getKeyDate() {
		return keyDate;
	}

	public void setKeyDate(Date keyDate) {
		this.keyDate = keyDate;
	}

	public BigDecimal getKeyVaule() {
		return keyVaule;
	}

	public void setKeyVaule(BigDecimal keyVaule) {
		this.keyVaule = keyVaule;
	}

	public BigDecimal getKeyAmount() {
		return keyAmount;
	}

	public void setKeyAmount(BigDecimal keyAmount) {
		this.keyAmount = keyAmount;
	}


}
