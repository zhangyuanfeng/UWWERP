package com.bpt.ui.view.excel.market.search;

import java.util.Date;

public class MarketElementTmpResponse {

	private Integer elementId;

	private String componentCode;

	private String componentName;

	private Double elementValue;

	private Date elementDate;

	public Integer getElementId() {
		return elementId;
	}

	public void setElementId(Integer elementId) {
		this.elementId = elementId;
	}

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

	public Double getElementValue() {
		return elementValue;
	}

	public void setElementValue(Double elementValue) {
		this.elementValue = elementValue;
	}

	public Date getElementDate() {
		return elementDate;
	}

	public void setElementDate(Date elementDate) {
		this.elementDate = elementDate;
	}
}
