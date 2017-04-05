package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.BLMapping;

/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name = "bl_mapping_history")
public class BLMappingHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "c_bl_id")
	private Integer childBLId;

	@Column(name = "p_bl_id")
	private Integer parentBLId;

	@Column(name = "bl_mapping_id")
	private Integer blMappingId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getChildBLId() {
		return childBLId;
	}

	public void setChildBLId(Integer childBLId) {
		this.childBLId = childBLId;
	}

	public Integer getParentBLId() {
		return parentBLId;
	}

	public void setParentBLId(Integer parentBLId) {
		this.parentBLId = parentBLId;
	}

	public Integer getBlMappingId() {
		return blMappingId;
	}

	public void setBlMappingId(Integer blMappingId) {
		this.blMappingId = blMappingId;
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
		BLMapping bLMapping = (BLMapping) obj;
		this.blMappingId = bLMapping.getId();
		this.childBLId = bLMapping.getChildBL().getId();
		this.parentBLId = bLMapping.getParentBL().getId();
	}

}