package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Contractresource;

/**
 * The persistent class for the contractresource database table.
 * 
 */
@Entity
@Table(name = "contractresource_history")
public class ContractresourceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal quantity;

	@Column(name = "unit")
	private Integer uintId;

	@Column(name = "price_unit")
	private Integer priceUintId;

	@Column(name = "balance_qty")
	private BigDecimal balQty;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "commodity_id")
	private Integer commodityId;

	@Column(name = "tolerance_minus")
	private BigDecimal toleranceMinus;

	@Column(name = "tolerance_plus")
	private BigDecimal tolerancePlus;

	@Column(name = "price_short_form")
	private String priceDetail;

	@Column(name = "price_formula")
	private String priceFormula;

	@Column(name = "resource_ref")
	private String resourceRef;

	@Column(name = "counterparty_resource")
	private Integer counterpartyResourceId;

	@Column(name = "currency")
	private Integer currencyId;

	@Column(name = "provisional_QP_remarks")
	private String provisionalQPRemarks;

	@Column(name = "final_QP_remarks")
	private String finalQPRemarks;

	@Column(name = "laycan_start_date")
	private Date laycanStartDate;

	@Column(name = "laycan_end_date")
	private Date laycanEndDate;

	@Column(name = "latest_shipment_date")
	private Date latestShipmentDate;

	@Column(name = "latest_arrival_period_date")
	private Date latestArrivalPeriodDate;

	@Column(name = "load_port_id")
	private Integer loadPortId;

	@Column(name = "discharging_port_id")
	private Integer dischargingPortId;

	@Column(name = "incoterms_id")
	private Integer incotermsId;

	private String memo;

	@Column(name = "settlement_id")
	private Integer settlementId;

	@Column(name = "is_floor_price")
	private Boolean isFloorPrice;

	@Column(name = "floor_price_details")
	private String floorPriceDetails;

	@Column(name = "load_date_start")
	private Date loadDateStart;

	@Column(name = "load_date_end")
	private Date loadDateEnd;

	@Column(name = "unload_date_end")
	private Date unloadDateEnd;

	@Column(name = "fe_settlement_id")
	private Integer FeSettlementId;

	@Column(name = "chemical_settlement_id")
	private Integer ChemicalSettlementId;

	private String turntime;

	@Column(name = "demurrage_rate")
	private String demurrageRate;

	@Column(name = "contractresource_id")
	private Integer contractresourceId;

	@Column(name = "is_request_lc")
	private Boolean isRequestLc;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	@Column(name = "rmb_sales")
	private String rmbSales;
	
	@Column(name = "disport_rate")
	private BigDecimal disportRate;

	public String getRmbSales() {
		return rmbSales;
	}

	public void setRmbSales(String rmbSales) {
		this.rmbSales = rmbSales;
	}

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public ContractresourceHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getQuantity() {
		return this.quantity;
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
		return FeSettlementId;
	}

	public void setFeSettlementId(Integer feSettlementId) {
		FeSettlementId = feSettlementId;
	}

	public Integer getChemicalSettlementId() {
		return ChemicalSettlementId;
	}

	public void setChemicalSettlementId(Integer chemicalSettlementId) {
		ChemicalSettlementId = chemicalSettlementId;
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

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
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

	public Boolean getIsRequestLc() {
		return isRequestLc;
	}

	public void setIsRequestLc(Boolean isRequestLc) {
		this.isRequestLc = isRequestLc;
	}

	public BigDecimal getDisportRate() {
		return disportRate;
	}

	public void setDisportRate(BigDecimal disportRate) {
		this.disportRate = disportRate;
	}

	@Override
	public void paste(Object obj) {
		Contractresource contractresource = (Contractresource) obj;
		this.contractresourceId = contractresource.getId();
		this.balQty = contractresource.getBalQty();
		if (contractresource.getCommodityId() != null) {
			this.commodityId = contractresource.getCommodityId();
		} else {
			this.commodityId = null;
		}
		if (contractresource.getContract() != null) {
			this.contractId = contractresource.getContract().getId();
		} else {
			this.contractId = null;
		}
		if (contractresource.getCounterpartyResource() != null) {
			this.counterpartyResourceId = contractresource.getCounterpartyResource().getId();
		} else {
			this.counterpartyResourceId = null;
		}
		if (contractresource.getCurrency() != null) {
			this.currencyId = contractresource.getCurrency().getId();
		} else {
			this.currencyId = null;
		}
		this.demurrageRate = contractresource.getDemurrageRate();
		if (contractresource.getDischargingPort() != null) {
			this.dischargingPortId = contractresource.getDischargingPort().getId();
		} else {
			this.dischargingPortId = null;
		}
		if (contractresource.getIncoterms() != null) {
			this.incotermsId = contractresource.getIncoterms().getId();
		} else {
			this.incotermsId = null;
		}
		this.isFloorPrice = contractresource.getIsFloorPrice();
		this.latestArrivalPeriodDate = contractresource.getLatestArrivalPeriodDate();
		this.latestShipmentDate = contractresource.getLatestShipmentDate();
		this.laycanEndDate = contractresource.getLaycanEndDate();
		this.laycanStartDate = contractresource.getLaycanStartDate();
		this.loadDateEnd = contractresource.getLoadDateEnd();
		this.loadDateStart = contractresource.getLoadDateStart();
		if (contractresource.getLoadPort() != null) {
			this.loadPortId = contractresource.getLoadPort().getId();
		} else {
			this.loadPortId = null;
		}
		this.memo = contractresource.getMemo();
		this.priceDetail = contractresource.getPriceDetail();
		this.priceFormula = contractresource.getPriceFormula();
		if (contractresource.getPriceUint() != null) {
			this.priceUintId = contractresource.getPriceUint().getId();
		} else {
			this.priceUintId = null;
		}
		this.provisionalQPRemarks = contractresource.getProvisionalQPRemarks();
		this.quantity = contractresource.getQuantity();
		this.resourceRef = contractresource.getResourceRef();
		this.turntime = contractresource.getTurntime();
		this.toleranceMinus = contractresource.getToleranceMinus();
		this.tolerancePlus = contractresource.getTolerancePlus();
		if (contractresource.getUint() != null) {
			this.uintId = contractresource.getUint().getId();
		} else {
			this.uintId = null;
		}
		this.unloadDateEnd = contractresource.getUnloadDateEnd();

		if (contractresource.getSettlement() != null) {
			this.settlementId = contractresource.getSettlement().getId();
		} else {
			this.settlementId = null;
		}

		this.isRequestLc = contractresource.getIsFloorPrice();
		this.databaseId = contractresource.getDatabaseId();
		this.databaseName = contractresource.getDatabaseName();
		this.rmbSales = contractresource.getRmbSales();
		this.disportRate = contractresource.getDisportRate();
	}

}