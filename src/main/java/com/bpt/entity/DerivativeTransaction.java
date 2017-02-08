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

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="product_id")
	private DerivativeProduct product;

	@Temporal(TemporalType.DATE)
	@Column(name="trade_date")
	private Date tradeDate;

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="trade_type_id")
	private Item tradeType;

	//bi-directional many-to-one association to Company
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="broker_id")
	private Company company;

	//bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="account_id")
	private DerivativeAccount account;

	public DerivativeTransaction() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getClearingFee() {
		return clearingFee;
	}

	public void setClearingFee(double clearingFee) {
		this.clearingFee = clearingFee;
	}

	public double getCommission() {
		return commission;
	}

	public void setCommission(double commission) {
		this.commission = commission;
	}

	public int getLot() {
		return lot;
	}

	public void setLot(int lot) {
		this.lot = lot;
	}

	public String getPositionType() {
		return positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType = positionType;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public DerivativeProduct getProduct() {
		return product;
	}

	public void setProduct(DerivativeProduct product) {
		this.product = product;
	}

	public Date getTradeDate() {
		return tradeDate;
	}

	public void setTradeDate(Date tradeDate) {
		this.tradeDate = tradeDate;
	}

	public Item getTradeType() {
		return tradeType;
	}

	public void setTradeType(Item tradeType) {
		this.tradeType = tradeType;
	}

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public DerivativeAccount getAccount() {
		return account;
	}

	public void setAccount(DerivativeAccount account) {
		this.account = account;
	}
}