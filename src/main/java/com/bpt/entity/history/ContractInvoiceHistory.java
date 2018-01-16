package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractInvoice;

/**
 * The persistent class for the contract_invoice database table.
 * 
 */
@Entity
@Table(name = "contract_invoice_history")
public class ContractInvoiceHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	@Column(name = "invoice_ref")
	private String invoiceRef;

	@Column(name = "counterparty_id")
	private Integer counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name = "create_date")
	private Date createDate;

	private String detail;

	@Column(name = "invoice_status_id")
	private Integer invoiceStatusId;

	@Column(name = "currency")
	private Integer currencyId;

	@Column(name = "invoice_type_id")
	private Integer invoiceTypeId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "lc_id")
	private Integer lcId;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "counterparty_ref")
	private String counterpartyRef;

	@Column(name = "contract_invoice_id")
	private Integer contractInvoiceId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	private BigDecimal percentage;

	@Column(name = "supplier_invoice_number")
	private String supplierInvoiceNumber;

	@Column(name = "payment_mode_id")
	private Integer paymentModeId;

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

	public ContractInvoiceHistory() {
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

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Integer getInvoiceStatusId() {
		return invoiceStatusId;
	}

	public void setInvoiceStatusId(Integer invoiceStatusId) {
		this.invoiceStatusId = invoiceStatusId;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getInvoiceTypeId() {
		return invoiceTypeId;
	}

	public void setInvoiceTypeId(Integer invoiceTypeId) {
		this.invoiceTypeId = invoiceTypeId;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Integer updateBy) {
		this.updateBy = updateBy;
	}

	public Integer getLcId() {
		return lcId;
	}

	public void setLcId(Integer lcId) {
		this.lcId = lcId;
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

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	public BigDecimal getPercentage() {
		return percentage;
	}

	public void setPercentage(BigDecimal percentage) {
		this.percentage = percentage;
	}

	public String getSupplierInvoiceNumber() {
		return supplierInvoiceNumber;
	}

	public void setSupplierInvoiceNumber(String supplierInvoiceNumber) {
		this.supplierInvoiceNumber = supplierInvoiceNumber;
	}

	public Integer getPaymentModeId() {
		return paymentModeId;
	}

	public void setPaymentModeId(Integer paymentModeId) {
		this.paymentModeId = paymentModeId;
	}

	@Override
	public void paste(Object obj) {
		ContractInvoice contractInvoice = (ContractInvoice) obj;
		this.contractInvoiceId = contractInvoice.getId();
		this.amount = contractInvoice.getAmount();
		if (contractInvoice.getCounterpartyId() != null) {
			this.counterpartyId = contractInvoice.getCounterpartyId().getId();
		} else {
			this.counterpartyId = null;
		}
		this.counterpartyRef = contractInvoice.getCounterpartyRef();
		if (contractInvoice.getCreateBy() != null) {
			this.createBy = contractInvoice.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.createDate = contractInvoice.getCreateDate();
		this.createTime = contractInvoice.getCreateTime();
		this.detail = contractInvoice.getDetail();
		this.invoiceRef = contractInvoice.getInvoiceRef();
		if (contractInvoice.getInvoiceStatusId() != null) {
			this.invoiceStatusId = contractInvoice.getInvoiceStatusId().getId();
		} else {
			this.invoiceStatusId = null;
		}
		if (contractInvoice.getInvoiceType() != null) {
			this.invoiceTypeId = contractInvoice.getInvoiceType().getId();
		} else {
			this.invoiceTypeId = null;
		}
		if (contractInvoice.getLc() != null) {
			this.lcId = contractInvoice.getLc().getId();
		} else {
			this.lcId = null;
		}
		if (contractInvoice.getUpdateBy() != null) {
			this.updateBy = contractInvoice.getUpdateBy().getId();
		} else {
			this.updateBy = null;
		}
		this.updateTime = contractInvoice.getUpdateTime();

		this.percentage = contractInvoice.getPercentage();
		this.supplierInvoiceNumber = contractInvoice.getSupplierInvoiceNumber();
		if (contractInvoice.getPaymentMode() != null)
			this.paymentModeId = contractInvoice.getPaymentMode().getId();

		this.databaseId = contractInvoice.getDatabaseId();
		this.databaseName = contractInvoice.getDatabaseName();
	}

}