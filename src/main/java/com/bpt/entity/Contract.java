package com.bpt.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * The persistent class for the contract database table.
 * 
 */
@Entity
@NamedQuery(name = "Contract.findAll", query = "SELECT c FROM Contract c")
public class Contract implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "contract_date")
	private Date contractDate;

	@Column(name = "contract_id")
	private String contractId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_type_id")
	private Item contractTypeId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_id")
	private Company counterpartyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "regard_counterparty_id")
	private Company regardCounterpartyId;

	@Column(name = "payment_due_date")
	private String paymentDueDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency_id")
	private Item currencyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "invoice_counterparty_id")
	private Company invoiceCounterpartyId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_update_time")
	private Date lastUpdateTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "operation_user_id")
	private User operationUserId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_term_id")
	private Item paymentTermId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "role_id")
	private Item roleId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ship_counterparty_id")
	private Company shipCounterpartyId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private ContractStatus statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "broker_id")
	private Company broker;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "trader_id")
	private User traderId;

	@Column(name = "io_number")
	private String ioNumber;

	@Column(name = "counterparty_ref")
	private String counterpartyRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "load_location_id")
	private Port loadLocation;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "unload_location_id")
	private Port unloadLocation;

	@Temporal(TemporalType.DATE)
	@Column(name = "load_date_start")
	private Date latestUnloadDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "load_date_end")
	private Date loadEndDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "unload_date_end")
	private Date loadStartDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "incoterms_type_id")
	private Item incorterms;

	// 2017-02-14 BE-30
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_time")
	private Date createTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cost_center")
	private CompanyTeam costCenter;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "offer_type_id")
	private Item offerType;

	@Column(name = "offer_date")
	private Date offerDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "offer_counterparty_id")
	private Company offerCounterparty;

	private String strategy;

	@Column(name = "payment_terms_remarks")
	private String paymentTermsRemarks;

	@Column(name = "ciq_due_date")
	private Integer ciqDueDate;

	private String turntime;

	@Column(name = "demurrage_rate")
	private Double demurrageRate;

	@Column(name = "additional_remarks")
	private String additionalRemarks;

	@Column(name = "offer_confirmation_date")
	private Date offerConfirmationDate;

	public Contract() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public String getContractId() {
		return contractId;
	}

	public void setContractId(String contractId) {
		this.contractId = contractId;
	}

	public Item getContractTypeId() {
		return contractTypeId;
	}

	public void setContractTypeId(Item contractTypeId) {
		this.contractTypeId = contractTypeId;
	}

	public Company getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Company counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Item getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Item currencyId) {
		this.currencyId = currencyId;
	}

	public Company getInvoiceCounterpartyId() {
		return invoiceCounterpartyId;
	}

	public void setInvoiceCounterpartyId(Company invoiceCounterpartyId) {
		this.invoiceCounterpartyId = invoiceCounterpartyId;
	}

	public Date getLastUpdateTime() {
		return lastUpdateTime;
	}

	public void setLastUpdateTime(Date lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	public User getOperationUserId() {
		return operationUserId;
	}

	public void setOperationUserId(User operationUserId) {
		this.operationUserId = operationUserId;
	}

	public Item getPaymentTermId() {
		return paymentTermId;
	}

	public void setPaymentTermId(Item paymentTermId) {
		this.paymentTermId = paymentTermId;
	}

	public Item getRoleId() {
		return roleId;
	}

	public void setRoleId(Item roleId) {
		this.roleId = roleId;
	}

	public Company getShipCounterpartyId() {
		return shipCounterpartyId;
	}

	public void setShipCounterpartyId(Company shipCounterpartyId) {
		this.shipCounterpartyId = shipCounterpartyId;
	}

	public ContractStatus getStatusId() {
		return statusId;
	}

	public void setStatusId(ContractStatus statusId) {
		this.statusId = statusId;
	}

	public Company getBroker() {
		return broker;
	}

	public void setBroker(Company broker) {
		this.broker = broker;
	}

	public User getTraderId() {
		return traderId;
	}

	public void setTraderId(User traderId) {
		this.traderId = traderId;
	}

	public String getIoNumber() {
		return ioNumber;
	}

	public void setIoNumber(String ioNumber) {
		this.ioNumber = ioNumber;
	}

	public Port getLoadLocation() {
		return loadLocation;
	}

	public void setLoadLocation(Port loadLocation) {
		this.loadLocation = loadLocation;
	}

	public Port getUnloadLocation() {
		return unloadLocation;
	}

	public void setUnloadLocation(Port unloadLocation) {
		this.unloadLocation = unloadLocation;
	}

	public Date getLatestUnloadDate() {
		return latestUnloadDate;
	}

	public void setLatestUnloadDate(Date latestUnloadDate) {
		this.latestUnloadDate = latestUnloadDate;
	}

	public Date getLoadEndDate() {
		return loadEndDate;
	}

	public void setLoadEndDate(Date loadEndDate) {
		this.loadEndDate = loadEndDate;
	}

	public Date getLoadStartDate() {
		return loadStartDate;
	}

	public void setLoadStartDate(Date loadStartDate) {
		this.loadStartDate = loadStartDate;
	}

	public Item getIncorterms() {
		return incorterms;
	}

	public void setIncorterms(Item incorterms) {
		this.incorterms = incorterms;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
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

	public CompanyTeam getCostCenter() {
		return costCenter;
	}

	public void setCostCenter(CompanyTeam costCenter) {
		this.costCenter = costCenter;
	}

	public Company getRegardCounterpartyId() {
		return regardCounterpartyId;
	}

	public void setRegardCounterpartyId(Company regardCounterpartyId) {
		this.regardCounterpartyId = regardCounterpartyId;
	}

	public String getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(String paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Item getOfferType() {
		return offerType;
	}

	public void setOfferType(Item offerType) {
		this.offerType = offerType;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
	}

	public Company getOfferCounterparty() {
		return offerCounterparty;
	}

	public void setOfferCounterparty(Company offerCounterparty) {
		this.offerCounterparty = offerCounterparty;
	}

	public String getStrategy() {
		return strategy;
	}

	public void setStrategy(String strategy) {
		this.strategy = strategy;
	}

	public String getPaymentTermsRemarks() {
		return paymentTermsRemarks;
	}

	public void setPaymentTermsRemarks(String paymentTermsRemarks) {
		this.paymentTermsRemarks = paymentTermsRemarks;
	}

	public Integer getCiqDueDate() {
		return ciqDueDate;
	}

	public void setCiqDueDate(Integer ciqDueDate) {
		this.ciqDueDate = ciqDueDate;
	}

	public String getTurntime() {
		return turntime;
	}

	public void setTurntime(String turntime) {
		this.turntime = turntime;
	}

	public Double getDemurrageRate() {
		return demurrageRate;
	}

	public void setDemurrageRate(Double demurrageRate) {
		this.demurrageRate = demurrageRate;
	}

	public String getAdditionalRemarks() {
		return additionalRemarks;
	}

	public void setAdditionalRemarks(String additionalRemarks) {
		this.additionalRemarks = additionalRemarks;
	}

	public Date getOfferConfirmationDate() {
		return offerConfirmationDate;
	}

	public void setOfferConfirmationDate(Date offerConfirmationDate) {
		this.offerConfirmationDate = offerConfirmationDate;
	}

	@Override
	public int hashCode() {
		final int prime = 32;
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
		Contract other = (Contract) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}
}