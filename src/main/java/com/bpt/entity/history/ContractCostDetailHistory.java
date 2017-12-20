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
import com.bpt.entity.ContractCostDetail;

@Entity
@Table(name = "contract_cost_detail_history")
public class ContractCostDetailHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "cost_id")
	private Integer costId;

	@Column(name = "price_component_name")
	private String componentName;

	@Column(name = "price_component_detail")
	private String componentDetail;

	@Column(name = "price_cal_formula")
	private String calculateFormula;

	@Column(name = "price_cal_value")
	private BigDecimal calculateUnitValue;

	@Column(name = "price_cal_total_value")
	private BigDecimal calculateTotalValue;

	@Column(name = "contract_cost_detail_id")
	private Integer contractCostDetailId;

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

	public Integer getCostId() {
		return costId;
	}

	public void setCostId(Integer costId) {
		this.costId = costId;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	public String getComponentDetail() {
		return componentDetail;
	}

	public void setComponentDetail(String componentDetail) {
		this.componentDetail = componentDetail;
	}

	public String getCalculateFormula() {
		return calculateFormula;
	}

	public void setCalculateFormula(String calculateFormula) {
		this.calculateFormula = calculateFormula;
	}

	public BigDecimal getCalculateUnitValue() {
		return calculateUnitValue;
	}

	public void setCalculateUnitValue(BigDecimal calculateUnitValue) {
		this.calculateUnitValue = calculateUnitValue;
	}

	public BigDecimal getCalculateTotalValue() {
		return calculateTotalValue;
	}

	public void setCalculateTotalValue(BigDecimal calculateTotalValue) {
		this.calculateTotalValue = calculateTotalValue;
	}

	public Integer getContractCostDetailId() {
		return contractCostDetailId;
	}

	public void setContractCostDetailId(Integer contractCostDetailId) {
		this.contractCostDetailId = contractCostDetailId;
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
		ContractCostDetail detail = (ContractCostDetail) obj;
		this.contractCostDetailId = detail.getId();
		if (detail.getCost() != null)
			this.costId = detail.getCost().getId();
		this.componentName = detail.getComponentName();
		this.componentDetail = detail.getComponentDetail();
		this.calculateFormula = detail.getCalculateFormula();
		this.calculateUnitValue = detail.getCalculateUnitValue();
		this.calculateTotalValue = detail.getCalculateTotalValue();
		this.databaseId = detail.getDatabaseId();
		this.databaseName = detail.getDatabaseName();
	}
}
