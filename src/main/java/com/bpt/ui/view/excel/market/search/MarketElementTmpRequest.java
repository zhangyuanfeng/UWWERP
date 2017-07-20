package com.bpt.ui.view.excel.market.search;

import java.math.BigDecimal;
import java.util.Date;

public class MarketElementTmpRequest {

	private String componentCode;

	private String componentName;

	private BigDecimal elementValueMax;
	
	private BigDecimal elementValueMin;

	private Date elementDateStart;
	
	private Date elementDateEnd;

	public String getComponentCode() {
		return componentCode;
	}

	public void setComponentCode(String componentCode) {
		this.componentCode = componentCode;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public BigDecimal getElementValueMax() {
		return elementValueMax;
	}

	public void setElementValueMax(BigDecimal elementValueMax) {
		this.elementValueMax = elementValueMax;
	}

	public BigDecimal getElementValueMin() {
		return elementValueMin;
	}

	public void setElementValueMin(BigDecimal elementValueMin) {
		this.elementValueMin = elementValueMin;
	}

	public Date getElementDateStart() {
		return elementDateStart;
	}

	public void setElementDateStart(Date elementDateStart) {
		this.elementDateStart = elementDateStart;
	}

	public Date getElementDateEnd() {
		return elementDateEnd;
	}

	public void setElementDateEnd(Date elementDateEnd) {
		this.elementDateEnd = elementDateEnd;
	}
}
