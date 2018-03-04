package com.bpt.entity;

import java.math.BigDecimal;

import javax.persistence.*;

import com.bpt.listener.CommodityMarketValueAmendListener;
import com.bpt.listener.ContractresourceListener;

/**
 * The persistent class for the commodity_typical_value database table.
 * 
 */
@Entity
@EntityListeners({ CommodityMarketValueAmendListener.class })
@Table(name = "commodity_market_value")
@NamedQuery(name = "CommodityMarketValue.findAll", query = "SELECT c FROM CommodityMarketValue c")
public class CommodityMarketValue {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true)
	private Integer id;

	@Column(name = "price_formule")
	private String priceFormule;

	@Column(name = "premium")
	private BigDecimal premium;

	@Column(name = "discount")
	private BigDecimal discount;

	@Transient
	private Commodity commodity;

	@Column(name = "commodity_id")
	private Integer commodityId;

	@Column(name = "lp_discount")
	private BigDecimal lpDiscount;

	@Column(name = "rmb_price")
	private BigDecimal rmbPrice;
	
	@Column(name = "main_qp")
	private String mainQP;

	@Column(name = "lp_qp")
	private String lpQP;

	public CommodityMarketValue() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Commodity getCommodity() {
		return commodity;
	}

	public void setCommodity(Commodity commodity) {
		if(commodity!=null){
			this.commodity = commodity;
			this.commodityId = commodity.getId();
		}else{
			this.commodity = null;
			this.commodityId = null;
		}
	}
	
	

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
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

	public BigDecimal getRmbPrice() {
		return rmbPrice;
	}

	public void setRmbPrice(BigDecimal rmbPrice) {
		this.rmbPrice = rmbPrice;
	}

	public void setLpQP(String lpQP) {
		this.lpQP = lpQP;
	}

	
}