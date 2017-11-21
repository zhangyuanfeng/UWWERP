package com.bpt.ui.view.derivative.commoditymarketvalue;

import java.math.BigDecimal;

public class CommodityMarketValueResponse {

	private Integer id;

	private String commodityName;

	private String commodityCNName;
	
	private String priceFormule;

	private BigDecimal premium;

	private BigDecimal discount;

	private BigDecimal lpDiscount;
	
	private BigDecimal rmbPrice;

	private String mainQP;

	private String lpQP;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCommodityName() {
		return commodityName;
	}

	public void setCommodityName(String commodityName) {
		this.commodityName = commodityName;
	}

	public String getPriceFormule() {
		return priceFormule;
	}

	public void setPriceFormule(String priceFormule) {
		this.priceFormule = priceFormule;
	}

	public BigDecimal getPremium() {
		return premium;
	}

	public void setPremium(BigDecimal premium) {
		this.premium = premium;
	}

	public BigDecimal getDiscount() {
		return discount;
	}

	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}

	public BigDecimal getLpDiscount() {
		return lpDiscount;
	}

	public void setLpDiscount(BigDecimal lpDiscount) {
		this.lpDiscount = lpDiscount;
	}

	public String getMainQP() {
		return mainQP;
	}

	public void setMainQP(String mainQP) {
		this.mainQP = mainQP;
	}

	public String getLpQP() {
		return lpQP;
	}

	public void setLpQP(String lpQP) {
		this.lpQP = lpQP;
	}

	public String getCommodityCNName() {
		return commodityCNName;
	}

	public void setCommodityCNName(String commodityCNName) {
		this.commodityCNName = commodityCNName;
	}

	public BigDecimal getRmbPrice() {
		return rmbPrice;
	}

	public void setRmbPrice(BigDecimal rmbPrice) {
		this.rmbPrice = rmbPrice;
	}

	
}
