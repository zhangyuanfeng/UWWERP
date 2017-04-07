package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import java.util.Date;

/**
 * The persistent class for the place database table.
 * 
 */
@Entity
@Table(name = "market_element_data")
@NamedQuery(name = "MarketElement.findAll", query = "SELECT p FROM MarketElement p")
public class MarketElement implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "element_id")
	private PriceIndex element;

	@Column(name = "element_value")
	private Double value;

	@Column(name = "element_date")
	private Date date;

	public MarketElement() {
	}

	public MarketElement(PriceIndex element, Double value, Date date) {
		super();
		this.element = element;
		this.value = value;
		this.date = date;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public PriceIndex getElement() {
		return element;
	}

	public void setElement(PriceIndex element) {
		this.element = element;
	}

	public Double getValue() {
		return value;
	}

	public void setValue(Double value) {
		this.value = value;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

}