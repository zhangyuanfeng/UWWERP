package com.bpt.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity(name="fin_posting_log")
public class FinPostingLog {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="id")
	private Integer id;
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "run_start_time")
	private Date runStartTime;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "run_end_time")
	private Date runEndTime;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "target_date")
	private Date targetDate;
	@Column(name = "posting_type")
	private String postingType;
	
	
	public FinPostingLog(){}
	
	public FinPostingLog(String postingType, Date runStartTime, Date targetDate){
		setRunStartTime(runStartTime);
		setTargetDate(targetDate);
		setPostingType(postingType);	
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getRunStartTime() {
		return runStartTime;
	}

	public void setRunStartTime(Date runStartTime) {
		this.runStartTime = runStartTime;
	}

	public Date getRunEndTime() {
		return runEndTime;
	}

	public void setRunEndTime(Date runEndTime) {
		this.runEndTime = runEndTime;
	}

	public Date getTargetDate() {
		return targetDate;
	}

	public void setTargetDate(Date targetDate) {
		this.targetDate = targetDate;
	}

	public String getPostingType() {
		return postingType;
	}

	public void setPostingType(String postingType) {
		this.postingType = postingType;
	}
}
