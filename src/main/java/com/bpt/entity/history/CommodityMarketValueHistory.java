package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.Item;
import com.bpt.listener.CommodityMarketValueAmendListener;
import com.bpt.listener.ContractresourceListener;

/**
 * The persistent class for the commodity_market_value database table.
 * 
 */
@Entity
@Table(name = "commodity_market_value_history")
public class CommodityMarketValueHistory implements BaseEntityHistory{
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
	
	@Column(name = "commodity_type_id")
	private Integer commodityType;
	
	@Column(name = "commodity_market_value_id")
	private Integer commodityMarketValueId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	public CommodityMarketValueHistory() {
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

	public Integer getCommodityType() {
		return commodityType;
	}

	public void setCommodityType(Integer commodityType) {
		this.commodityType = commodityType;
	}

	@Override
	public void paste(Object obj) {
		CommodityMarketValue commodityMarketValue = (CommodityMarketValue) obj;
		
		this.commodityId = commodityMarketValue.getCommodityId();
		
		if(commodityMarketValue.getCommodityType()!=null)
			this.commodityType = commodityMarketValue.getCommodityType().getId();
		
		this.discount = commodityMarketValue.getDiscount();
		this.lpDiscount = commodityMarketValue.getLpDiscount();
		this.lpQP = commodityMarketValue.getLpQP();
		this.mainQP = commodityMarketValue.getMainQP();
		this.premium = commodityMarketValue.getPremium();
		this.priceFormule = commodityMarketValue.getPriceFormule();
		this.rmbPrice = commodityMarketValue.getRmbPrice();
		this.commodityMarketValueId = commodityMarketValue.getId();
		
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public Integer getCommodityMarketValueId() {
		return commodityMarketValueId;
	}

	public void setCommodityMarketValueId(Integer commodityMarketValueId) {
		this.commodityMarketValueId = commodityMarketValueId;
	}

	
}