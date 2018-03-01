package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

@Entity
@Table(name = "contract_cost_detail")
@NamedQuery(name = "ContractCostDetail.findAll", query = "SELECT c FROM ContractCostDetail c")
public class ContractCostDetail implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cost_id")
	private ContractCost cost;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "uom_type")
	private Item uomType;

	@Column(name = "value_precision")
	private Integer precision;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "price_type")
	private Item priceType;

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

	public ContractCost getCost() {
		return cost;
	}

	public void setCost(ContractCost cost) {
		this.cost = cost;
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

	public Item getUomType() {
		return uomType;
	}

	public void setUomType(Item uomType) {
		this.uomType = uomType;
	}

	public Integer getPrecision() {
		return precision;
	}

	public void setPrecision(Integer precision) {
		this.precision = precision;
	}

	public Item getPriceType() {
		return priceType;
	}

	public void setPriceType(Item priceType) {
		this.priceType = priceType;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractCostDetail other = (ContractCostDetail) obj;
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
		ContractCostDetail other = (ContractCostDetail) obj;
		if (cost == null) {
			if (other.cost != null)
				return false;
		} else if (!cost.equals(other.cost))
			return false;

		if (uomType == null) {
			if (other.uomType != null)
				return false;
		} else if (!uomType.equals(other.uomType))
			return false;

		if (precision == null) {
			if (other.precision != null)
				return false;
		} else if (!precision.equals(other.precision))
			return false;

		if (priceType == null) {
			if (other.priceType != null)
				return false;
		} else if (!priceType.equals(other.priceType))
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
