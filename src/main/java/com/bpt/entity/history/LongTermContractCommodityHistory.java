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
import com.bpt.entity.LongTermContractCommodity;

@Entity
@Table(name = "long_term_contract_commodity_history")
public class LongTermContractCommodityHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "long_term_contract_id")
	private Integer longTermContractId;
	
	@Column(name = "commodity_id")
	private Integer commodityId;
	
	private BigDecimal quantity;
	
	@Column(name = "long_term_contract_commodity_id")
	private Integer longTermContractCommodityId;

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

	public Integer getLongTermContractId() {
		return longTermContractId;
	}

	public void setLongTermContractId(Integer longTermContractId) {
		this.longTermContractId = longTermContractId;
	}

	public Integer getCommodityId() {
		return commodityId;
	}

	public void setCommodityId(Integer commodityId) {
		this.commodityId = commodityId;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public Integer getLongTermContractCommodityId() {
		return longTermContractCommodityId;
	}

	public void setLongTermContractCommodityId(Integer longTermContractCommodityId) {
		this.longTermContractCommodityId = longTermContractCommodityId;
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
		LongTermContractCommodity longTermContractCommodity = (LongTermContractCommodity) obj;
		if (longTermContractCommodity.getLongTermContract() != null)
			this.longTermContractId = longTermContractCommodity.getLongTermContract().getId();
		if (longTermContractCommodity.getCommodity() != null)
			this.commodityId = longTermContractCommodity.getCommodity().getId();
		if (longTermContractCommodity.getQuantity() != null)
			this.quantity = longTermContractCommodity.getQuantity();
		this.longTermContractCommodityId = longTermContractCommodity.getId();
	}
}
