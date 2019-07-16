package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.listener.CommodityMarketValueAmendListener;
import com.bpt.listener.ContractresourceListener;

/**
 * The persistent class for the commodity_typical_value database table.
 * 
 */
@Entity
@Table(name = "commodity_market_value")
@NamedQuery(name = "CommodityMarketValue.findAll", query = "SELECT c FROM CommodityMarketValue c")
public class CommodityMarketValue implements Serializable, BaseEntity{
	
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "price_formule")
	private String priceFormule;

	@Column(name = "premium")
	private BigDecimal premium;

	@Column(name = "discount")
	private BigDecimal discount;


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
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "commodity_type_id")
	private Item commodityType;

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

	public Item getCommodityType() {
		return commodityType;
	}

	public void setCommodityType(Item commodityType) {
		this.commodityType = commodityType;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		CommodityMarketValue other = (CommodityMarketValue) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (priceFormule == null) {
			if (other.priceFormule != null)
				return false;
		} else if (!priceFormule.equals(other.priceFormule))
			return false;
		if (premium == null) {
			if (other.premium != null)
				return false;
		} else if (!premium.equals(other.premium))
			return false;
		if (discount == null) {
			if (other.discount != null)
				return false;
		} else if (!discount.equals(other.discount))
			return false;
		if (commodityId == null) {
			if (other.commodityId != null)
				return false;
		} else if (!commodityId.equals(other.commodityId))
			return false;
		if (lpDiscount == null) {
			if (other.lpDiscount != null)
				return false;
		} else if (!lpDiscount.equals(other.lpDiscount))
			return false;
		if (rmbPrice == null) {
			if (other.rmbPrice != null)
				return false;
		} else if (!rmbPrice.equals(other.rmbPrice))
			return false;
		if (mainQP == null) {
			if (other.mainQP != null)
				return false;
		} else if (!mainQP.equals(other.mainQP))
			return false;
		if (lpQP == null) {
			if (other.lpQP != null)
				return false;
		} else if (!lpQP.equals(other.lpQP))
			return false;
		if (commodityType == null) {
			if (other.commodityType != null)
				return false;
		} else if (!commodityType.equals(other.commodityType))
			return false;
		return true;
	}

	@Override
	public int hashCode() {
		final int prime = 35;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		CommodityMarketValue other = (CommodityMarketValue) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
	
}