package com.bpt.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Transient;

/**
 * The persistent class for the contractresource database table.
 * 
 */
@Entity
@NamedQuery(name = "Contractresource.findAll", query = "SELECT c FROM Contractresource c")
public class Contractresource implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double quantity;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "unit")
	private Item uint;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_unit")
	private Item priceUint;

	@Column(name = "balance_qty")
	private Double balQty;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "commodity_id")
	private Commodity commodity;

	@Column(name = "tolerance_minus")
	private Double toleranceMinus;

	@Column(name = "tolerance_plus")
	private Double tolerancePlus;

	@Column(name = "price_short_form")
	private String priceDetail;

	@Column(name = "price_formula")
	private String priceFormula;

	@Column(name = "resource_ref")
	private String resourceRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_resource")
	private Contractresource counterpartyResource;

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
	
	@Column(name = "pre_insurance")
	private String preInsurance;

	// 用于增加资源单 设置价格信息时 临时存储价格信息
	@Transient
	private List<ContractResourcePrice> contractResourcePrices = new ArrayList<ContractResourcePrice>();

	public Contractresource() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getQuantity() {
		return this.quantity;
	}

	public void setQuantity(Double quantity) {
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

	public Double getToleranceMinus() {
		return toleranceMinus;
	}

	public void setToleranceMinus(Double toleranceMinus) {
		this.toleranceMinus = toleranceMinus;
	}

	public Double getTolerancePlus() {
		return tolerancePlus;
	}

	public void setTolerancePlus(Double tolerancePlus) {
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

	public Commodity getCommodity() {
		return commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Contractresource getCounterpartyResource() {
		return counterpartyResource;
	}

	public void setCounterpartyResource(Contractresource counterpartyResource) {
		this.counterpartyResource = counterpartyResource;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public Double getBalQty() {
		return balQty;
	}

	public void setBalQty(Double balQty) {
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

	public void addContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		if (this.contractResourcePrices.contains(contractResourcePrice)) {
			return;
		}
		if (contractResourcePrice.getId() == null) {
			contractResourcePrice.setId(this.contractResourcePrices.size() * (-1));
		}
		this.contractResourcePrices.add(contractResourcePrice);
	}

	public void addContractResourcePrice(List<ContractResourcePrice> contractResourcePrices) {

		for (ContractResourcePrice price : contractResourcePrices) {
			this.addContractResourcePrice(price);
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

	/**
	 * 更新列表中的信息
	 * 
	 * @param contractResourcePrice
	 */
	public void updateContractResourcePrice(ContractResourcePrice contractResourcePrice) {

		Boolean has = false;
		for (ContractResourcePrice price : contractResourcePrices) {
			// 如果已存在List中
			if (price == contractResourcePrice) {
				has = true;
				break;
			}
		}
		if (!has) {
			contractResourcePrices.add(contractResourcePrice);
		}
	}

}