package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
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

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the contract database table.
 *
 */
@Entity
@NamedQuery(name = "Contract.findAll", query = "SELECT c FROM Contract c")
public class Contract implements Serializable, BaseEntity {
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
	private BigDecimal demurrageRate;

	@Column(name = "additional_remarks")
	private String additionalRemarks;

	@Column(name = "offer_confirmation_date")
	private Date offerConfirmationDate;

	@Column(name = "long_term_amount")
	private BigDecimal longTermAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "profit_center_id")
	private CompanyTeam profitCenter;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ltc_id")
	private LongTermContract longTermContract;

	@Column(name = "signed_date")
	private Date signedDate;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	@Column(name = "signer")
	private String signer;

	@Column(name = "contract_language")
	private String contractLanguage;

	@Column(name = "applicable_law")
	private String applicableLaw;

	@Column(name = "arbitration_place")
	private String arbitrationPlace;
	
	@Column(name = "commission_rate")
	private String commissionRate;
	
	@Column(name = "obl_return_date")
	private String oblReturnDate;

	@Column(name = "contract_sign_deadline")
	private Date contractSignDeadline;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_agent_id")
	private Company lcAgent;
	
	public String getContractLanguage() {
		return contractLanguage;
	}

	public void setContractLanguage(String contractLanguage) {
		this.contractLanguage = contractLanguage;
	}

	public String getApplicableLaw() {
		return applicableLaw;
	}

	public void setApplicableLaw(String applicableLaw) {
		this.applicableLaw = applicableLaw;
	}

	public String getArbitrationPlace() {
		return arbitrationPlace;
	}

	public void setArbitrationPlace(String arbitrationPlace) {
		this.arbitrationPlace = arbitrationPlace;
	}

	public String getSigner() {
		return signer;
	}

	public void setSigner(String signer) {
		this.signer = signer;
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

	public BigDecimal getDemurrageRate() {
		return demurrageRate;
	}

	public void setDemurrageRate(BigDecimal demurrageRate) {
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

	public BigDecimal getLongTermAmount() {
		return longTermAmount;
	}

	public void setLongTermAmount(BigDecimal longTermAmount) {
		this.longTermAmount = longTermAmount;
	}

	public CompanyTeam getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(CompanyTeam profitCenter) {
		this.profitCenter = profitCenter;
	}

	public LongTermContract getLongTermContract() {
		return longTermContract;
	}

	public void setLongTermContract(LongTermContract longTermContract) {
		this.longTermContract = longTermContract;
	}

	public Date getSignedDate() {
		return signedDate;
	}

	public void setSignedDate(Date signedDate) {
		this.signedDate = signedDate;
	}

	
	public String getCommissionRate() {
		return commissionRate;
	}

	public void setCommissionRate(String commissionRate) {
		this.commissionRate = commissionRate;
	}
	
	

	public Date getContractSignDeadline() {
		return contractSignDeadline;
	}

	public void setContractSignDeadline(Date contractSignDeadline) {
		this.contractSignDeadline = contractSignDeadline;
	}
	
	
	public String getOblReturnDate() {
		return oblReturnDate;
	}

	public void setOblReturnDate(String oblReturnDate) {
		this.oblReturnDate = oblReturnDate;
	}

	
	public Company getLcAgent() {
		return lcAgent;
	}

	public void setLcAgent(Company lcAgent) {
		this.lcAgent = lcAgent;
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

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Contract other = (Contract) obj;
		if (additionalRemarks == null) {
			if (other.additionalRemarks != null)
				return false;
		} else if (!additionalRemarks.equals(other.additionalRemarks))
			return false;
		if (broker == null) {
			if (other.broker != null)
				return false;
		} else if (!broker.equals(other.broker))
			return false;
		if (ciqDueDate == null) {
			if (other.ciqDueDate != null)
				return false;
		} else if (!ciqDueDate.equals(other.ciqDueDate))
			return false;
		if (contractDate == null) {
			if (other.contractDate != null)
				return false;
		} else if (!contractDate.equals(other.contractDate))
			return false;
		if (contractId == null) {
			if (other.contractId != null)
				return false;
		} else if (!contractId.equals(other.contractId))
			return false;
		if (contractTypeId == null) {
			if (other.contractTypeId != null)
				return false;
		} else if (!contractTypeId.equals(other.contractTypeId))
			return false;
		if (costCenter == null) {
			if (other.costCenter != null)
				return false;
		} else if (!costCenter.equals(other.costCenter))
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
		if (createTime == null) {
			if (other.createTime != null)
				return false;
		} else if (!createTime.equals(other.createTime))
			return false;
		if (currencyId == null) {
			if (other.currencyId != null)
				return false;
		} else if (!currencyId.equals(other.currencyId))
			return false;
		if (demurrageRate == null) {
			if (other.demurrageRate != null)
				return false;
		} else if (!demurrageRate.equals(other.demurrageRate))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (incorterms == null) {
			if (other.incorterms != null)
				return false;
		} else if (!incorterms.equals(other.incorterms))
			return false;
		if (invoiceCounterpartyId == null) {
			if (other.invoiceCounterpartyId != null)
				return false;
		} else if (!invoiceCounterpartyId.equals(other.invoiceCounterpartyId))
			return false;
		if (ioNumber == null) {
			if (other.ioNumber != null)
				return false;
		} else if (!ioNumber.equals(other.ioNumber))
			return false;
		if (lastUpdateTime == null) {
			if (other.lastUpdateTime != null)
				return false;
		} else if (!lastUpdateTime.equals(other.lastUpdateTime))
			return false;
		if (latestUnloadDate == null) {
			if (other.latestUnloadDate != null)
				return false;
		} else if (!latestUnloadDate.equals(other.latestUnloadDate))
			return false;
		if (loadEndDate == null) {
			if (other.loadEndDate != null)
				return false;
		} else if (!loadEndDate.equals(other.loadEndDate))
			return false;
		if (loadLocation == null) {
			if (other.loadLocation != null)
				return false;
		} else if (!loadLocation.equals(other.loadLocation))
			return false;
		if (loadStartDate == null) {
			if (other.loadStartDate != null)
				return false;
		} else if (!loadStartDate.equals(other.loadStartDate))
			return false;
		if (offerConfirmationDate == null) {
			if (other.offerConfirmationDate != null)
				return false;
		} else if (!offerConfirmationDate.equals(other.offerConfirmationDate))
			return false;
		if (offerCounterparty == null) {
			if (other.offerCounterparty != null)
				return false;
		} else if (!offerCounterparty.equals(other.offerCounterparty))
			return false;
		if (offerDate == null) {
			if (other.offerDate != null)
				return false;
		} else if (!offerDate.equals(other.offerDate))
			return false;
		if (offerType == null) {
			if (other.offerType != null)
				return false;
		} else if (!offerType.equals(other.offerType))
			return false;
		if (operationUserId == null) {
			if (other.operationUserId != null)
				return false;
		} else if (!operationUserId.equals(other.operationUserId))
			return false;
		if (paymentDueDate == null) {
			if (other.paymentDueDate != null)
				return false;
		} else if (!paymentDueDate.equals(other.paymentDueDate))
			return false;
		if (paymentTermId == null) {
			if (other.paymentTermId != null)
				return false;
		} else if (!paymentTermId.equals(other.paymentTermId))
			return false;
		if (paymentTermsRemarks == null) {
			if (other.paymentTermsRemarks != null)
				return false;
		} else if (!paymentTermsRemarks.equals(other.paymentTermsRemarks))
			return false;
		if (regardCounterpartyId == null) {
			if (other.regardCounterpartyId != null)
				return false;
		} else if (!regardCounterpartyId.equals(other.regardCounterpartyId))
			return false;
		if (roleId == null) {
			if (other.roleId != null)
				return false;
		} else if (!roleId.equals(other.roleId))
			return false;
		if (shipCounterpartyId == null) {
			if (other.shipCounterpartyId != null)
				return false;
		} else if (!shipCounterpartyId.equals(other.shipCounterpartyId))
			return false;
		if (statusId == null) {
			if (other.statusId != null)
				return false;
		} else if (!statusId.equals(other.statusId))
			return false;
		if (strategy == null) {
			if (other.strategy != null)
				return false;
		} else if (!strategy.equals(other.strategy))
			return false;
		if (traderId == null) {
			if (other.traderId != null)
				return false;
		} else if (!traderId.equals(other.traderId))
			return false;
		if (turntime == null) {
			if (other.turntime != null)
				return false;
		} else if (!turntime.equals(other.turntime))
			return false;
		if (unloadLocation == null) {
			if (other.unloadLocation != null)
				return false;
		} else if (!unloadLocation.equals(other.unloadLocation))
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
		if (signedDate == null) {
			if (other.signedDate != null)
				return false;
		} else if (!signedDate.equals(other.signedDate))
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
		if (signer == null) {
			if (other.signer != null)
				return false;
		} else if (!signer.equals(other.signer))
			return false;
		if (contractLanguage == null) {
			if (other.contractLanguage != null)
				return false;
		} else if (!contractLanguage.equals(other.contractLanguage))
			return false;
		if (applicableLaw == null) {
			if (other.applicableLaw != null)
				return false;
		} else if (!applicableLaw.equals(other.applicableLaw))
			return false;
		if (arbitrationPlace == null) {
			if (other.arbitrationPlace != null)
				return false;
		} else if (!arbitrationPlace.equals(other.arbitrationPlace))
			return false;
		return true;
	}

}