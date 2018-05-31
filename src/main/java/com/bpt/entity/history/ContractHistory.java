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
import com.bpt.entity.Contract;

/**
 * The persistent class for the contract database table.
 * 
 */
@Entity
@Table(name = "contract_history")
public class ContractHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "contract_date")
	private Date contractDate;

	@Column(name = "contract_ref")
	private String contractRef;

	@Column(name = "contract_type_id")
	private Integer contractTypeId;

	@Column(name = "counterparty_id")
	private Integer counterpartyId;

	@Column(name = "regard_counterparty_id")
	private Integer regardCounterpartyId;

	@Column(name = "payment_due_date")
	private String paymentDueDate;

	@Column(name = "currency_id")
	private Integer currencyId;

	@Column(name = "invoice_counterparty_id")
	private Integer invoiceCounterpartyId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_update_time")
	private Date lastUpdateTime;

	@Column(name = "operation_user_id")
	private Integer operationUserId;

	@Column(name = "payment_term_id")
	private Integer paymentTermId;

	@Column(name = "role_id")
	private Integer roleId;

	@Column(name = "ship_counterparty_id")
	private Integer shipCounterpartyId;

	@Column(name = "status_id")
	private Integer statusId;

	@Column(name = "broker_id")
	private Integer brokerId;

	@Column(name = "trader_id")
	private Integer traderId;

	@Column(name = "io_number")
	private String ioNumber;

	@Column(name = "counterparty_ref")
	private String counterpartyRef;

	@Column(name = "load_location_id")
	private Integer loadLocationId;

	@Column(name = "unload_location_id")
	private Integer unloadLocationId;

	@Temporal(TemporalType.DATE)
	@Column(name = "load_date_start")
	private Date latestUnloadDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "load_date_end")
	private Date loadEndDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "unload_date_end")
	private Date loadStartDate;

	@Column(name = "incoterms_type_id")
	private Integer incortermsTypeId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "cost_center")
	private Integer costCenter;

	@Column(name = "offer_type_id")
	private Integer offerTypeId;

	@Column(name = "offer_date")
	private Date offerDate;

	@Column(name = "offer_counterparty_id")
	private Integer offerCounterpartyId;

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

	@Column(name = "ltc_id")
	private Integer longTermContractId;

	private Integer version;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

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

	public ContractHistory() {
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

	public Integer getContractTypeId() {
		return contractTypeId;
	}

	public void setContractTypeId(Integer contractTypeId) {
		this.contractTypeId = contractTypeId;
	}

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Integer getRegardCounterpartyId() {
		return regardCounterpartyId;
	}

	public void setRegardCounterpartyId(Integer regardCounterpartyId) {
		this.regardCounterpartyId = regardCounterpartyId;
	}

	public String getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(String paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getInvoiceCounterpartyId() {
		return invoiceCounterpartyId;
	}

	public void setInvoiceCounterpartyId(Integer invoiceCounterpartyId) {
		this.invoiceCounterpartyId = invoiceCounterpartyId;
	}

	public Date getLastUpdateTime() {
		return lastUpdateTime;
	}

	public void setLastUpdateTime(Date lastUpdateTime) {
		this.lastUpdateTime = lastUpdateTime;
	}

	public Integer getOperationUserId() {
		return operationUserId;
	}

	public void setOperationUserId(Integer operationUserId) {
		this.operationUserId = operationUserId;
	}

	public Integer getPaymentTermId() {
		return paymentTermId;
	}

	public void setPaymentTermId(Integer paymentTermId) {
		this.paymentTermId = paymentTermId;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public Integer getShipCounterpartyId() {
		return shipCounterpartyId;
	}

	public void setShipCounterpartyId(Integer shipCounterpartyId) {
		this.shipCounterpartyId = shipCounterpartyId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getTraderId() {
		return traderId;
	}

	public void setTraderId(Integer traderId) {
		this.traderId = traderId;
	}

	public String getIoNumber() {
		return ioNumber;
	}

	public void setIoNumber(String ioNumber) {
		this.ioNumber = ioNumber;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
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

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getCostCenter() {
		return costCenter;
	}

	public void setCostCenter(Integer costCenter) {
		this.costCenter = costCenter;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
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

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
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

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getBrokerId() {
		return brokerId;
	}

	public void setBrokerId(Integer brokerId) {
		this.brokerId = brokerId;
	}

	public Integer getLoadLocationId() {
		return loadLocationId;
	}

	public void setLoadLocationId(Integer loadLocationId) {
		this.loadLocationId = loadLocationId;
	}

	public Integer getUnloadLocationId() {
		return unloadLocationId;
	}

	public void setUnloadLocationId(Integer unloadLocationId) {
		this.unloadLocationId = unloadLocationId;
	}

	public Integer getIncortermsTypeId() {
		return incortermsTypeId;
	}

	public void setIncortermsTypeId(Integer incortermsTypeId) {
		this.incortermsTypeId = incortermsTypeId;
	}

	public Integer getOfferTypeId() {
		return offerTypeId;
	}

	public void setOfferTypeId(Integer offerTypeId) {
		this.offerTypeId = offerTypeId;
	}

	public Integer getOfferCounterpartyId() {
		return offerCounterpartyId;
	}

	public void setOfferCounterpartyId(Integer offerCounterpartyId) {
		this.offerCounterpartyId = offerCounterpartyId;
	}

	public Integer getLongTermContractId() {
		return longTermContractId;
	}

	public void setLongTermContractId(Integer longTermContractId) {
		this.longTermContractId = longTermContractId;
	}

	public Date getSignedDate() {
		return signedDate;
	}

	public void setSignedDate(Date signedDate) {
		this.signedDate = signedDate;
	}

	@Override
	public void paste(Object obj) {

		Contract contract = (Contract) obj;

		this.contractId = contract.getId();

		this.additionalRemarks = contract.getAdditionalRemarks();
		if (contract.getBroker() != null) {
			this.brokerId = contract.getBroker().getId();
		} else {
			this.brokerId = null;
		}
		if (contract.getTraderId() != null) {
			this.traderId = contract.getTraderId().getId();
		} else {
			this.traderId = null;
		}
		this.ciqDueDate = contract.getCiqDueDate();
		this.contractDate = contract.getContractDate();
		this.contractRef = contract.getContractId();
		if (contract.getContractTypeId() != null) {
			this.contractTypeId = contract.getContractTypeId().getId();
		} else {
			this.contractTypeId = null;
		}
		if (contract.getCostCenter() != null) {
			this.costCenter = contract.getCostCenter().getId();
		} else {
			this.costCenter = null;
		}
		if (contract.getCounterpartyId() != null) {
			this.counterpartyId = contract.getCounterpartyId().getId();
		} else {
			this.counterpartyId = null;
		}
		this.counterpartyRef = contract.getCounterpartyRef();
		if (contract.getCreateBy() != null) {
			this.createBy = contract.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.createTime = contract.getCreateTime();
		if (contract.getCurrencyId() != null) {
			this.currencyId = contract.getCurrencyId().getId();
		} else {
			this.currencyId = null;
		}
		this.demurrageRate = contract.getDemurrageRate();
		if (contract.getIncorterms() != null) {
			this.incortermsTypeId = contract.getIncorterms().getId();
		} else {
			this.incortermsTypeId = null;
		}
		if (contract.getInvoiceCounterpartyId() != null) {
			this.invoiceCounterpartyId = contract.getInvoiceCounterpartyId().getId();
		} else {
			this.invoiceCounterpartyId = null;
		}
		this.ioNumber = contract.getIoNumber();
		this.lastUpdateTime = contract.getLastUpdateTime();
		this.latestUnloadDate = contract.getLatestUnloadDate();
		this.loadEndDate = contract.getLoadEndDate();
		if (contract.getLoadLocation() != null) {
			this.loadLocationId = contract.getLoadLocation().getId();
		} else {
			this.loadLocationId = null;
		}
		this.loadStartDate = contract.getLoadStartDate();
		this.offerConfirmationDate = contract.getOfferConfirmationDate();
		if (contract.getOfferCounterparty() != null) {
			this.offerCounterpartyId = contract.getOfferCounterparty().getId();
		} else {
			this.offerCounterpartyId = null;
		}
		this.offerDate = contract.getOfferDate();
		if (contract.getOfferType() != null) {
			this.offerTypeId = contract.getOfferType().getId();
		} else {
			this.offerTypeId = null;
		}
		if (contract.getOperationUserId() != null) {
			this.operationUserId = contract.getOperationUserId().getId();
		} else {
			this.operationUserId = null;
		}
		this.paymentDueDate = contract.getPaymentDueDate();
		if (contract.getPaymentTermId() != null) {
			this.paymentTermId = contract.getPaymentTermId().getId();
		} else {
			this.paymentTermId = null;
		}
		this.paymentTermsRemarks = contract.getPaymentTermsRemarks();
		if (contract.getRegardCounterpartyId() != null) {
			this.regardCounterpartyId = contract.getRegardCounterpartyId().getId();
		} else {
			this.regardCounterpartyId = null;
		}
		if (contract.getRoleId() != null) {
			this.roleId = contract.getRoleId().getId();
		} else {
			this.roleId = null;
		}
		if (contract.getStatusId() != null) {
			this.statusId = contract.getStatusId().getId();
		} else {
			this.statusId = null;
		}
		this.strategy = contract.getStrategy();
		if (contract.getTraderId() != null) {
			this.traderId = contract.getTraderId().getId();
		} else {
			this.traderId = null;
		}
		this.turntime = contract.getTurntime();
		if (contract.getUpdateBy() != null) {
			this.updateBy = contract.getUpdateBy().getId();
		} else {
			this.updateBy = null;
		}
		if (contract.getUnloadLocation() != null) {
			this.unloadLocationId = contract.getUnloadLocation().getId();
		} else {
			this.unloadLocationId = null;
		}
		if (contract.getShipCounterpartyId() != null) {
			this.shipCounterpartyId = contract.getShipCounterpartyId().getId();
		} else {
			this.shipCounterpartyId = null;
		}
		this.updateTime = contract.getUpdateTime();
		if (contract.getLongTermContract() != null) {
			this.longTermContractId = contract.getLongTermContract().getId();
		} else
			this.longTermContractId = null;

		this.signedDate = contract.getSignedDate();
		this.databaseId = contract.getDatabaseId();
		this.databaseName = contract.getDatabaseName();
		this.signer = contract.getSigner();
		this.contractLanguage = contract.getContractLanguage();
		this.applicableLaw = contract.getApplicableLaw();
		this.arbitrationPlace = contract.getArbitrationPlace();
	}

}