package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Resource;

/**
 * The persistent class for the resource database table.
 * 
 */
@Entity
@Table(name = "resource_history")
public class ResourceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "resource_ref")
	private String resourceRef;

	@Column(name = "commodity_id")
	private Integer commodityId;

	@Column(name = "resource_id")
	private Integer resourceId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public ResourceHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getResourceRef() {
		return this.resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public Integer getResourceId() {
		return resourceId;
	}

	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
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
		Resource resource = (Resource) obj;
		this.resourceRef = resource.getResourceRef();
		if (resource.getCommodity() != null) {
			this.commodityId = resource.getCommodity().getId();
		}
		this.resourceId = resource.getId();
	}

}