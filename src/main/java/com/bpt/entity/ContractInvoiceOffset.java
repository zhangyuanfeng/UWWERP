package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;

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

import com.bpt.aop.history.BaseEntity;

/**
 * The persistent class for the company database table.
 *
 */
@Entity
@Table(name = "contract_invoice_offset")
@NamedQuery(name = "ContractInvoiceOffset.findAll", query = "SELECT c FROM ContractInvoiceOffset c")
public class ContractInvoiceOffset implements Serializable, BaseEntity {

	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_id")
	private ContractInvoice contractInvoice;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "link_invoice_id")
	private ContractInvoice linkContractInvoice;

	private BigDecimal amount;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public ContractInvoice getContractInvoice() {
		return contractInvoice;
	}

	public void setContractInvoice(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
	}

	public ContractInvoice getLinkContractInvoice() {
		return linkContractInvoice;
	}

	public void setLinkContractInvoice(ContractInvoice linkContractInvoice) {
		this.linkContractInvoice = linkContractInvoice;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	// @Override
	// public int hashCode() {
	// final int prime = 31;
	// int result = 1;
	// result = prime * result + ((contractInvoice == null) ? 0 :
	// contractInvoice.hashCode());
	// result = prime * result + ((id == null) ? 0 : id.hashCode());
	// result = prime * result + ((linkContractInvoice == null) ? 0 :
	// linkContractInvoice.hashCode());
	// return result;
	// }
	// 暫別重寫
	// @Override
	// public boolean equals(Object obj) {
	// if (this == obj)
	// return true;
	// if (obj == null)
	// return false;
	// if (getClass() != obj.getClass())
	// return false;
	// ContractInvoiceOffset other = (ContractInvoiceOffset) obj;
	// if (contractInvoice == null) {
	// if (other.contractInvoice != null)
	// return false;
	// } else if (!contractInvoice.equals(other.contractInvoice))
	// return false;
	// if (id == null) {
	// if (other.id != null)
	// return false;
	// } else if (!id.equals(other.id))
	// return false;
	// if (linkContractInvoice == null) {
	// if (other.linkContractInvoice != null)
	// return false;
	// } else if (!linkContractInvoice.equals(other.linkContractInvoice))
	// return false;
	// return true;
	// }

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractInvoiceOffset other = (ContractInvoiceOffset) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (contractInvoice == null) {
			if (other.contractInvoice != null)
				return false;
		} else if (!contractInvoice.equals(other.contractInvoice))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (linkContractInvoice == null) {
			if (other.linkContractInvoice != null)
				return false;
		} else if (!linkContractInvoice.equals(other.linkContractInvoice))
			return false;
		if (databaseId == null) {
			if (other.databaseId != null)
				return false;
		} else if (!databaseId.equals(other.databaseId))
			return false;
		if (databaseName == null) {
			if (other.databaseName != null)
				return false;
		} else if (!databaseName.equals(other.databaseName))
			return false;
		return true;
	}

}