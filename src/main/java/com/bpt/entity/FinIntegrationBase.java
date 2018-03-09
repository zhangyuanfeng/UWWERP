package com.bpt.entity;

import java.util.Date;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;

public class FinIntegrationBase {
//	@Column(name = "post_time")
	@Temporal(TemporalType.TIMESTAMP)
	protected Date postTime;
//	@Column(name = "post_flag")
	protected Integer postFlag;
	public Date getPostTime() {
		return postTime;
	}
	public void setPostTime(Date postTime) {
		this.postTime = postTime;
	}
	public Integer getPostFlag() {
		return postFlag;
	}
	public void setPostFlag(Integer postFlag) {
		this.postFlag = postFlag;
	}
	
	
	
}
