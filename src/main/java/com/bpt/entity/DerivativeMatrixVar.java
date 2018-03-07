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
@Table(name = "derivative_var_matrix")
@NamedQuery(name = "DerivativeMatrixVar.findAll", query = "SELECT d FROM DerivativeMatrixVar d")
public class DerivativeMatrixVar {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product1_id")
	private Item product1;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product2_id")
	private Item product2;
	
	@Column(name = "product1_month")
	private Integer product1Month;
	
	@Column(name = "product2_month")
	private Integer product2Month;
	
	@Column(name = "value")
	private BigDecimal value;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Item getProduct1() {
		return product1;
	}

	public void setProduct1(Item product1) {
		this.product1 = product1;
	}

	public Item getProduct2() {
		return product2;
	}

	public void setProduct2(Item product2) {
		this.product2 = product2;
	}

	public Integer getProduct1Month() {
		return product1Month;
	}

	public void setProduct1Month(Integer product1Month) {
		this.product1Month = product1Month;
	}

	public Integer getProduct2Month() {
		return product2Month;
	}

	public void setProduct2Month(Integer product2Month) {
		this.product2Month = product2Month;
	}

	public BigDecimal getValue() {
		return value;
	}

	public void setValue(BigDecimal value) {
		this.value = value;
	}



}