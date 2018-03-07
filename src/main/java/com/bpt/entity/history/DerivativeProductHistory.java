package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.DerivativeProduct;

/**
 * The persistent class for the derivative_product database table.
 * 
 */
@Entity
@Table(name = "derivative_product_history")
public class DerivativeProductHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "commision_rate")
	private BigDecimal commisionRate;

	@Column(name = "commission_type")
	private String commissionType;

	@Column(name = "currency_id")
	private int currencyId;

	@Column(name = "exchange_id")
	private int exchangeId;

	@Column(name = "lot_volume")
	private Integer lotVolume;

	@Column(name = "margin_rate")
	private BigDecimal marginRate;

	@Column(name = "product_code")
	private String productCode;

	@Column(name = "product_name")
	private String productName;

	@Column(name = "product_type_id")
	private int productTypeId;

	@Column(name = "derivative_product_id")
	private Integer derivativeProductId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public DerivativeProductHistory() {
	}

	public BigDecimal getCommisionRate() {
		return this.commisionRate;
	}

	public void setCommisionRate(BigDecimal commisionRate) {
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

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public int getLotVolume() {
		return this.lotVolume;
	}

	public void setLotVolume(int lotVolume) {
		this.lotVolume = lotVolume;
	}

	public BigDecimal getMarginRate() {
		return this.marginRate;
	}

	public void setMarginRate(BigDecimal marginRate) {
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

	public Integer getDerivativeProductId() {
		return derivativeProductId;
	}

	public void setDerivativeProductId(Integer derivativeProductId) {
		this.derivativeProductId = derivativeProductId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public void setLotVolume(Integer lotVolume) {
		this.lotVolume = lotVolume;
	}

	@Override
	public void paste(Object obj) {
		DerivativeProduct derivativeProduct = (DerivativeProduct) obj;
		this.commisionRate = derivativeProduct.getCommisionRate();
		this.commissionType = derivativeProduct.getCommissionType();
		this.currencyId = derivativeProduct.getCurrencyId();
		this.exchangeId = derivativeProduct.getExchangeId();
		this.lotVolume = derivativeProduct.getLotVolume();
		this.marginRate = derivativeProduct.getMarginRate();
		this.productCode = derivativeProduct.getProductCode();
		this.productName = derivativeProduct.getProductName();
		this.productTypeId = derivativeProduct.getProductTypeId();
		this.derivativeProductId = derivativeProduct.getId();
	}

}