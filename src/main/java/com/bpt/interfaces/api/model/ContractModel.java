package com.bpt.interfaces.api.model;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;

public class ContractModel {

	private String databaseName;

	private Integer databaseId;

	private Date contractDate;

	private String contractId;

	private Integer contractTypeId;

	private Integer counterpartyId;

	private Integer regardCounterpartyId;

	private String paymentDueDate;

	private Integer currencyId;

	private Integer invoiceCounterpartyId;

	private Date lastUpdateTime;

	private Integer operationUserId;

	private Integer paymentTermId;

	private Integer roleId;

	private Integer shipCounterpartyId;

	private Integer statusId;

	private Integer brokerId;

	private Integer traderId;

	private String ioNumber;

	private String counterpartyRef;

	private Integer loadLocationId;

	private Integer unloadLocationId;

	private Date latestUnloadDate;

	private Date loadEndDate;

	private Date loadStartDate;

	private Integer incortermsTypeId;

	private Integer createBy;

	private Date createTime;

	private Integer updateBy;

	private Date updateTime;

	private Integer costCenter;

	private Integer offerTypeId;

	private Date offerDate;

	private Integer offerCounterpartyId;

	private String strategy;

	private String paymentTermsRemarks;

	private Integer ciqDueDate;

	private String turntime;

	private BigDecimal demurrageRate;

	private String additionalRemarks;

	private Date offerConfirmationDate;

	private BigDecimal longTermAmount;

	private Integer profitCenterId;

	private Integer longTermContractId;

	private Date signedDate;
	
	private String signer;

	private String contractLanguage;

	private String applicableLaw;

	private String arbitrationPlace;

	private Date contractSignDeadline;
	
	private String commissionRate;

	private String oblReturnDate;

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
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

	public Integer getBrokerId() {
		return brokerId;
	}

	public void setBrokerId(Integer brokerId) {
		this.brokerId = brokerId;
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

	public Integer getIncortermsTypeId() {
		return incortermsTypeId;
	}

	public void setIncortermsTypeId(Integer incortermsTypeId) {
		this.incortermsTypeId = incortermsTypeId;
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

	public Integer getOfferTypeId() {
		return offerTypeId;
	}

	public void setOfferTypeId(Integer offerTypeId) {
		this.offerTypeId = offerTypeId;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
	}

	public Integer getOfferCounterpartyId() {
		return offerCounterpartyId;
	}

	public void setOfferCounterpartyId(Integer offerCounterpartyId) {
		this.offerCounterpartyId = offerCounterpartyId;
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

	public Integer getProfitCenterId() {
		return profitCenterId;
	}

	public void setProfitCenterId(Integer profitCenterId) {
		this.profitCenterId = profitCenterId;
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

	public String getSigner() {
		return signer;
	}

	public void setSigner(String signer) {
		this.signer = signer;
	}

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

	public Date getContractSignDeadline() {
		return contractSignDeadline;
	}

	public void setContractSignDeadline(Date contractSignDeadline) {
		this.contractSignDeadline = contractSignDeadline;
	}

	public String getCommissionRate() {
		return commissionRate;
	}

	public void setCommissionRate(String commissionRate) {
		this.commissionRate = commissionRate;
	}

	public String getOblReturnDate() {
		return oblReturnDate;
	}

	public void setOblReturnDate(String oblReturnDate) {
		this.oblReturnDate = oblReturnDate;
	}

	
}
