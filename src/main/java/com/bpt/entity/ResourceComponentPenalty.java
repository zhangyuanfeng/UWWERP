package com.bpt.entity;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.bpt.entity.Item;

@Entity
@Table(name = "resource_component_penalty")
public class ResourceComponentPenalty {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_component_id")
	private ResourceComponent resourceComponent;

	@Column(name = "greater_than")
	private BigDecimal greaterThan;

	@Column(name = "less_than")
	private BigDecimal lessThan;

	private String detail;

	/**
	 * 超额度量单位
	 */
	@Column(name = "adjust_unit")
	private BigDecimal adjustUnit;

	/**
	 * 超额单价
	 */
	@Column(name = "adjust_factor_price")
	private BigDecimal adjustFactorPrice;

	/**
	 * 超额重量单位
	 */
	@ManyToOne
	@JoinColumn(name = "adjust_factor_unit")
	private Item adjustFactorUnit;

	@Column(name = "greater_include")
	private Boolean greaterInclude;

	@Column(name = "less_include")
	private Boolean lessInclude;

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

	public ResourceComponent getResourceComponent() {
		return resourceComponent;
	}

	public void setResourceComponent(ResourceComponent resourceComponent) {
		this.resourceComponent = resourceComponent;
	}

	public BigDecimal getGreaterThan() {
		return greaterThan;
	}

	public void setGreaterThan(BigDecimal greaterThan) {
		this.greaterThan = greaterThan;
	}

	public BigDecimal getLessThan() {
		return lessThan;
	}

	public void setLessThan(BigDecimal lessThan) {
		this.lessThan = lessThan;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public BigDecimal getAdjustUnit() {
		return adjustUnit;
	}

	public void setAdjustUnit(BigDecimal adjustUnit) {
		this.adjustUnit = adjustUnit;
	}

	public BigDecimal getAdjustFactorPrice() {
		return adjustFactorPrice;
	}

	public void setAdjustFactorPrice(BigDecimal adjustFactorPrice) {
		this.adjustFactorPrice = adjustFactorPrice;
	}

	public Item getAdjustFactorUnit() {
		return adjustFactorUnit;
	}

	public void setAdjustFactorUnit(Item adjustFactorUnit) {
		this.adjustFactorUnit = adjustFactorUnit;
	}

	public Boolean getGreaterInclude() {
		return greaterInclude;
	}

	public void setGreaterInclude(Boolean greaterInclude) {
		this.greaterInclude = greaterInclude;
	}

	public Boolean getLessInclude() {
		return lessInclude;
	}

	public void setLessInclude(Boolean lessInclude) {
		this.lessInclude = lessInclude;
	}

}
