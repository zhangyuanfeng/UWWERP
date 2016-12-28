package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the derivative_position database table.
 * 
 */
@Entity
@Table(name="derivative_position")
@NamedQuery(name="DerivativePosition.findAll", query="SELECT d FROM DerivativePosition d")
public class DerivativePosition implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	private int lot;

	private double margin;

	@Column(name="position_type")
	private String positionType;

	@Column(name="product_id")
	private int productId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="trade_date")
	private Date tradeDate;

	private int volume;

	//bi-directional many-to-one association to DerivativeAccount
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="account_id")
	private DerivativeAccount derivativeAccount;

	public DerivativePosition() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getLot() {
		return this.lot;
	}

	public void setLot(int lot) {
		this.lot = lot;
	}

	public double getMargin() {
		return this.margin;
	}

	public void setMargin(double margin) {
		this.margin = margin;
	}

	public String getPositionType() {
		return this.positionType;
	}

	public void setPositionType(String positionType) {
		this.positionType = positionType;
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

	public int getVolume() {
		return this.volume;
	}

	public void setVolume(int volume) {
		this.volume = volume;
	}

	public DerivativeAccount getDerivativeAccount() {
		return this.derivativeAccount;
	}

	public void setDerivativeAccount(DerivativeAccount derivativeAccount) {
		this.derivativeAccount = derivativeAccount;
	}

}