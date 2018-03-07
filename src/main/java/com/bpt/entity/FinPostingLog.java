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
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "query_start_time")
	private Date queryStartTime;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "query_end_time")
	private Date queryEndTime;
	
	@Column(name = "posting_type")
	private String postingType;
	
	
	public FinPostingLog(){}
	
	public FinPostingLog(String postingType, Date runStartTime, Date queryStartTime, Date queryEndTime){
		setRunStartTime(runStartTime);
		setQueryStartTime(queryStartTime);
		setQueryEndTime(queryEndTime);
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

	public String getPostingType() {
		return postingType;
	}

	public void setPostingType(String postingType) {
		this.postingType = postingType;
	}

	public Date getQueryStartTime() {
		return queryStartTime;
	}

	public void setQueryStartTime(Date queryStartTime) {
		this.queryStartTime = queryStartTime;
	}

	public Date getQueryEndTime() {
		return queryEndTime;
	}

	public void setQueryEndTime(Date queryEndTime) {
		this.queryEndTime = queryEndTime;
	}
}
