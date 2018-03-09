package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.PriceIndex;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "price_index_history")
public class PriceIndexHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "index_code")
	private String componentCode;

	@Column(name = "index_desc")
	private String componentDesc;

	@Column(name = "index_name")
	private String componentName;

	@Column(name = "index_type_id")
	private Integer componentTypeId;
	
	@Column(name = "ship")
	private Integer ship;
	
	@Column(name = "index_full_name")
	private String componentFullName;

	@Column(name = "price_index_id")
	private Integer priceIndexId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public PriceIndexHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getComponentCode() {
		return this.componentCode;
	}

	public void setComponentCode(String componentCode) {
		this.componentCode = componentCode;
	}

	public String getComponentDesc() {
		return this.componentDesc;
	}

	public void setComponentDesc(String componentDesc) {
		this.componentDesc = componentDesc;
	}

	public String getComponentName() {
		return this.componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Integer getComponentTypeId() {
		return componentTypeId;
	}

	public void setComponentTypeId(Integer componentTypeId) {
		this.componentTypeId = componentTypeId;
	}

	public Integer getPriceIndexId() {
		return priceIndexId;
	}

	public void setPriceIndexId(Integer priceIndexId) {
		this.priceIndexId = priceIndexId;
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

	public Integer getShip() {
		return ship;
	}

	public void setShip(Integer ship) {
		this.ship = ship;
	}

	public String getComponentFullName() {
		return componentFullName;
	}

	public void setComponentFullName(String componentFullName) {
		this.componentFullName = componentFullName;
	}

	@Override
	public void paste(Object obj) {
		PriceIndex priceIndex = (PriceIndex) obj;
		this.componentCode = priceIndex.getComponentCode();
		this.componentDesc = priceIndex.getComponentDesc();
		this.componentName = priceIndex.getComponentName();
		if (priceIndex.getComponentType() != null) {
			this.componentTypeId = priceIndex.getComponentType().getId();
		}
		this.ship = priceIndex.getShip();
		this.priceIndexId = priceIndex.getId();
		this.componentFullName = priceIndex.getComponentFullName();
	}

}