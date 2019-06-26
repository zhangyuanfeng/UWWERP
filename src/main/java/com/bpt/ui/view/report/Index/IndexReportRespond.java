package com.bpt.ui.view.report.Index;

import java.util.Date;
import java.util.List;
import java.util.Vector;

import com.bpt.entity.PriceIndex;

/**
 * 指标
 * 
 */
public class IndexReportRespond {

	// 指标描述
	private String indexDesc;
	
	private Date startDate;
	
	private Date endDate;
	
	private List<PriceIndex> indexList = new Vector();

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

	public List<PriceIndex> getIndexList() {
		return indexList;
	}

	public void setIndexList(List<PriceIndex> indexList) {
		this.indexList = indexList;
	}

	
}
