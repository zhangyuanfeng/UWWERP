package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the resource_component database table.
 * 
 */
@Entity
@Table(name="resource_component")
@NamedQuery(name="ResourceComponent.findAll", query="SELECT r FROM ResourceComponent r")
public class ResourceComponent implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name="max_value")
	private Double maxValue;
	
	@Column(name = "component_name")
	private String componentName;

	@Column(name="min_value")
	private Double minValue;

	@Column(name="value")
	private Double value;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="component_id")
	private PriceIndex priceComponent;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="contractresource_id")
	private Contractresource contractresource;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="event_id")
	private ContractShipmentEvent event;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="bl_id")
	private Ladingbill bl;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="dd_id")
	private DisportDeclaration disportDeclaration;

	public ResourceComponent() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getMaxValue() {
		return maxValue;
	}

	public void setMaxValue(Double maxValue) {
		this.maxValue = maxValue;
	}

	public Double getMinValue() {
		return minValue;
	}

	public void setMinValue(Double minValue) {
		this.minValue = minValue;
	}

	public Double getValue() {
		return value;
	}

	public void setValue(Double value) {
		this.value = value;
	}

	public PriceIndex getPriceComponent() {
		return priceComponent;
	}

	public void setPriceComponent(PriceIndex priceComponent) {
		this.priceComponent = priceComponent;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
	}

	public ContractShipmentEvent getEvent() {
		return event;
	}

	public void setEvent(ContractShipmentEvent event) {
		this.event = event;
	}

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}

	public DisportDeclaration getDisportDeclaration() {
		return disportDeclaration;
	}

	public void setDisportDeclaration(DisportDeclaration disportDeclaration) {
		this.disportDeclaration = disportDeclaration;
	}

	public String getComponentName() {
		return componentName;
	}

	public void setComponentName(String componentName) {
		this.componentName = componentName;
	}

	
}