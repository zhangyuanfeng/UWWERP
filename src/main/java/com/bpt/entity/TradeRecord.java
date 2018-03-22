package com.bpt.entity;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.listener.ContractresourceListener;
import com.bpt.listener.TradeRecordListener;

@Entity
@Table(name = "trade_record")
@EntityListeners({ TradeRecordListener.class })
public class TradeRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "commodity_id")
	private Integer commodityId;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trade_type")
	private Item tradeType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trade_method")
	private Item tradeMethod;

	@Column(name = "trade_date")
	private Date tradeDate;
	
	@Column(name = "price")
	private BigDecimal price;
	
	@Column(name = "qty")
	private BigDecimal qty;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settlement")
	private Item settlement;
	
	@Column(name = "laycan_start")
	private Date laycanStart;
	
	@Column(name = "laycan_end")
	private Date laycanEnd;
	
	@Column(name = "price_short")
	private String priceShort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "port")
	private Port port;
	
	@Column(name = "fe")
	private BigDecimal fe;
	
	@Column(name = "comment")
	private String comment;
	
	@Transient
	private String commodityName;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}


	public Item getTradeType() {
		return tradeType;
	}

	public void setTradeType(Item tradeType) {
		this.tradeType = tradeType;
	}

	public Item getTradeMethod() {
		return tradeMethod;
	}

	public void setTradeMethod(Item tradeMethod) {
		this.tradeMethod = tradeMethod;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public BigDecimal getQty() {
		return qty;
	}

	public void setQty(BigDecimal qty) {
		this.qty = qty;
	}

	public Item getSettlement() {
		return settlement;
	}

	public void setSettlement(Item settlement) {
		this.settlement = settlement;
	}

	public Date getLaycanStart() {
		return laycanStart;
	}

	public void setLaycanStart(Date laycanStart) {
		this.laycanStart = laycanStart;
	}

	public Date getLaycanEnd() {
		return laycanEnd;
	}

	public void setLaycanEnd(Date laycanEnd) {
		this.laycanEnd = laycanEnd;
	}

	public String getPriceShort() {
		return priceShort;
	}

	public void setPriceShort(String priceShort) {
		this.priceShort = priceShort;
	}

	public Port getPort() {
		return port;
	}

	public void setPort(Port port) {
		this.port = port;
	}

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public BigDecimal getFe() {
		return fe;
	}

	public void setFe(BigDecimal fe) {
		this.fe = fe;
	}

	public String getCommodityName() {
		return commodityName;
	}

	public void setCommodityName(String commodityName) {
		this.commodityName = commodityName;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}
	
	
}
