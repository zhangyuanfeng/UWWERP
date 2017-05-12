package com.bpt.entity;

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
	private Double greaterThan;
	
	@Column(name = "less_than")
	private Double lessThan;
	
	private String detail;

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

	public Double getGreaterThan() {
		return greaterThan;
	}

	public void setGreaterThan(Double greaterThan) {
		this.greaterThan = greaterThan;
	}

	public Double getLessThan() {
		return lessThan;
	}

	public void setLessThan(Double lessThan) {
		this.lessThan = lessThan;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}
	
	
}
