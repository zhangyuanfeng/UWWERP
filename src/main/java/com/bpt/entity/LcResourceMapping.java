package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the lc_resource_mapping database table.
 * 
 */
@Entity
@Table(name="lc_resource_mapping")
@NamedQuery(name="LcResourceMapping.findAll", query="SELECT l FROM LcResourceMapping l")
public class LcResourceMapping implements Serializable {
	private static final long serialVersionUID = 1L;

	private double amount;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	private double qunatity;

	//bi-directional many-to-one association to Contract
	@ManyToOne(fetch=FetchType.LAZY)
	private Contract contract;

	//bi-directional many-to-one association to Letterofcredit
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="lc_id")
	private Letterofcredit letterofcredit;

	//bi-directional many-to-one association to Resource
	@ManyToOne(fetch=FetchType.LAZY)
	private Resource resource;

	public LcResourceMapping() {
	}

	public double getAmount() {
		return this.amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getQunatity() {
		return this.qunatity;
	}

	public void setQunatity(double qunatity) {
		this.qunatity = qunatity;
	}

	public Contract getContract() {
		return this.contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public Letterofcredit getLetterofcredit() {
		return this.letterofcredit;
	}

	public void setLetterofcredit(Letterofcredit letterofcredit) {
		this.letterofcredit = letterofcredit;
	}

	public Resource getResource() {
		return this.resource;
	}

	public void setResource(Resource resource) {
		this.resource = resource;
	}

}