package com.bpt.ui.view.excel.market.search;

import java.math.BigDecimal;
import java.util.Date;

public class MarketElementTmpResponse {

	private Integer elementId;

	private Boolean isSeleted = false;

	private String componentCode;

	private String componentName;

	private BigDecimal elementValue;

	private Date elementDate;

	public Integer getElementId() {
		return elementId;
	}

	public void setElementId(Integer elementId) {
		this.elementId = elementId;
	}

	public Boolean getIsSeleted() {
		return isSeleted;
	}

	public void setIsSeleted(Boolean isSeleted) {
		this.isSeleted = isSeleted;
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

	public BigDecimal getElementValue() {
		return elementValue;
	}

	public void setElementValue(BigDecimal elementValue) {
		this.elementValue = elementValue;
	}

	public Date getElementDate() {
		return elementDate;
	}

	public void setElementDate(Date elementDate) {
		this.elementDate = elementDate;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((componentCode == null) ? 0 : componentCode.hashCode());
		result = prime * result + ((elementId == null) ? 0 : elementId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		MarketElementTmpResponse other = (MarketElementTmpResponse) obj;
		if (componentCode == null) {
			if (other.componentCode != null)
				return false;
		} else if (!componentCode.equals(other.componentCode))
			return false;
		if (elementId == null) {
			if (other.elementId != null)
				return false;
		} else if (!elementId.equals(other.elementId))
			return false;
		return true;
	}

}
