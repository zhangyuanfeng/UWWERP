package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the derivative_product database table.
 * 
 */
@Entity
@Table(name="derivative_product")
@NamedQuery(name="DerivativeProduct.findAll", query="SELECT d FROM DerivativeProduct d")
public class DerivativeProduct implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name="commision_rate")
	private double commisionRate;

	@Column(name="commission_type")
	private String commissionType;

	@Column(name="currency_id")
	private int currencyId;

	@Column(name="exchange_id")
	private int exchangeId;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="lot_volume")
	private int lotVolume;

	@Column(name="margin_rate")
	private double marginRate;

	@Column(name="product_code")
	private String productCode;

	@Column(name="product_name")
	private String productName;

	@Column(name="product_type_id")
	private int productTypeId;

	public DerivativeProduct() {
	}

	public double getCommisionRate() {
		return this.commisionRate;
	}

	public void setCommisionRate(double commisionRate) {
		this.commisionRate = commisionRate;
	}

	public String getCommissionType() {
		return this.commissionType;
	}

	public void setCommissionType(String commissionType) {
		this.commissionType = commissionType;
	}

	public int getCurrencyId() {
		return this.currencyId;
	}

	public void setCurrencyId(int currencyId) {
		this.currencyId = currencyId;
	}

	public int getExchangeId() {
		return this.exchangeId;
	}

	public void setExchangeId(int exchangeId) {
		this.exchangeId = exchangeId;
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getLotVolume() {
		return this.lotVolume;
	}

	public void setLotVolume(int lotVolume) {
		this.lotVolume = lotVolume;
	}

	public double getMarginRate() {
		return this.marginRate;
	}

	public void setMarginRate(double marginRate) {
		this.marginRate = marginRate;
	}

	public String getProductCode() {
		return this.productCode;
	}

	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}

	public String getProductName() {
		return this.productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public int getProductTypeId() {
		return this.productTypeId;
	}

	public void setProductTypeId(int productTypeId) {
		this.productTypeId = productTypeId;
	}

}