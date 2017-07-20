package com.bpt.ui.view.excel.tsiSwap.search;

import java.math.BigDecimal;
import java.util.Date;

public class TsiSwapResponse {

	private Integer tsiSwapId;

	private BigDecimal tsiSwapValue;

	private Date tsiSwapDate;

	public Integer getTsiSwapId() {
		return tsiSwapId;
	}

	public void setTsiSwapId(Integer tsiSwapId) {
		this.tsiSwapId = tsiSwapId;
	}

	public BigDecimal getTsiSwapValue() {
		return tsiSwapValue;
	}

	public void setTsiSwapValue(BigDecimal tsiSwapValue) {
		this.tsiSwapValue = tsiSwapValue;
	}

	public Date getTsiSwapDate() {
		return tsiSwapDate;
	}

	public void setTsiSwapDate(Date tsiSwapDate) {
		this.tsiSwapDate = tsiSwapDate;
	}
}
