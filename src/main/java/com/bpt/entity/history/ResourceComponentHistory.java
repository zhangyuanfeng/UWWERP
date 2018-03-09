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
import com.bpt.entity.ResourceComponent;

/**
 * The persistent class for the resource_component database table.
 * 
 */
@Entity
@Table(name = "resource_component_history")
public class ResourceComponentHistory implements BaseEntityHistory {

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

	@Column(name = "component_id")
	private Integer priceComponentId;

	@Column(name = "contractresource_id")
	private Integer contractresourceId;

	@Column(name = "event_id")
	private Integer eventId;

	@Column(name = "bl_id")
	private Integer blId;

	@Column(name = "dd_id")
	private Integer disportDeclarationId;

	@Column(name = "resource_component_id")
	private Integer resourceComponentId;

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

	public ResourceComponentHistory() {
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

	public String getComponentValueStage() {
		return componentValueStage;
	}

	public void setComponentValueStage(String componentValueStage) {
		this.componentValueStage = componentValueStage;
	}

	public Integer getPriceComponentId() {
		return priceComponentId;
	}

	public void setPriceComponentId(Integer priceComponentId) {
		this.priceComponentId = priceComponentId;
	}

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
	}

	public Integer getEventId() {
		return eventId;
	}

	public void setEventId(Integer eventId) {
		this.eventId = eventId;
	}

	public Integer getBlId() {
		return blId;
	}

	public void setBlId(Integer blId) {
		this.blId = blId;
	}

	public Integer getDisportDeclarationId() {
		return disportDeclarationId;
	}

	public void setDisportDeclarationId(Integer disportDeclarationId) {
		this.disportDeclarationId = disportDeclarationId;
	}

	public Integer getResourceComponentId() {
		return resourceComponentId;
	}

	public void setResourceComponentId(Integer resourceComponentId) {
		this.resourceComponentId = resourceComponentId;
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

	@Override
	public void paste(Object obj) {
		ResourceComponent resourceComponent = (ResourceComponent) obj;
		this.maxValue = resourceComponent.getMaxValue();
		this.componentValueStage = resourceComponent.getComponentValueStage();
		this.minValue = resourceComponent.getMinValue();
		this.value = resourceComponent.getValue();
		if (resourceComponent.getPriceComponent() != null) {
			this.priceComponentId = resourceComponent.getPriceComponent().getId();
		}
		if (resourceComponent.getContractresource() != null) {
			this.contractresourceId = resourceComponent.getContractresource().getId();
		}
		if (resourceComponent.getEvent() != null) {
			this.eventId = resourceComponent.getEvent().getId();
		}
		if (resourceComponent.getBl() != null) {
			this.blId = resourceComponent.getBl().getId();
		}
		if (resourceComponent.getDisportDeclaration() != null) {
			this.disportDeclarationId = resourceComponent.getDisportDeclaration().getId();
		}
		this.resourceComponentId = resourceComponent.getId();

		this.databaseId = resourceComponent.getDatabaseId();
		this.databaseName = resourceComponent.getDatabaseName();
	}

}