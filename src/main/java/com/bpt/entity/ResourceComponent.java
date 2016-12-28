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

	@Column(name="min_value")
	private Double minValue;

	@Column(name="value")
	private Double value;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="component_id")
	private PriceComponent priceComponent;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="contractresource_id")
	private Contractresource contractresource;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="event_id")
	private ContractShipmentEvent event;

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

	public PriceComponent getPriceComponent() {
		return priceComponent;
	}

	public void setPriceComponent(PriceComponent priceComponent) {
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


}