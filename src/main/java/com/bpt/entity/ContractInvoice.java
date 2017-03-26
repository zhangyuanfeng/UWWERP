package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;

/**
 * The persistent class for the contract_invoice database table.
 * 
 */
@Entity
@Table(name = "contract_invoice")
@NamedQuery(name = "ContractInvoice.findAll", query = "SELECT c FROM ContractInvoice c")
public class ContractInvoice implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double amount;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_id")
	private Letterofcredit lc;
	
	@Column(name = "update_time")
	private Date updateTime;
	
	@Column(name = "counterparty_ref")
	private String counterpartyRef;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "doc_file_id")
	private ContractEventFile invoiceFile;
	
	
	public ContractInvoice() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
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
	
	

	public ContractEventFile getInvoiceFile() {
		return invoiceFile;
	}

	public void setInvoiceFile(ContractEventFile invoiceFile) {
		this.invoiceFile = invoiceFile;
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
	
	

}