package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.List;


/**
 * The persistent class for the derivative_account database table.
 * 
 */
@Entity
@Table(name="derivative_account")
@NamedQuery(name="DerivativeAccount.findAll", query="SELECT d FROM DerivativeAccount d")
public class DerivativeAccount implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name="account_name")
	private String accountName;

	//bi-directional many-to-one association to DerivativeAccountProfit
	@OneToMany(mappedBy="derivativeAccount")
	private List<DerivativeAccountProfit> derivativeAccountProfits;

	//bi-directional many-to-one association to DerivativePosition
	@OneToMany(mappedBy="derivativeAccount")
	private List<DerivativePosition> derivativePositions;

	//bi-directional many-to-one association to DerivativeTransaction
//	@OneToMany(mappedBy="derivativeAccount")
//	private List<DerivativeTransaction> derivativeTransactions;

	public DerivativeAccount() {
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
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

/*	public List<DerivativeTransaction> getDerivativeTransactions() {
		return this.derivativeTransactions;
	}

	public void setDerivativeTransactions(List<DerivativeTransaction> derivativeTransactions) {
		this.derivativeTransactions = derivativeTransactions;
	}

	public DerivativeTransaction addDerivativeTransaction(DerivativeTransaction derivativeTransaction) {
		getDerivativeTransactions().add(derivativeTransaction);
		derivativeTransaction.setDerivativeAccount(this);

		return derivativeTransaction;
	}

	public DerivativeTransaction removeDerivativeTransaction(DerivativeTransaction derivativeTransaction) {
		getDerivativeTransactions().remove(derivativeTransaction);
		derivativeTransaction.setDerivativeAccount(null);

		return derivativeTransaction;
	}
*/
}