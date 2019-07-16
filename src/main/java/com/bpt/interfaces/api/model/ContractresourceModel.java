package com.bpt.interfaces.api.model;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.bpt.entity.Item;

public class ContractresourceModel {

	private String databaseName;

	private Integer databaseId;

	private BigDecimal quantity;

	private Integer uintId;

	private Integer priceUintId;

	private BigDecimal balQty;

	private Integer contractId;

	private Integer commodityId;

	private BigDecimal toleranceMinus;

	private BigDecimal tolerancePlus;

	private String priceDetail;

	private String priceFormula;

	private String resourceRef;

	private Integer counterpartyResourceId;

	private Integer currencyId;

	private String provisionalQPRemarks;

	private String finalQPRemarks;

	private Date laycanStartDate;

	private Date laycanEndDate;

	private Date latestShipmentDate;

	private Date latestArrivalPeriodDate;

	private Integer loadPortId;

	private Integer dischargingPortId;

	private Integer basisPortId;

	private Integer incotermsId;

	private String memo;

	private Integer settlementId;

	private Boolean isFloorPrice;

	private String floorPriceDetails;

	private Date loadDateStart;

	private Date loadDateEnd;

	private Date unloadDateEnd;

	private Integer feSettlementId;

	private Integer chemicalSettlementId;

	private String turntime;

	private String demurrageRate;

	private Date latestLcDate;

	private String latestLcDateDesc;

	private Date latestCiqDate;
	private String latestCiqDateDesc;

	private String preInsurance;

	private Boolean isRequestLc;

	private Date requestLCIssueDate;
	
	private String rmbSales;
	
	private String shipName;
	
	private BigDecimal disportRate;
	
	private String buyback;
	
	private Integer niType;

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Integer getUintId() {
		return uintId;
	}

	public void setUintId(Integer uintId) {
		this.uintId = uintId;
	}

	public Integer getPriceUintId() {
		return priceUintId;
	}

	public void setPriceUintId(Integer priceUintId) {
		this.priceUintId = priceUintId;
	}

	public BigDecimal getBalQty() {
		return balQty;
	}

