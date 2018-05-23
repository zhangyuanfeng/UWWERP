package com.bpt.entity;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;


@SuppressWarnings("serial")
@Entity
@Table(name = "derivative_swap")
public class DerivativeSwap{

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "team_id")
	private Integer teamId;
	
	@Column(name = "swap_type")
	private String swapType;
	
	@Column(name = "swap_contract")
	private String swapContract;
	
	@Column(name = "strategic")
	private String strategic;
	
	@Column(name = "open_date")
	private Date openDate;
	
	@Column(name = "close_date")
	private Date closeDate;
	
	@Column(name = "open_broker")
	private String openBroker;
	
	@Column(name = "close_broker")
	private String closeBroker;
	
	@Column(name = "open_tradecode")
	private String openTradecode;
	
	@Column(name = "close_tradecode")
	private String closeTradecode;
	
	@Column(name = "open_price")
	private BigDecimal openPrice;
	
	@Column(name = "close_price")
	private BigDecimal closePrice;
	
	@Column(name = "open_qty")
	private Integer openQty;
	
	@Column(name = "size")
	private Integer size;
	
	@Column(name = "close_qty")
	private Integer closeQty;
	
	@Column(name = "open_commisson")
	private BigDecimal openCommisson;
	
	@Column(name = "close_commisson")
	private BigDecimal closeCommisson;
	
	@Column(name = "clear_fee")
	private BigDecimal clear_fee;
	
	@Column(name = "current_price")
	private BigDecimal currentPrice;
	
	@Column(name = "market_amount")
	private BigDecimal marketAmount;
	
	@Column(name = "profit")
	private BigDecimal profit;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getTeamId() {
		return teamId;
	}

	public void setTeamId(Integer teamId) {
		this.teamId = teamId;
	}

	public String getSwapType() {
		return swapType;
	}

	public void setSwapType(String swapType) {
		this.swapType = swapType;
	}

	public String getSwapContract() {
		return swapContract;
	}

	public void setSwapContract(String swapContract) {
		this.swapContract = swapContract;
	}

	public String getStrategic() {
		return strategic;
	}

	public void setStrategic(String strategic) {
		this.strategic = strategic;
	}

	public Date getOpenDate() {
		return openDate;
	}

	public void setOpenDate(Date openDate) {
		this.openDate = openDate;
	}

	public Date getCloseDate() {
		return closeDate;
	}

	public void setCloseDate(Date closeDate) {
		this.closeDate = closeDate;
	}

	public String getOpenBroker() {
		return openBroker;
	}

	public void setOpenBroker(String openBroker) {
		this.openBroker = openBroker;
	}

	public String getCloseBroker() {
		return closeBroker;
	}

	public void setCloseBroker(String closeBroker) {
		this.closeBroker = closeBroker;
	}

	public String getOpenTradecode() {
		return openTradecode;
	}

	public void setOpenTradecode(String openTradecode) {
		this.openTradecode = openTradecode;
	}

	public String getCloseTradecode() {
		return closeTradecode;
	}

	public void setCloseTradecode(String closeTradecode) {
		this.closeTradecode = closeTradecode;
	}

	public BigDecimal getOpenPrice() {
		return openPrice;
	}

	public void setOpenPrice(BigDecimal openPrice) {
		this.openPrice = openPrice;
	}

	public BigDecimal getClosePrice() {
		return closePrice;
	}

	public void setClosePrice(BigDecimal closePrice) {
		this.closePrice = closePrice;
	}

	public Integer getOpenQty() {
		return openQty;
	}

	public void setOpenQty(Integer openQty) {
		this.openQty = openQty;
	}

	public Integer getSize() {
		return size;
	}

	public void setSize(Integer size) {
		this.size = size;
	}

	public Integer getCloseQty() {
		return closeQty;
	}

	public void setCloseQty(Integer closeQty) {
		this.closeQty = closeQty;
	}

	public BigDecimal getOpenCommisson() {
		return openCommisson;
	}

	public void setOpenCommisson(BigDecimal openCommisson) {
		this.openCommisson = openCommisson;
	}

	public BigDecimal getCloseCommisson() {
		return closeCommisson;
	}

	public void setCloseCommisson(BigDecimal closeCommisson) {
		this.closeCommisson = closeCommisson;
	}

	public BigDecimal getClear_fee() {
		return clear_fee;
	}

	public void setClear_fee(BigDecimal clear_fee) {
		this.clear_fee = clear_fee;
	}

	public BigDecimal getCurrentPrice() {
		return currentPrice;
	}

	public void setCurrentPrice(BigDecimal currentPrice) {
		this.currentPrice = currentPrice;
	}

	public BigDecimal getMarketAmount() {
		return marketAmount;
	}

	public void setMarketAmount(BigDecimal marketAmount) {
		this.marketAmount = marketAmount;
	}

	public BigDecimal getProfit() {
		return profit;
	}

	public void setProfit(BigDecimal profit) {
		this.profit = profit;
	}
	
	
}
