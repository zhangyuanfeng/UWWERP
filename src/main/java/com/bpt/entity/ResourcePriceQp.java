package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;

/**
 * The persistent class for the resource_price_qp database table.
 * 
 */
@Entity
@Table(name = "resource_price_qp")
@NamedQuery(name = "ResourcePriceQp.findAll", query = "SELECT r FROM ResourcePriceQp r")
public class ResourcePriceQp implements Serializable, BaseEntity {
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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_price_id")
	private ContractResourcePrice contractResourcePrice;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;
	
	@Column(name = "qp_start_date")
	private Date qpstartDay;

	@Column(name = "qp_end_date")
	private Date qpendDay;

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

	public Item getReferenceEventId() {
		return referenceEventId;
	}

	public void setReferenceEventId(Item referenceEventId) {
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
	
	
	public Date getQpstartDay() {
		return qpstartDay;
	}

	public void setQpstartDay(Date qpstartDay) {
		this.qpstartDay = qpstartDay;
	}

	public Date getQpendDay() {
		return qpendDay;
	}

	public void setQpendDay(Date qpendDay) {
		this.qpendDay = qpendDay;
	}

	public boolean amendEqual(ResourcePriceQpAmend other) {
		if (dayAfter == null) {
			if (other.getDayAfter() != null)
				return false;
		} else if (!dayAfter.equals(other.getDayAfter()))
			return false;
		if (dayBefore == null) {
			if (other.getDayBefore() != null)
				return false;
		} else if (!dayBefore.equals(other.getDayBefore()))
			return false;
		if (endDay == null) {
			if (other.getEndDay() != null)
				return false;
		} else if (!endDay.equals(other.getEndDay()))
			return false;
		if (periodTypeId == null) {
			if (other.getPeriodTypeId() != null)
				return false;
		} else if (!periodTypeId.equals(other.getPeriodTypeId()))
			return false;
		if (precisionValue == null) {
			if (other.getPrecisionValue() != null)
				return false;
		} else if (!precisionValue.equals(other.getPrecisionValue()))
			return false;
		if (priceIndexName == null) {
			if (other.getPriceIndexName() != null)
				return false;
		} else if (!priceIndexName.equals(other.getPriceIndexName()))
			return false;
		if (referenceEventId == null) {
			if (other.getReferenceEventId() != null)
				return false;
		} else if (!referenceEventId.equals(other.getReferenceEventId()))
			return false;
		if (startDay == null) {
			if (other.getStartDay() != null)
				return false;
		} else if (!startDay.equals(other.getStartDay()))
			return false;
		
		return true;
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
		ResourcePriceQp other = (ResourcePriceQp) obj;
		if (id == null) {
			if (other.id != null){
				return false;
			}else if(priceIndexNameId.getId()!=null&&other.getPriceIndexNameId().getId().intValue()==other.getPriceIndexNameId().getId().intValue()){
				return true;
			}
		} else if (!id.equals(other.id))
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
		ResourcePriceQp other = (ResourcePriceQp) obj;
		if (contractResourcePrice == null) {
			if (other.contractResourcePrice != null)
				return false;
		} else if (!contractResourcePrice.equals(other.contractResourcePrice))
			return false;
		if (dayAfter == null) {
			if (other.dayAfter != null)
				return false;
		} else if (!dayAfter.equals(other.dayAfter))
			return false;
		if (dayBefore == null) {
			if (other.dayBefore != null)
				return false;
		} else if (!dayBefore.equals(other.dayBefore))
			return false;
		if (endDay == null) {
			if (other.endDay != null)
				return false;
		} else if (!endDay.equals(other.endDay))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (periodTypeId == null) {
			if (other.periodTypeId != null)
				return false;
		} else if (!periodTypeId.equals(other.periodTypeId))
			return false;
		if (precisionValue == null) {
			if (other.precisionValue != null)
				return false;
		} else if (!precisionValue.equals(other.precisionValue))
			return false;
		if (priceIndexName == null) {
			if (other.priceIndexName != null)
				return false;
		} else if (!priceIndexName.equals(other.priceIndexName))
			return false;
		if (priceIndexNameId == null) {
			if (other.priceIndexNameId != null)
				return false;
		} else if (!priceIndexNameId.equals(other.priceIndexNameId))
			return false;
		if (referenceEventId == null) {
			if (other.referenceEventId != null)
				return false;
		} else if (!referenceEventId.equals(other.referenceEventId))
			return false;
		if (startDay == null) {
			if (other.startDay != null)
				return false;
		} else if (!startDay.equals(other.startDay))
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
		return true;
	}

}