	public void setBalQty(BigDecimal balQty) {
		this.balQty = balQty;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public BigDecimal getToleranceMinus() {
		return toleranceMinus;
	}

	public void setToleranceMinus(BigDecimal toleranceMinus) {
		this.toleranceMinus = toleranceMinus;
	}

	public BigDecimal getTolerancePlus() {
		return tolerancePlus;
	}

	public void setTolerancePlus(BigDecimal tolerancePlus) {
		this.tolerancePlus = tolerancePlus;
	}

	public String getPriceDetail() {
		return priceDetail;
	}

	public void setPriceDetail(String priceDetail) {
		this.priceDetail = priceDetail;
	}

	public String getPriceFormula() {
		return priceFormula;
	}

	public void setPriceFormula(String priceFormula) {
		this.priceFormula = priceFormula;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Integer getCounterpartyResourceId() {
		return counterpartyResourceId;
	}

	public void setCounterpartyResourceId(Integer counterpartyResourceId) {
		this.counterpartyResourceId = counterpartyResourceId;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public String getProvisionalQPRemarks() {
		return provisionalQPRemarks;
	}

	public void setProvisionalQPRemarks(String provisionalQPRemarks) {
		this.provisionalQPRemarks = provisionalQPRemarks;
	}

	public String getFinalQPRemarks() {
		return finalQPRemarks;
	}

	public void setFinalQPRemarks(String finalQPRemarks) {
		this.finalQPRemarks = finalQPRemarks;
	}

	public Date getLaycanStartDate() {
		return laycanStartDate;
	}

	public void setLaycanStartDate(Date laycanStartDate) {
		this.laycanStartDate = laycanStartDate;
	}

	public Date getLaycanEndDate() {
		return laycanEndDate;
	}

	public void setLaycanEndDate(Date laycanEndDate) {
		this.laycanEndDate = laycanEndDate;
	}

	public Date getLatestShipmentDate() {
		return latestShipmentDate;
	}

	public void setLatestShipmentDate(Date latestShipmentDate) {
		this.latestShipmentDate = latestShipmentDate;
	}

	public Date getLatestArrivalPeriodDate() {
		return latestArrivalPeriodDate;
	}

	public void setLatestArrivalPeriodDate(Date latestArrivalPeriodDate) {
		this.latestArrivalPeriodDate = latestArrivalPeriodDate;
	}

	public Integer getLoadPortId() {
		return loadPortId;
	}

	public void setLoadPortId(Integer loadPortId) {
		this.loadPortId = loadPortId;
	}

	public Integer getDischargingPortId() {
		return dischargingPortId;
	}

	public void setDischargingPortId(Integer dischargingPortId) {
		this.dischargingPortId = dischargingPortId;
	}

	public Integer getBasisPortId() {
		return basisPortId;
	}

	public void setBasisPortId(Integer basisPortId) {
		this.basisPortId = basisPortId;
	}

	public Integer getIncotermsId() {
		return incotermsId;
	}

	public void setIncotermsId(Integer incotermsId) {
		this.incotermsId = incotermsId;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Integer getSettlementId() {
		return settlementId;
	}

	public void setSettlementId(Integer settlementId) {
		this.settlementId = settlementId;
	}

	public Boolean getIsFloorPrice() {
		return isFloorPrice;
	}

	public void setIsFloorPrice(Boolean isFloorPrice) {
		this.isFloorPrice = isFloorPrice;
	}

	public String getFloorPriceDetails() {
		return floorPriceDetails;
	}

	public void setFloorPriceDetails(String floorPriceDetails) {
		this.floorPriceDetails = floorPriceDetails;
	}

	public Date getLoadDateStart() {
		return loadDateStart;
	}

	public void setLoadDateStart(Date loadDateStart) {
		this.loadDateStart = loadDateStart;
	}

	public Date getLoadDateEnd() {
		return loadDateEnd;
	}

	public void setLoadDateEnd(Date loadDateEnd) {
		this.loadDateEnd = loadDateEnd;
	}

	public Date getUnloadDateEnd() {
		return unloadDateEnd;
	}

	public void setUnloadDateEnd(Date unloadDateEnd) {
		this.unloadDateEnd = unloadDateEnd;
	}

	public Integer getFeSettlementId() {
		return feSettlementId;
	}

	public void setFeSettlementId(Integer feSettlementId) {
		this.feSettlementId = feSettlementId;
	}

	public Integer getChemicalSettlementId() {
		return chemicalSettlementId;
	}

	public void setChemicalSettlementId(Integer chemicalSettlementId) {
		this.chemicalSettlementId = chemicalSettlementId;
	}

	public String getTurntime() {
		return turntime;
	}

	public void setTurntime(String turntime) {
		this.turntime = turntime;
	}

	public String getDemurrageRate() {
		return demurrageRate;
	}

	public void setDemurrageRate(String demurrageRate) {
		this.demurrageRate = demurrageRate;
	}

	public Date getLatestLcDate() {
		return latestLcDate;
	}

	public void setLatestLcDate(Date latestLcDate) {
		this.latestLcDate = latestLcDate;
	}

	public String getLatestLcDateDesc() {
		return latestLcDateDesc;
	}

	public void setLatestLcDateDesc(String latestLcDateDesc) {
		this.latestLcDateDesc = latestLcDateDesc;
	}

	public Date getLatestCiqDate() {
		return latestCiqDate;
	}

	public void setLatestCiqDate(Date latestCiqDate) {
		this.latestCiqDate = latestCiqDate;
	}

	public String getLatestCiqDateDesc() {
		return latestCiqDateDesc;
	}

	public void setLatestCiqDateDesc(String latestCiqDateDesc) {
		this.latestCiqDateDesc = latestCiqDateDesc;
	}

	public String getPreInsurance() {
		return preInsurance;
	}

	public void setPreInsurance(String preInsurance) {
		this.preInsurance = preInsurance;
	}

	public Boolean getIsRequestLc() {
		return isRequestLc;
	}

	public void setIsRequestLc(Boolean isRequestLc) {
		this.isRequestLc = isRequestLc;
	}

	public Date getRequestLCIssueDate() {
		return requestLCIssueDate;
	}

	public void setRequestLCIssueDate(Date requestLCIssueDate) {
		this.requestLCIssueDate = requestLCIssueDate;
	}

	public String getRmbSales() {
		return rmbSales;
	}

	public void setRmbSales(String rmbSales) {
		this.rmbSales = rmbSales;
	}

	public String getShipName() {
		return shipName;
	}

	public void setShipName(String shipName) {
		this.shipName = shipName;
	}

	public BigDecimal getDisportRate() {
		return disportRate;
	}

	public void setDisportRate(BigDecimal disportRate) {
		this.disportRate = disportRate;
	}

	public String getBuyback() {
		return buyback;
	}

	public void setBuyback(String buyback) {
		this.buyback = buyback;
	}

	public Integer getNiType() {
		return niType;
	}

	public void setNiType(Integer niType) {
		this.niType = niType;
	}

	
}
