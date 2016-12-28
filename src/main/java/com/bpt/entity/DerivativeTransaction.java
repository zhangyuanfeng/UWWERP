package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the derivative_transaction database table.
 * 
 */
@Entity
@Table(name="derivative_transaction")
@NamedQuery(name="DerivativeTransaction.findAll", query="SELECT d FROM DerivativeTransaction d")
public class DerivativeTransaction implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="clearing_fee")
	private double clearingFee;

	private double commission;

	private int lot;

	@Column(name="position_type")
	private String positionType;

	private double price;

	@Column(name="product_id")
	private int productId;

	@Temporal(TemporalType.DATE)
	@Column(name="trade_date")
	private Date tradeDate;

	@Column(name="trade_type_id")
	private int tradeTypeId;

	//bi-directional many-to-one association to Company
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="broker_id")
	private Company company;

	//bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="account_id")
	private DerivativeAccount derivativeAccount;

	public DerivativeTransaction() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getClearingFee() {
		return this.clearingFee;
	}

	public void setClearingFee(double clearingFee) {
		this.clearingFee = clearingFee;
	}

	public double getCommission() {
		return this.commission;
	}

	public void setCommission(double commission) {
		this.commission = commission;
	}

	public int getLot() {
		return this.lot;
	}

	public void setLot(int lot) {
		this.lot = lot;
	}

	public String getPositionType() {
		return this.positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType = positionType;
	}

	public double getPrice() {
		return this.price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getProductId() {
		return this.productId;
	}

	public void setProductId(int productId) {
		this.productId = productId;
	}

	public Date getTradeDate() {
		return this.tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public int getTradeTypeId() {
		return this.tradeTypeId;
	}

	public void setTradeTypeId(int tradeTypeId) {
		this.tradeTypeId = tradeTypeId;
	}

	public Company getCompany() {
		return this.company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public DerivativeAccount getDerivativeAccount() {
		return this.derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

}