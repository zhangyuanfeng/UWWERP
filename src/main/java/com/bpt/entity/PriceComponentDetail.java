package com.bpt.entity;

import java.io.Serializable;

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

@Entity
@Table(name="price_component_detail")
@NamedQuery(name="PriceComponentDetail.findAll", query="SELECT p FROM PriceComponentDetail p")
public class PriceComponentDetail implements Serializable {
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;
	
	@Column(name="component_name")
	private String componentName;
	
	@Column(name="component_detail")
	private String componentDetail;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="component_type")
	private Item componentType;
	
	public PriceComponentDetail(){
		
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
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

	public Item getComponentType() {
		return componentType;
	}

	public void setComponentType(Item componentType) {
		this.componentType = componentType;
	}
		
	
}
