package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the derivative_transaction database table.
 *
 */
@Entity
@Table(name = "derivative_transaction")
@NamedQuery(name = "DerivativeTransaction.findAll", query = "SELECT d FROM DerivativeTransaction d")
public class DerivativeTransaction implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "product_id")
	private DerivativeProduct product;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trade_type_id")
	private Item tradeType;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "position_type_id")
	private Item positionType;
	
	private Integer lot;

	private BigDecimal price;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "trade_date")
	private Date tradeDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "account_id")
	private DerivativeAccount derivativeAccount;

	@Transient
	private String formatTime;
	@Transient
	private String result;
	
	@Transient
	private String productCode;
	@Transient
	private String productName;
	@Transient
	private String exchangeName;
	@Transient
	private BigDecimal exchangeRate;

	public DerivativeTransaction() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public DerivativeProduct getProduct() {
		return product;
	}

	public void setProduct(DerivativeProduct product) {
		this.product = product;
	}

	public Item getPositionType() {
		return positionType;
	}

	public void setPositionType(Item positionType) {
		this.positionType = positionType;
	}

	public Item getTradeType() {
		return tradeType;
	}

	public void setTradeType(Item tradeType) {
		this.tradeType = tradeType;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public Integer getLot() {
		return lot;
	}

	public String getFormatTime() {
		return formatTime;
	}

	public void setFormatTime(String formatTime) {
		this.formatTime = formatTime;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public void setLot(Integer lot) {
		this.lot = lot;
	}

	public DerivativeAccount getDerivativeAccount() {
		return derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

	public String getProductCode() {
		return productCode;
	}

	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getExchangeName() {
		return exchangeName;
	}

	public void setExchangeName(String exchangeName) {
		this.exchangeName = exchangeName;
	}

	public BigDecimal getExchangeRate() {
		return exchangeRate;
	}

	public void setExchangeRate(BigDecimal exchangeRate) {
		this.exchangeRate = exchangeRate;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativeTransaction other = (DerivativeTransaction) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DerivativeTransaction other = (DerivativeTransaction) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (lot == null) {
			if (other.lot != null)
				return false;
		} else if (!lot.equals(other.lot))
			return false;
		if (positionType == null) {
			if (other.positionType != null)
				return false;
		} else if (!positionType.equals(other.positionType))
			return false;
		if (price.compareTo(other.price)!=0)
			return false;
		if (product == null) {
			if (other.product != null)
				return false;
		} else if (!product.equals(other.product))
			return false;
		if (tradeDate == null) {
			if (other.tradeDate != null)
				return false;
		} else if (!tradeDate.equals(other.tradeDate))
			return false;
		if (tradeType == null) {
			if (other.tradeType != null)
				return false;
		} else if (!tradeType.equals(other.tradeType))
			return false;
		if (derivativeAccount == null) {
			if (other.derivativeAccount != null)
				return false;
		} else if (!derivativeAccount.equals(other.derivativeAccount))
			return false;
		return true;
	}

}