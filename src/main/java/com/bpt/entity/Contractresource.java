package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the contractresource database table.
 * 
 */
@Entity
@NamedQuery(name="Contractresource.findAll", query="SELECT c FROM Contractresource c")
public class Contractresource implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double quantity;
	
	@Column(name="balance_qty")
	private Double balQty;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "commodity_id")
	private Commodity commodity;
	
	@Column(name="tolerance_minus")
	private Double toleranceMinus;

	@Column(name="tolerance_plus")
	private Double tolerancePlus;
	
	@Column(name="price_short_form")
	private String priceDetail;
	
	@Column(name="price_formula")
	private String priceFormula;
	
	@Column(name="resource_ref")
	private String resourceRef;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "counterparty_resource")
	private Contractresource counterpartyResource;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "currency")
	private Item currency;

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

	
	
}