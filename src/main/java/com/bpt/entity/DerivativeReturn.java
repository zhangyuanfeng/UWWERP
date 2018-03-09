package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the derivative_account database table.
 * 
 */
@Entity
@Table(name = "derivative_return")
@NamedQuery(name = "DerivativeReturn.findAll", query = "SELECT d FROM DerivativeReturn d")
public class DerivativeReturn {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product_id")
	private Item product;
	
	@Column(name = "product_month")
	private Integer productMonth;
	
	@Column(name = "value")
	private BigDecimal value;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getProduct1() {
		return product;
	}

	public void setProduct(Item product) {
		this.product = product;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}



}