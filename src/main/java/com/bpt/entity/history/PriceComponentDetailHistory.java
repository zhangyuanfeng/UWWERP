package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.PriceComponentDetail;

/**
 * The persistent class for the price_component database table.
 * 
 */
@Entity
@Table(name = "price_component_detail_history")
public class PriceComponentDetailHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "component_detail")
	private String componentDetail;

	@Column(name = "component_name")
	private String componentName;

	@Column(name = "component_type")
	private Integer componentTypeId;

	@Column(name = "price_component_detail_id")
	private Integer priceComponentDetailId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public PriceComponentDetailHistory() {
	}

	public String getComponentDetail() {
		return componentDetail;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getComponentTypeId() {
		return componentTypeId;
	}

	public void setComponentTypeId(Integer componentTypeId) {
		this.componentTypeId = componentTypeId;
	}

	public Integer getPriceComponentDetailId() {
		return priceComponentDetailId;
	}

	public void setPriceComponentDetailId(Integer priceComponentDetailId) {
		this.priceComponentDetailId = priceComponentDetailId;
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
		PriceComponentDetail priceComponentDetail = (PriceComponentDetail) obj;
		this.componentDetail = priceComponentDetail.getComponentDetail();
		this.componentName = priceComponentDetail.getComponentName();
		if (priceComponentDetail.getComponentType() != null) {
			this.componentTypeId = priceComponentDetail.getComponentType().getId();
		}
		this.priceComponentDetailId = priceComponentDetail.getId();
	}

}