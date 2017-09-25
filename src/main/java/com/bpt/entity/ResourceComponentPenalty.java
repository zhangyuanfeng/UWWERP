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
	@Column(name = "adjust_factor_unit")
	private BigDecimal adjustFactorUnit;

	@Column(name = "greater_include")
	private BigDecimal greaterInclude;

	@Column(name = "less_include")
	private BigDecimal lessInclude;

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

	public BigDecimal getAdjustFactorUnit() {
		return adjustFactorUnit;
	}

	public void setAdjustFactorUnit(BigDecimal adjustFactorUnit) {
		this.adjustFactorUnit = adjustFactorUnit;
	}

	public BigDecimal getGreaterInclude() {
		return greaterInclude;
	}

	public void setGreaterInclude(BigDecimal greaterInclude) {
		this.greaterInclude = greaterInclude;
	}

	public BigDecimal getLessInclude() {
		return lessInclude;
	}

	public void setLessInclude(BigDecimal lessInclude) {
		this.lessInclude = lessInclude;
	}

}
