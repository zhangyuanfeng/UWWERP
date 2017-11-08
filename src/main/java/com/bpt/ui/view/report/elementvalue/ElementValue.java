package com.bpt.ui.view.report.elementvalue;

import java.math.BigDecimal;

public class ElementValue {

	private String tMonth;

	private BigDecimal tValue;

	private BigDecimal lValue;

	private BigDecimal cValue;

	private BigDecimal nValue;

	public String gettMonth() {
		return tMonth;
	}

	public void settMonth(String tMonth) {
		this.tMonth = tMonth;
	}

	public BigDecimal gettValue() {
		return tValue;
	}

	public void settValue(BigDecimal tValue) {
		this.tValue = tValue;
	}

	public BigDecimal getlValue() {
		return lValue;
	}

	public void setlValue(BigDecimal lValue) {
		this.lValue = lValue;
	}

	public BigDecimal getcValue() {
		return cValue;
	}

	public void setcValue(BigDecimal cValue) {
		this.cValue = cValue;
	}

	public BigDecimal getnValue() {
		return nValue;
	}

	public void setnValue(BigDecimal nValue) {
		this.nValue = nValue;
	}

}
