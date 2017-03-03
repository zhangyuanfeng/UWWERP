package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

/**
 * The persistent class for the resource_price_qp database table.
 * 
 */
@Entity
@Table(name = "resource_price_qp")
@NamedQuery(name = "ResourcePriceQp.findAll", query = "SELECT r FROM ResourcePriceQp r")
public class ResourcePriceQp implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "day_after")
	private Integer dayAfter;

	@Column(name = "day_before")
	private Integer dayBefore;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "period_type_id")
	private Item periodTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_index_name_id")
	private PriceIndex priceIndexNameId;

	@Column(name = "price_index_name")
	private String priceIndexName;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "reference_event_id")
	private ContractShipmentEvent referenceEventId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_price_id")
	private ContractResourcePrice contractResourcePrice;

	public ResourcePriceQp() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getPeriodTypeId() {
		return periodTypeId;
	}

	public void setPeriodTypeId(Item periodTypeId) {
		this.periodTypeId = periodTypeId;
	}

	public PriceIndex getPriceIndexNameId() {
		return priceIndexNameId;
	}

	public void setPriceIndexNameId(PriceIndex priceIndexNameId) {
		this.priceIndexNameId = priceIndexNameId;
	}

	public ContractShipmentEvent getReferenceEventId() {
		return referenceEventId;
	}

	public void setReferenceEventId(ContractShipmentEvent referenceEventId) {
		this.referenceEventId = referenceEventId;
	}

	public ContractResourcePrice getContractResourcePrice() {
		return contractResourcePrice;
	}

	public void setContractResourcePrice(ContractResourcePrice contractResourcePrice) {
		this.contractResourcePrice = contractResourcePrice;
	}

	public Integer getDayAfter() {
		return dayAfter;
	}

	public void setDayAfter(Integer dayAfter) {
		this.dayAfter = dayAfter;
	}

	public Integer getDayBefore() {
		return dayBefore;
	}

	public void setDayBefore(Integer dayBefore) {
		this.dayBefore = dayBefore;
	}

	public String getPriceIndexName() {
		return priceIndexName;
	}

	public void setPriceIndexName(String priceIndexName) {
		this.priceIndexName = priceIndexName;
	}

}