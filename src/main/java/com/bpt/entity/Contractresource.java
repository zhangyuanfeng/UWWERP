package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Transient;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.listener.AutowireHelper;
import com.bpt.listener.ContractresourceListener;
import com.bpt.service.CommodityService;

/**
 * The persistent class for the contractresource database table.
 *
 */
@Entity
@EntityListeners({ ContractresourceListener.class })
@NamedQuery(name = "Contractresource.findAll", query = "SELECT c FROM Contractresource c")
public class Contractresource implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal quantity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "unit")
	private Item uint;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_unit")
	private Item priceUint;

	@Column(name = "balance_qty")
	private BigDecimal balQty;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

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
	
	@Column(name = "buyback")
	private String buyback;

	@Transient
	private Contractresource counterpartyResource;

	@Column(name = "counterparty_resource")
	private Integer counterpartyResourceId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency")
	private Item currency;

	// 2017-02-12 BE-63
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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "load_port_id")
	private Port loadPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "discharging_port_id")
	private Port dischargingPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "basis_port_id")
	private Port basisPort;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "incoterms_id")
	private Item incoterms;

	private String memo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settlement_id")
	private Item Settlement;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "fe_settlement_id")
	private Item FeSettlement;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "chemical_settlement_id")
	private Item ChemicalSettlement;

	private String turntime;

	@Column(name = "demurrage_rate")
	private String demurrageRate;

	@Column(name = "latest_lc_date")
	private Date latestLcDate;

	@Column(name = "latest_lc_date_desc")
	private String latestLcDateDesc;

	@Column(name = "latest_ciq_date")
	private Date latestCiqDate;

	@Column(name = "latest_ciq_date_desc")
	private String latestCiqDateDesc;

	@Column(name = "final_invoice")
	private String finalInvoice;
	
	@Column(name = "pre_insurance")
	private String preInsurance;

	@Column(name = "is_request_lc")
	private Boolean isRequestLc;

	@Column(name = "request_lc_issue_date")
	private Date requestLCIssueDate;

	// 用于增加资源单 设置价格信息时 临时存储价格信息
	@Transient
	private List<ContractResourcePrice> contractResourcePrices = new ArrayList<ContractResourcePrice>();

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	@Column(name = "rmb_sales")
	private String rmbSales;
	
	@Column(name = "ship")
	private String shipName;
	
	@Column(name = "disport_rate")
	private BigDecimal disportRate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ni_type")
	private Item niType;
	
	@Column(name = "qp_month")
	private Date qpMonth;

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

	public Contractresource() {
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

	public Item getUint() {
		return uint;
	}

	public void setUint(Item uint) {
		this.uint = uint;
	}

	public Contract getContract() {
		return this.contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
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

	public Contractresource getCounterpartyResource() {
		return this.counterpartyResource;
	}

	public void setCounterpartyResource(Contractresource counterpartyResource) {
		if (counterpartyResource != null) {
			this.counterpartyResourceId = counterpartyResource.getId();
			this.counterpartyResource = counterpartyResource;
		} else {
			this.counterpartyResourceId = null;
			this.counterpartyResource = null;
		}
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public BigDecimal getBalQty() {
		return balQty;
	}

	public void setBalQty(BigDecimal balQty) {
		this.balQty = balQty;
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

	public Port getLoadPort() {
		return loadPort;
	}

	public void setLoadPort(Port loadPort) {
		this.loadPort = loadPort;
	}

	public Port getDischargingPort() {
		return dischargingPort;
	}

	public void setDischargingPort(Port dischargingPort) {
		this.dischargingPort = dischargingPort;
	}

	public Item getIncoterms() {
		return incoterms;
	}

	public void setIncoterms(Item incoterms) {
		this.incoterms = incoterms;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Item getSettlement() {
		return Settlement;
	}

	public void setSettlement(Item settlement) {
		Settlement = settlement;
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

	public Item getFeSettlement() {
		return FeSettlement;
	}

	public void setFeSettlement(Item feSettlement) {
		FeSettlement = feSettlement;
	}

	public Item getChemicalSettlement() {
		return ChemicalSettlement;
	}

	public void setChemicalSettlement(Item chemicalSettlement) {
		ChemicalSettlement = chemicalSettlement;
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

	public Integer getCounterpartyResourceId() {
		return counterpartyResourceId;
	}

	public void setCounterpartyResourceId(Integer counterpartyResourceId) {
		this.counterpartyResourceId = counterpartyResourceId;
	}

	public void setContractResourcePrices(List<ContractResourcePrice> contractResourcePrices) {
		this.contractResourcePrices = contractResourcePrices;
	}

	public void addContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		// if (this.contractResourcePrices.contains(contractResourcePrice)) {
		// return;
		// }
		// if (contractResourcePrice.getId() == null) {
		// contractResourcePrice.setId(this.contractResourcePrices.size() *
		// (-1));
		// }
		this.contractResourcePrices.add(contractResourcePrice);
	}

	public void addContractResourcePrice(List<ContractResourcePrice> contractResourcePrices) {
		for (ContractResourcePrice price : contractResourcePrices) {
			this.addContractResourcePrice(price);
		}
	}

	public void remove(ContractResourcePrice contractResourcePrice) {
		for (int i = 0; i < contractResourcePrices.size(); i++) {
			if (contractResourcePrices.get(i) == contractResourcePrice) {
				contractResourcePrices.remove(i);
			}
		}
	}

	public List<ContractResourcePrice> getContractResourcePrices() {
		return this.contractResourcePrices;
	}

	public void clearContractResourcePrice() {
		this.contractResourcePrices.clear();
	}

	public Item getPriceUint() {
		return priceUint;
	}

	public void setPriceUint(Item priceUint) {
		this.priceUint = priceUint;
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

	public Port getBasisPort() {
		return basisPort;
	}

	public void setBasisPort(Port basisPort) {
		this.basisPort = basisPort;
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
	
	

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	
	public String getShipName() {
		return shipName;
	}

	public void setShipName(String shipName) {
		this.shipName = shipName;
	}

	
	public String getFinalInvoice() {
		return finalInvoice;
	}

	public void setFinalInvoice(String finalInvoice) {
		this.finalInvoice = finalInvoice;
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
	
	public Item getNiType() {
		return niType;
	}

	public void setNiType(Item niType) {
		this.niType = niType;
	}

	public void setBuyback(String buyback) {
		this.buyback = buyback;
	}
	
	

	public Date getQpMonth() {
		return qpMonth;
	}

	public void setQpMonth(Date qpMonth) {
		this.qpMonth = qpMonth;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		result = prime * result + ((resourceRef == null) ? 0 : resourceRef.hashCode());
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
		Contractresource other = (Contractresource) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (resourceRef == null) {
			if (other.resourceRef != null)
				return false;
		} else if (!resourceRef.equals(other.resourceRef))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Contractresource other = (Contractresource) obj;
		if (ChemicalSettlement == null) {
			if (other.ChemicalSettlement != null)
				return false;
		} else if (!ChemicalSettlement.equals(other.ChemicalSettlement))
			return false;
		if (FeSettlement == null) {
			if (other.FeSettlement != null)
				return false;
		} else if (!FeSettlement.equals(other.FeSettlement))
			return false;
		if (Settlement == null) {
			if (other.Settlement != null)
				return false;
		} else if (!Settlement.equals(other.Settlement))
			return false;
		if (balQty == null) {
			if (other.balQty != null)
				return false;
		} else if (!balQty.equals(other.balQty))
			return false;
		if (contract == null) {
			if (other.contract != null)
				return false;
		} else if (!contract.equals(other.contract))
			return false;
		if (contractResourcePrices == null) {
			if (other.contractResourcePrices != null)
				return false;
		} else if (!contractResourcePrices.equals(other.contractResourcePrices))
			return false;
		if (counterpartyResource == null) {
			if (other.counterpartyResource != null)
				return false;
		} else if (!counterpartyResource.equals(other.counterpartyResource))
			return false;
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (demurrageRate == null) {
			if (other.demurrageRate != null)
				return false;
		} else if (!demurrageRate.equals(other.demurrageRate))
			return false;
		if (dischargingPort == null) {
			if (other.dischargingPort != null)
				return false;
		} else if (!dischargingPort.equals(other.dischargingPort))
			return false;
		if (finalQPRemarks == null) {
			if (other.finalQPRemarks != null)
				return false;
		} else if (!finalQPRemarks.equals(other.finalQPRemarks))
			return false;
		if (floorPriceDetails == null) {
			if (other.floorPriceDetails != null)
				return false;
		} else if (!floorPriceDetails.equals(other.floorPriceDetails))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (incoterms == null) {
			if (other.incoterms != null)
				return false;
		} else if (!incoterms.equals(other.incoterms))
			return false;
		if (isFloorPrice == null) {
			if (other.isFloorPrice != null)
				return false;
		} else if (!isFloorPrice.equals(other.isFloorPrice))
			return false;
		if (latestArrivalPeriodDate == null) {
			if (other.latestArrivalPeriodDate != null)
				return false;
		} else if (!latestArrivalPeriodDate.equals(other.latestArrivalPeriodDate))
			return false;
		if (latestShipmentDate == null) {
			if (other.latestShipmentDate != null)
				return false;
		} else if (!latestShipmentDate.equals(other.latestShipmentDate))
			return false;
		if (laycanEndDate == null) {
			if (other.laycanEndDate != null)
				return false;
		} else if (!laycanEndDate.equals(other.laycanEndDate))
			return false;
		if (laycanStartDate == null) {
			if (other.laycanStartDate != null)
				return false;
		} else if (!laycanStartDate.equals(other.laycanStartDate))
			return false;
		if (loadDateEnd == null) {
			if (other.loadDateEnd != null)
				return false;
		} else if (!loadDateEnd.equals(other.loadDateEnd))
			return false;
		if (loadDateStart == null) {
			if (other.loadDateStart != null)
				return false;
		} else if (!loadDateStart.equals(other.loadDateStart))
			return false;
		if (loadPort == null) {
			if (other.loadPort != null)
				return false;
		} else if (!loadPort.equals(other.loadPort))
			return false;
		if (memo == null) {
			if (other.memo != null)
				return false;
		} else if (!memo.equals(other.memo))
			return false;
		if (priceDetail == null) {
			if (other.priceDetail != null)
				return false;
		} else if (!priceDetail.equals(other.priceDetail))
			return false;
		if (priceFormula == null) {
			if (other.priceFormula != null)
				return false;
		} else if (!priceFormula.equals(other.priceFormula))
			return false;
		if (priceUint == null) {
			if (other.priceUint != null)
				return false;
		} else if (!priceUint.equals(other.priceUint))
			return false;
		if (provisionalQPRemarks == null) {
			if (other.provisionalQPRemarks != null)
				return false;
		} else if (!provisionalQPRemarks.equals(other.provisionalQPRemarks))
			return false;
		if (quantity == null) {
			if (other.quantity != null)
				return false;
		} else if (!quantity.equals(other.quantity))
			return false;
		if (resourceRef == null) {
			if (other.resourceRef != null)
				return false;
		} else if (!resourceRef.equals(other.resourceRef))
			return false;
		if (toleranceMinus == null) {
			if (other.toleranceMinus != null)
				return false;
		} else if (!toleranceMinus.equals(other.toleranceMinus))
			return false;
		if (tolerancePlus == null) {
			if (other.tolerancePlus != null)
				return false;
		} else if (!tolerancePlus.equals(other.tolerancePlus))
			return false;
		if (turntime == null) {
			if (other.turntime != null)
				return false;
		} else if (!turntime.equals(other.turntime))
			return false;
		if (uint == null) {
			if (other.uint != null)
				return false;
		} else if (!uint.equals(other.uint))
			return false;
		if (unloadDateEnd == null) {
			if (other.unloadDateEnd != null)
				return false;
		} else if (!unloadDateEnd.equals(other.unloadDateEnd))
			return false;
		if (isRequestLc == null) {
			if (other.isRequestLc != null)
				return false;
		} else if (!isRequestLc.equals(other.isRequestLc))
			return false;
		if (databaseId == null) {
			if (other.databaseId != null)
				return false;
		} else if (!databaseId.equals(other.databaseId))
			return false;
		if (databaseName == null) {
			if (other.databaseName != null)
				return false;
		} else if (!databaseName.equals(other.databaseName))
			return false;
		if (rmbSales == null) {
			if (other.rmbSales != null)
				return false;
		} else if (!rmbSales.equals(other.rmbSales))
			return false;
		if (shipName == null) {
			if (other.shipName != null)
				return false;
		} else if (!shipName.equals(other.shipName))
			return false;	
		if (disportRate == null) {
			if (other.disportRate != null)
				return false;
		} else if (!disportRate.equals(other.disportRate))
			return false;
	
		return true;
	}


}