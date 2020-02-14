package com.bpt.entity;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "contract_resource_forcast")
public class ContractResourcePriceForcast {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_resource_id")
	private Contractresource contractresource;
	
	@Column(name = "qp_start_time")
	private Date qpStart;
	
	@Column(name = "qp_end_time")
	private Date qpEnd;	
	
	@Column(name = "qp_event_date")
	private Date qpEventDate;	

	@Column(name = "pro_unit_price")
	private BigDecimal proUnitPrice;
	
	@Column(name = "pro_price")
	private BigDecimal proPrice;

	@Column(name = "final_unit_price")
	private BigDecimal finalUnitPrice;
	
	@Column(name = "freight_unit_price")
	private BigDecimal freightUnitPrice;
	
	@Column(name = "lc_due_date")
	private Date lcDueDate;
	
	@Column(name = "commission_unit_price")
	private BigDecimal commissionUnitPrice;
	
	public BigDecimal getFreightUnitPrice() {
		return freightUnitPrice;
	}

	public void setFreightUnitPrice(BigDecimal freightUnitPrice) {
		this.freightUnitPrice = freightUnitPrice;
	}

	@Column(name = "final_price")
	private BigDecimal finalPrice;
	
	@Column(name = "quantity")
	private BigDecimal quantity;
	
	@Column(name = "has_qp")
	private Integer hasQP;
	
	@Column(name = "pricecenter_pro")
	private BigDecimal pricecenterPro;
	
	@Column(name = "pricecenter_mtd")
	private BigDecimal pricecenterMTD;
	
	@Column(name = "pricecenter_final")
	private BigDecimal pricecenterFinal;

	@Column(name = "out_lc_amount")
	private BigDecimal outLCAmount;
	
	@Column(name = "nor_date")
	private Date norDate;	
	
	@Column(name = "market_price")
	private BigDecimal marketPrice;
	
	@Column(name = "market_amount")
	private BigDecimal marketAmount;
	
	@Column(name = "current_mtd")
	private BigDecimal currentMTD;
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
	}

	public Date getQpStart() {
		return qpStart;
	}

	public void setQpStart(Date qpStart) {
		this.qpStart = qpStart;
	}

	public Date getQpEnd() {
		return qpEnd;
	}

	public void setQpEnd(Date qpEnd) {
		this.qpEnd = qpEnd;
	}

	public BigDecimal getProUnitPrice() {
		return proUnitPrice;
	}

	public void setProUnitPrice(BigDecimal proUnitPrice) {
		this.proUnitPrice = proUnitPrice;
	}

	public BigDecimal getProPrice() {
		return proPrice;
	}

	public void setProPrice(BigDecimal proPrice) {
		this.proPrice = proPrice;
	}

	public BigDecimal getFinalUnitPrice() {
		return finalUnitPrice;
	}

	public void setFinalUnitPrice(BigDecimal finalUnitPrice) {
		this.finalUnitPrice = finalUnitPrice;
	}

	public BigDecimal getFinalPrice() {
		return finalPrice;
	}

	public void setFinalPrice(BigDecimal finalPrice) {
		this.finalPrice = finalPrice;
	}

	public Date getQpEventDate() {
		return qpEventDate;
	}

	public void setQpEventDate(Date qpEventDate) {
		this.qpEventDate = qpEventDate;
	}

	public Integer getHasQP() {
		return hasQP;
	}

	public void setHasQP(Integer hasQP) {
		this.hasQP = hasQP;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getPricecenterPro() {
		return pricecenterPro;
	}

	public void setPricecenterPro(BigDecimal pricecenterPro) {
		this.pricecenterPro = pricecenterPro;
	}

	public BigDecimal getPricecenterMTD() {
		return pricecenterMTD;
	}

	public void setPricecenterMTD(BigDecimal pricecenterMTD) {
		this.pricecenterMTD = pricecenterMTD;
	}

	public BigDecimal getPricecenterFinal() {
		return pricecenterFinal;
	}

	public void setPricecenterFinal(BigDecimal pricecenterFinal) {
		this.pricecenterFinal = pricecenterFinal;
	}

	public BigDecimal getOutLCAmount() {
		return outLCAmount;
	}

	public void setOutLCAmount(BigDecimal outLCAmount) {
		this.outLCAmount = outLCAmount;
	}

	public Date getNorDate() {
		return norDate;
	}

	public void setNorDate(Date norDate) {
		this.norDate = norDate;
	}

	public BigDecimal getMarketPrice() {
		return marketPrice;
	}

	public void setMarketPrice(BigDecimal marketPrice) {
		this.marketPrice = marketPrice;
	}

	public BigDecimal getMarketAmount() {
		return marketAmount;
	}

	public void setMarketAmount(BigDecimal marketAmount) {
		this.marketAmount = marketAmount;
	}

	public Date getLcDueDate() {
		return lcDueDate;
	}

	public void setLcDueDate(Date lcDueDate) {
		this.lcDueDate = lcDueDate;
	}

	public BigDecimal getCurrentMTD() {
		return currentMTD;
	}

	public void setCurrentMTD(BigDecimal currentMTD) {
		this.currentMTD = currentMTD;
	}

	public BigDecimal getCommissionUnitPrice() {
		return commissionUnitPrice;
	}

	public void setCommissionUnitPrice(BigDecimal commissionUnitPrice) {
		this.commissionUnitPrice = commissionUnitPrice;
	}

	
	
}
