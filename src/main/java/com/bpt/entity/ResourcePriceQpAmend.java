package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;

/**
 * The persistent class for the resource_price_qp database table.
 * 
 */
@Entity
@Table(name = "resource_price_qp_amend")
@NamedQuery(name = "ResourcePriceQpAmend.findAll", query = "SELECT r FROM ResourcePriceQpAmend r")
public class ResourcePriceQpAmend implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "precision_value")
	private Integer precisionValue;

	@Column(name = "day_after")
	private Integer dayAfter;

	@Column(name = "day_before")
	private Integer dayBefore;

	@Column(name = "period_start_date")
	private Date startDay;

	@Column(name = "period_end_date")
	private Date endDay;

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
	private Item referenceEventId;


	@Column(name = "contractresource_price_id")
	private int contractresourcePriceId ;

	public ResourcePriceQpAmend() {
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

	public Item getReferenceEventId() {
		return referenceEventId;
	}

	public void setReferenceEventId(Item referenceEventId) {
		this.referenceEventId = referenceEventId;
	}


	public int getContractresourcePriceId() {
		return contractresourcePriceId;
	}

	public void setContractresourcePriceId(int contractresourcePriceId) {
		this.contractresourcePriceId = contractresourcePriceId;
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

	public Date getStartDay() {
		return startDay;
	}

	public void setStartDay(Date startDay) {
		this.startDay = startDay;
	}

	public Date getEndDay() {
		return endDay;
	}

	public void setEndDay(Date endDay) {
		this.endDay = endDay;
	}

	public Integer getPrecisionValue() {
		return precisionValue;
	}

	public void setPrecisionValue(Integer precisionValue) {
		this.precisionValue = precisionValue;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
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
		ResourcePriceQpAmend other = (ResourcePriceQpAmend) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}



}