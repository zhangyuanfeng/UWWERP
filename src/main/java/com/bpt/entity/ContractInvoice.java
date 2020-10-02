package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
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
import com.bpt.listener.ContractInvoiceListener;
import com.bpt.listener.ContractresourceListener;

/**
 * The persistent class for the contract_invoice database table.
 *
 */
@Entity
@Table(name = "contract_invoice")
@EntityListeners({ ContractInvoiceListener.class })
@NamedQuery(name = "ContractInvoice.findAll", query = "SELECT c FROM ContractInvoice c")
public class ContractInvoice implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	@Column(name = "invoice_ref")
	private String invoiceRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_id")
	private Company counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name = "create_date")
	private Date createDate;

	private String detail;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_status_id")
	private Item invoiceStatusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency")
	private Item currency;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_type_id")
	private Item invoiceType;

	// 2017-02-14 BE-34
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_time")
	private Date createTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;

	@Transient
	private Letterofcredit lc;
	
	@Column(name = "lc_id")
	private Integer lcId;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "counterparty_ref")
	private String counterpartyRef;

	@Transient
	private BigDecimal balAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "Payment_Role")
	private Item paymentRole;

	@Column(name = "no_need_fd")
	private Integer noNeedFd;

	private BigDecimal percentage;

	@Column(name = "supplier_invoice_number")
	private String supplierInvoiceNumber;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_mode_id")
	private Item paymentMode;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "payment_due_date")
	private Date paymentDueDate;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;
	
	
	@Transient
	private String invoiceTypeValue;
	
	@Transient
	private String counterPartyValue;

	public Integer getLcId() {
		return lcId;
	}

	public void setLcId(Integer lcId) {
		this.lcId = lcId;
	}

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

	public Item getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(Item paymentMode) {
		this.paymentMode = paymentMode;
	}

	public ContractInvoice() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public Company getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Company counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public Item getInvoiceStatusId() {
		return invoiceStatusId;
	}

	public void setInvoiceStatusId(Item invoiceStatusId) {
		this.invoiceStatusId = invoiceStatusId;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public Item getInvoiceType() {
		return invoiceType;
	}

	public void setInvoiceType(Item invoiceType) {
		this.invoiceType = invoiceType;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
	}

	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}

	public BigDecimal getBalAmount() {
		return balAmount;
	}

	public void setBalAmount(BigDecimal balAmount) {
		this.balAmount = balAmount;
	}

	public BigDecimal getPercentage() {
		return percentage;
	}

	public void setPercentage(BigDecimal percentage) {
		this.percentage = percentage;
	}

	public Integer getNoNeedFd() {
		return noNeedFd;
	}

	public void setNoNeedFd(Integer noNeedFd) {
		this.noNeedFd = noNeedFd;
	}

	public String getSupplierInvoiceNumber() {
		return supplierInvoiceNumber;
	}

	public void setSupplierInvoiceNumber(String supplierInvoiceNumber) {
		this.supplierInvoiceNumber = supplierInvoiceNumber;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}
	
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}
	
	

	public String getInvoiceTypeValue() {
		return invoiceTypeValue;
	}

	public void setInvoiceTypeValue(String invoiceTypeValue) {
		this.invoiceTypeValue = invoiceTypeValue;
	}

	public String getCounterPartyValue() {
		return counterPartyValue;
	}

	public void setCounterPartyValue(String counterPartyValue) {
		this.counterPartyValue = counterPartyValue;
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
		ContractInvoice other = (ContractInvoice) obj;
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
		ContractInvoice other = (ContractInvoice) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (counterpartyId == null) {
			if (other.counterpartyId != null)
				return false;
		} else if (!counterpartyId.equals(other.counterpartyId))
			return false;
		if (counterpartyRef == null) {
			if (other.counterpartyRef != null)
				return false;
		} else if (!counterpartyRef.equals(other.counterpartyRef))
			return false;
		if (createBy == null) {
			if (other.createBy != null)
				return false;
		} else if (!createBy.equals(other.createBy))
			return false;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (createTime == null) {
			if (other.createTime != null)
				return false;
		} else if (!createTime.equals(other.createTime))
			return false;
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (detail == null) {
			if (other.detail != null)
				return false;
		} else if (!detail.equals(other.detail))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (invoiceRef == null) {
			if (other.invoiceRef != null)
				return false;
		} else if (!invoiceRef.equals(other.invoiceRef))
			return false;
		if (invoiceStatusId == null) {
			if (other.invoiceStatusId != null)
				return false;
		} else if (!invoiceStatusId.equals(other.invoiceStatusId))
			return false;
		if (invoiceType == null) {
			if (other.invoiceType != null)
				return false;
		} else if (!invoiceType.equals(other.invoiceType))
			return false;
		if (lc == null) {
			if (other.lc != null)
				return false;
		} else if (!lc.equals(other.lc))
			return false;
		if (updateBy == null) {
			if (other.updateBy != null)
				return false;
		} else if (!updateBy.equals(other.updateBy))
			return false;
		if (updateTime == null) {
			if (other.updateTime != null)
				return false;
		} else if (!updateTime.equals(other.updateTime))
			return false;

		if (percentage == null) {
			if (other.percentage != null)
				return false;
		} else if (!percentage.equals(other.percentage))
			return false;
		if (supplierInvoiceNumber == null) {
			if (other.supplierInvoiceNumber != null)
				return false;
		} else if (!supplierInvoiceNumber.equals(other.supplierInvoiceNumber))
			return false;

		if (paymentMode == null) {
			if (other.paymentMode != null)
				return false;
		} else if (!paymentMode.equals(other.paymentMode))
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
		
		if (paymentDueDate == null) {
			if (other.paymentDueDate != null)
				return false;
		} else if (!paymentDueDate.equals(other.paymentDueDate))
			return false;
		return true;
	}

}