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
import com.bpt.entity.ContractCostPriceDetail;

@Entity
@Table(name = "contract_cost_price_detail_history")
public class ContractCostPriceDetailHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@Column(name = "contract_cost_price_id")
	private Integer ContractCostPriceDetailId;
	
	@Column(name = "resource_price_id")
	private Integer resourcePriceId;
	
	@Column(name = "price_index_id")
	private Integer priceIndexId;
	
	@Column(name = "price_index_value")
	private BigDecimal priceIndexValue;
	
	@Column(name = "price_index_cal_value")
	private BigDecimal priceIndexCalValue;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getResourcePriceId() {
		return resourcePriceId;
	}

	public void setResourcePriceId(Integer resourcePriceId) {
		this.resourcePriceId = resourcePriceId;
	}

	public Integer getPriceIndexId() {
		return priceIndexId;
	}

	public void setPriceIndexId(Integer priceIndexId) {
		this.priceIndexId = priceIndexId;
	}

	public BigDecimal getPriceIndexValue() {
		return priceIndexValue;
	}

	public void setPriceIndexValue(BigDecimal priceIndexValue) {
		this.priceIndexValue = priceIndexValue;
	}

	public BigDecimal getPriceIndexCalValue() {
		return priceIndexCalValue;
	}

	public void setPriceIndexCalValue(BigDecimal priceIndexCalValue) {
		this.priceIndexCalValue = priceIndexCalValue;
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
		ContractCostPriceDetail detail = (ContractCostPriceDetail) obj;
		this.ContractCostPriceDetailId = detail.getId();
		if (detail.getResourcePrice() != null)
			this.resourcePriceId = detail.getResourcePrice().getId();
		if (detail.getPriceIndex() != null)
			this.priceIndexId = detail.getPriceIndex().getId();
		this.priceIndexValue = detail.getPriceIndexValue();
		this.priceIndexCalValue = detail.getPriceIndexCalValue();
		this.databaseId = detail.getDatabaseId();
		this.databaseName = detail.getDatabaseName();
	}
}
