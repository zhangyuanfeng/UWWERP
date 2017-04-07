package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;

import com.bpt.aop.history.BaseEntity;

import java.util.List;

/**
 * The persistent class for the derivative_account database table.
 * 
 */
@Entity
@Table(name = "derivative_account")
@NamedQuery(name = "DerivativeAccount.findAll", query = "SELECT d FROM DerivativeAccount d")
public class DerivativeAccount implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "account_name")
	private String accountName;

	// bi-directional many-to-one association to DerivativeAccountProfit
	@OneToMany(mappedBy = "derivativeAccount")
	private List<DerivativeAccountProfit> derivativeAccountProfits;

	// bi-directional many-to-one association to DerivativePosition
	@OneToMany(mappedBy = "derivativeAccount")
	private List<DerivativePosition> derivativePositions;

	// bi-directional many-to-one association to DerivativeTransaction
	// @OneToMany(mappedBy="derivativeAccount")
	// private List<DerivativeTransaction> derivativeTransactions;

	public DerivativeAccount() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getAccountName() {
		return this.accountName;
	}

	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}

	public List<DerivativeAccountProfit> getDerivativeAccountProfits() {
		return this.derivativeAccountProfits;
	}

	public void setDerivativeAccountProfits(List<DerivativeAccountProfit> derivativeAccountProfits) {
		this.derivativeAccountProfits = derivativeAccountProfits;
	}

	public DerivativeAccountProfit addDerivativeAccountProfit(DerivativeAccountProfit derivativeAccountProfit) {
		getDerivativeAccountProfits().add(derivativeAccountProfit);
		derivativeAccountProfit.setDerivativeAccount(this);

		return derivativeAccountProfit;
	}

	public DerivativeAccountProfit removeDerivativeAccountProfit(DerivativeAccountProfit derivativeAccountProfit) {
		getDerivativeAccountProfits().remove(derivativeAccountProfit);
		derivativeAccountProfit.setDerivativeAccount(null);

		return derivativeAccountProfit;
	}

	public List<DerivativePosition> getDerivativePositions() {
		return this.derivativePositions;
	}

	public void setDerivativePositions(List<DerivativePosition> derivativePositions) {
		this.derivativePositions = derivativePositions;
	}

	public DerivativePosition addDerivativePosition(DerivativePosition derivativePosition) {
		getDerivativePositions().add(derivativePosition);
		derivativePosition.setDerivativeAccount(this);

		return derivativePosition;
	}

	public DerivativePosition removeDerivativePosition(DerivativePosition derivativePosition) {
		getDerivativePositions().remove(derivativePosition);
		derivativePosition.setDerivativeAccount(null);

		return derivativePosition;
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
		DerivativeAccount other = (DerivativeAccount) obj;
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
		DerivativeAccount other = (DerivativeAccount) obj;
		if (accountName == null) {
			if (other.accountName != null)
				return false;
		} else if (!accountName.equals(other.accountName))
			return false;
		if (derivativeAccountProfits == null) {
			if (other.derivativeAccountProfits != null)
				return false;
		} else if (!derivativeAccountProfits.equals(other.derivativeAccountProfits))
			return false;
		if (derivativePositions == null) {
			if (other.derivativePositions != null)
				return false;
		} else if (!derivativePositions.equals(other.derivativePositions))
			return false;
		if (id != other.id)
			return false;
		return true;
	}

	/*
	 * public List<DerivativeTransaction> getDerivativeTransactions() { return
	 * this.derivativeTransactions; }
	 * 
	 * public void setDerivativeTransactions(List<DerivativeTransaction>
	 * derivativeTransactions) { this.derivativeTransactions =
	 * derivativeTransactions; }
	 * 
	 * public DerivativeTransaction
	 * addDerivativeTransaction(DerivativeTransaction derivativeTransaction) {
	 * getDerivativeTransactions().add(derivativeTransaction);
	 * derivativeTransaction.setDerivativeAccount(this);
	 * 
	 * return derivativeTransaction; }
	 * 
	 * public DerivativeTransaction
	 * removeDerivativeTransaction(DerivativeTransaction derivativeTransaction)
	 * { getDerivativeTransactions().remove(derivativeTransaction);
	 * derivativeTransaction.setDerivativeAccount(null);
	 * 
	 * return derivativeTransaction; }
	 */
}