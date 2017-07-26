package com.bpt.ui.view.excel.tsiSwap.search;

import java.math.BigDecimal;
import java.util.Date;

public class TsiSwapRequest {

	private BigDecimal tsiSwapValueMax;
	
	private BigDecimal tsiSwapValueMin;

	private Date tsiSwapDateStart;
	
	private Date tsiSwapDateEnd;

	public BigDecimal getTsiSwapValueMax() {
		return tsiSwapValueMax;
	}

	public void setTsiSwapValueMax(BigDecimal tsiSwapValueMax) {
		this.tsiSwapValueMax = tsiSwapValueMax;
	}

	public BigDecimal getTsiSwapValueMin() {
		return tsiSwapValueMin;
	}

	public void setTsiSwapValueMin(BigDecimal tsiSwapValueMin) {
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
