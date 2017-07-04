package com.bpt.ui.view.excel.tsiSwap.search;

import java.util.Date;

public class TsiSwapRequest {

	private Double tsiSwapValueMax;
	
	private Double tsiSwapValueMin;

	private Date tsiSwapDateStart;
	
	private Date tsiSwapDateEnd;

	public Double getTsiSwapValueMax() {
		return tsiSwapValueMax;
	}

	public void setTsiSwapValueMax(Double tsiSwapValueMax) {
		this.tsiSwapValueMax = tsiSwapValueMax;
	}

	public Double getTsiSwapValueMin() {
		return tsiSwapValueMin;
	}

	public void setTsiSwapValueMin(Double tsiSwapValueMin) {
		this.tsiSwapValueMin = tsiSwapValueMin;
	}

	public Date getTsiSwapDateStart() {
		return tsiSwapDateStart;
	}

	public void setTsiSwapDateStart(Date tsiSwapDateStart) {
		this.tsiSwapDateStart = tsiSwapDateStart;
	}

	public Date getTsiSwapDateEnd() {
		return tsiSwapDateEnd;
	}

	public void setTsiSwapDateEnd(Date tsiSwapDateEnd) {
		this.tsiSwapDateEnd = tsiSwapDateEnd;
	}
}
