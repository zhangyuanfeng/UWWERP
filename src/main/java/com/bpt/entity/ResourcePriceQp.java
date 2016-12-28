package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the resource_price_qp database table.
 * 
 */
@Entity
@Table(name="resource_price_qp")
@NamedQuery(name="ResourcePriceQp.findAll", query="SELECT r FROM ResourcePriceQp r")
public class ResourcePriceQp implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="day_after")
	private Integer dayAfter;

	@Column(name="day_before")
	private Integer dayBefore;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="period_type_id")
	private Item periodTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="price_index_name_id")
	private PriceComponent priceIndexNameId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="reference_event_id")
	private Item referenceEventId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="contractresource_id")
	private Contractresource contractresource;

	public ResourcePriceQp() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}


	public Item getPeriodTypeId() {
		return periodTypeId;
	}

	public void setPeriodTypeId(Item periodTypeId) {
		this.periodTypeId = periodTypeId;
	}

	public PriceComponent getPriceIndexNameId() {
		return priceIndexNameId;
	}

	public void setPriceIndexNameId(PriceComponent priceIndexNameId) {
		this.priceIndexNameId = priceIndexNameId;
	}

	public Item getReferenceEventId() {
		return referenceEventId;
	}

	public void setReferenceEventId(Item referenceEventId) {
		this.referenceEventId = referenceEventId;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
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



}