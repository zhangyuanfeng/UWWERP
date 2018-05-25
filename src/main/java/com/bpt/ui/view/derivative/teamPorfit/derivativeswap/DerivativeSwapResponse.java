package com.bpt.ui.view.derivative.teamPorfit.derivativeswap;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;

public class DerivativeSwapResponse {

	private Integer id;

	private Integer teamId;

	private String teamName;

	private String swapType;

	private String swapContract;

	private String strategic;

	private Date openDate;

	private Date closeDate;

	private String openBroker;

	private String closeBroker;

	private String openTradecode;

	private String closeTradecode;

	private BigDecimal openPrice;

	private BigDecimal closePrice;

	private Integer openQty;

	private Integer size;

	private Integer closeQty;

	private BigDecimal openCommisson;

	private BigDecimal closeCommisson;

	private BigDecimal clearFee;

	private BigDecimal currentPrice;

	private BigDecimal marketAmount;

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

	public String getTeamName() {
		return teamName;
	}

	public void setTeamName(String teamName) {
		this.teamName = teamName;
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

	public BigDecimal getClearFee() {
		return clearFee;
	}

	public void setClearFee(BigDecimal clearFee) {
		this.clearFee = clearFee;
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
