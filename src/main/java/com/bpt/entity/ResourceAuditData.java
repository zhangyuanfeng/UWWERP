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

@Entity
@Table(name = "resource_audit_data")
public class ResourceAuditData implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "resource_id")
	private Contractresource contractresource;
	
	@Column(name = "price_short")
	private String priceShort;
	
	@Column(name = "price_cal")
	private String priceCal;
	
	@Column(name = "price_unit")
	private BigDecimal priceUnit;

	@Column(name = "price_total")
	private BigDecimal priceTotal;
	
	
	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
	}

	public String getPriceShort() {
		return priceShort;
	}

	public void setPriceShort(String priceShort) {
		this.priceShort = priceShort;
	}

	public String getPriceCal() {
		return priceCal;
	}

	public void setPriceCal(String priceCal) {
		this.priceCal = priceCal;
	}

	public BigDecimal getPriceUnit() {
		return priceUnit;
	}

	public void setPriceUnit(BigDecimal priceUnit) {
		this.priceUnit = priceUnit;
	}

	public BigDecimal getPriceTotal() {
		return priceTotal;
	}

	public void setPriceTotal(BigDecimal priceTotal) {
		this.priceTotal = priceTotal;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId() {
		return id;
	}

}
