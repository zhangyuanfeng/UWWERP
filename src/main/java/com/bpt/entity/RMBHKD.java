package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 * The persistent class for the place database table.
 *
 */
@Entity
@Table(name = "rmb_hkd")
@NamedQuery(name = "RMBHKD.findAll", query = "SELECT p FROM RMBHKD p")
public class RMBHKD implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "date")
	private Date date;

	@Column(name = "buying_rate")
	private BigDecimal buyingRate;
	
	@Column(name = "selling_rate")
	private BigDecimal sellingRate;
	
	@Column(name = "middle_rate")
	private BigDecimal middleRate;
	
	@Column(name = "safe_middle_rate")
	private BigDecimal safeMiddleRate;
	
	public RMBHKD() {
	}

	public RMBHKD(BigDecimal buyingRate, BigDecimal sellingRate, BigDecimal middleRate, BigDecimal safeMiddleRate, Date date) {
		super();
		this.buyingRate = buyingRate;
		this.sellingRate = sellingRate;
		this.middleRate = middleRate;
		this.safeMiddleRate = safeMiddleRate;
		this.date = date;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public BigDecimal getBuyingRate() {
		return buyingRate;
	}

	public void setBuyingRate(BigDecimal buyingRate) {
		this.buyingRate = buyingRate;
	}

	public BigDecimal getSellingRate() {
		return sellingRate;
	}

	public void setSellingRate(BigDecimal sellingRate) {
		this.sellingRate = sellingRate;
	}

	public BigDecimal getMiddleRate() {
		return middleRate;
	}

	public void setMiddleRate(BigDecimal middleRate) {
		this.middleRate = middleRate;
	}

	public BigDecimal getSafeMiddleRate() {
		return safeMiddleRate;
	}

	public void setSafeMiddleRate(BigDecimal safeMiddleRate) {
		this.safeMiddleRate = safeMiddleRate;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RMBHKD other = (RMBHKD) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RMBHKD other = (RMBHKD) obj;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (buyingRate == null) {
			if (other.buyingRate != null)
				return false;
		} else if (!buyingRate.equals(other.buyingRate))
			return false;
		if (sellingRate == null) {
			if (other.sellingRate != null)
				return false;
		} else if (!sellingRate.equals(other.sellingRate))
			return false;
		if (middleRate == null) {
			if (other.middleRate != null)
				return false;
		} else if (!middleRate.equals(other.middleRate))
			return false;
		if (safeMiddleRate == null) {
			if (other.safeMiddleRate != null)
				return false;
		} else if (!safeMiddleRate.equals(other.safeMiddleRate))
			return false;
		return true;
	}
}