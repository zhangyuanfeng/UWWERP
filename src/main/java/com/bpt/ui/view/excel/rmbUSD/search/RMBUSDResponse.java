package com.bpt.ui.view.excel.rmbUSD.search;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;

public class RMBUSDResponse {

	private Integer id;
	
	private Date date;

	private BigDecimal buyingRate;
	
	private BigDecimal sellingRate;
	
	private BigDecimal middleRate;
	
	private BigDecimal variety;
	
	private BigDecimal safeMiddleRate;
	
	private BigDecimal safeVariety;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public BigDecimal getBuyingRate() {
		return buyingRate;
	}

	public void setBuyingRate(BigDecimal buyingRate) {
		this.buyingRate = buyingRate;
	}

	public BigDecimal getSellingRate() {
		return sellingRate;
	}

	public void setSellingRate(BigDecimal sellingRate) {
		this.sellingRate = sellingRate;
	}

	public BigDecimal getMiddleRate() {
		return middleRate;
	}

	public void setMiddleRate(BigDecimal middleRate) {
		this.middleRate = middleRate;
	}

	public BigDecimal getVariety() {
		return variety;
	}

	public void setVariety(BigDecimal variety) {
		this.variety = variety;
	}

	public BigDecimal getSafeMiddleRate() {
		return safeMiddleRate;
	}

	public void setSafeMiddleRate(BigDecimal safeMiddleRate) {
		this.safeMiddleRate = safeMiddleRate;
	}

	public BigDecimal getSafeVariety() {
		return safeVariety;
	}

	public void setSafeVariety(BigDecimal safeVariety) {
		this.safeVariety = safeVariety;
	}
}
