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
import com.bpt.entity.BLDDMapping;

/**
 * The persistent class for the item_group database table.
 * 
 */
@Entity
@Table(name = "bl_disport_mapping_history")
public class BLDDMappingHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "bl_id")
	private Integer blId;

	@Column(name = "dd_id")
	private Integer disportDeclarationId;

	private BigDecimal amount;

	@Column(name = "bl_disport_mapping_id")
	private Integer bLDDMappingId;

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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Integer getbLDDMappingId() {
		return bLDDMappingId;
	}

	public void setbLDDMappingId(Integer bLDDMappingId) {
		this.bLDDMappingId = bLDDMappingId;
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
		BLDDMapping bLDDMapping = (BLDDMapping) obj;
		this.bLDDMappingId = bLDDMapping.getId();
		if (bLDDMapping.getDisportDeclaration() != null) {
			this.disportDeclarationId = bLDDMapping.getDisportDeclaration().getId();
		} else {
			this.disportDeclarationId = null;
		}
		this.amount = bLDDMapping.getAmount();
		if (bLDDMapping.getBl() != null) {
			this.blId = bLDDMapping.getBl().getId();
		} else {
			this.blId = null;
		}
	}

}