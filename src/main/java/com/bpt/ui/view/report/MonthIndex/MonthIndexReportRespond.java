package com.bpt.ui.view.report.MonthIndex;

import java.util.Date;

/**
 * 指标
 * 
 */
public class MonthIndexReportRespond {

	// 指标描述
	private String indexDesc;
	
	private Date startDate;
	
	private Date endDate;

	public String getIndexDesc() {
		return indexDesc;
	}

	public void setIndexDesc(String indexDesc) {
		this.indexDesc = indexDesc;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	
}
