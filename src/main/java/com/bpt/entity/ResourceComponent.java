package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
import javax.persistence.Table;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.PriceIndex;
import com.bpt.listener.ResourceComponentListener;

/**
 * The persistent class for the resource_component database table.
 *
 */
@Entity
@Table(name = "resource_component")
@NamedQuery(name = "ResourceComponent.findAll", query = "SELECT r FROM ResourceComponent r")
public class ResourceComponent implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "max_value")
	private BigDecimal maxValue;

	@Column(name = "component_value_stage")
	private String componentValueStage;

	@Column(name = "min_value")
	private BigDecimal minValue;

	@Column(name = "value")
	private BigDecimal value;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "component_id")
	private PriceIndex priceComponent;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_id")
	private Contractresource contractresource;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "event_id")
	private ContractShipmentEvent event;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_id")
	private Ladingbill bl;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "dd_id")
	private DisportDeclaration disportDeclaration;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	@Column(name = "create_time")
	private Date createTime;

	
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

	public ResourceComponent() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(BigDecimal maxValue) {
		this.maxValue = maxValue;
	}

	public BigDecimal getMinValue() {
		return minValue;
	}

	public void setMinValue(BigDecimal minValue) {
		this.minValue = minValue;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}

	public PriceIndex getPriceComponent() {
		return priceComponent;
	}

	public void setPriceComponent(PriceIndex priceComponent) {
		this.priceComponent = priceComponent;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
	}

	public ContractShipmentEvent getEvent() {
		return event;
	}

	public void setEvent(ContractShipmentEvent event) {
		this.event = event;
	}

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}

	public DisportDeclaration getDisportDeclaration() {
		return disportDeclaration;
	}

	public void setDisportDeclaration(DisportDeclaration disportDeclaration) {
		this.disportDeclaration = disportDeclaration;
	}

	public String getComponentValueStage() {
		return componentValueStage;
	}

	public void setComponentValueStage(String componentValueStage) {
		this.componentValueStage = componentValueStage;
	}
	
	
	
	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ResourceComponent other = (ResourceComponent) obj;
		if (id == null) {
			if (other.id != null)
				return false;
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
		ResourceComponent other = (ResourceComponent) obj;
		if (bl == null) {
			if (other.bl != null)
				return false;
		} else if (!bl.equals(other.bl))
			return false;
		if (componentValueStage == null) {
			if (other.componentValueStage != null)
				return false;
		} else if (!componentValueStage.equals(other.componentValueStage))
			return false;
		if (contractresource == null) {
			if (other.contractresource != null)
				return false;
		} else if (!contractresource.equals(other.contractresource))
			return false;
		if (disportDeclaration == null) {
			if (other.disportDeclaration != null)
				return false;
		} else if (!disportDeclaration.equals(other.disportDeclaration))
			return false;
		if (event == null) {
			if (other.event != null)
				return false;
		} else if (!event.equals(other.event))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (maxValue == null) {
			if (other.maxValue != null)
				return false;
		} else if (!maxValue.equals(other.maxValue))
			return false;
		if (minValue == null) {
			if (other.minValue != null)
				return false;
		} else if (!minValue.equals(other.minValue))
			return false;
		if (priceComponent == null) {
			if (other.priceComponent != null)
				return false;
		} else if (!priceComponent.equals(other.priceComponent))
			return false;
		if (value == null) {
			if (other.value != null)
				return false;
		} else if (!value.equals(other.value))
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