package com.bpt.entity.history;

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
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;

/**
 * The persistent class for the letterofcredit database table.
 * 
 */
@Entity
@Table(name = "letterofcredit_copy")
public class LetterofcreditHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(name = "counterparty_id")
	private Integer counterpartyId;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_date")
	private Date effectiveDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "expiry_date")
	private Date expiryDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "request_date")
	private Date requestDate;

	@Column(name = "issue_bank_id")
	private Integer issueBankId;

	@Column(name = "lc_amount")
	private BigDecimal lcAmount;

	@Column(name = "lc_currency_id")
	private Integer lcCurrencyId;

	@Temporal(TemporalType.DATE)
	@Column(name = "lc_date")
	private Date lcDate;

	@Column(name = "lc_reference")
	private String lcReference;

	@Column(name = "lc_short_desc")
	private String lcShortDesc;

	@Column(name = "lc_type_id")
	private Integer lcTypeId;

	@Column(name = "status_id")
	private Integer statusId;

	@Column(name = "legal_entity")
	private Integer legalEntityId;

	private String tag;

	@Column(name = "doc_credit")
	private String docCredit;

	@Column(name = "sight_usance")
	private String sightUsance;

	@Column(name = "back_to_back")
	private String backToBack;

	@Column(name = "red_clause")
	private String redClause;

	private String imported;

	@Column(name = "form_of_credit")
	private Integer formOfCreditId;

	@Column(name = "application_rule")
	private Integer applicationRuleId;

	@Column(name = "applicant")
	private Integer applicantId;

	@Column(name = "re_imbursement")
	private String reImbursement;

	@Column(name = "day_type")
	private Integer dayTypeId;

	@Column(name = "holiday_type")
	private Integer holidayTypeId;

	@Column(name = "revolving_lc")
	private String revolvingLC;

	@Column(name = "external_ref")
	private String externalRef;

	@Column(name = "confirming_bank")
	private Integer confirmingBankId;

	@Column(name = "advising_bank")
	private Integer advisingBankId;

	@Column(name = "reimbursing_bank")
	private Integer reimbursingBankId;

	@Column(name = "negotiating_bank")
	private Integer negotiatingBankId;

	@Column(name = "available_by")
	private Integer availableBy;

	@Column(name = "due_date")
	private Date dueDate;

	@Column(name = "doc_recive_date")
	private Date docReciveDate;

	@Column(name = "payment_assured")
	private String paymentAssured;

	@Column(name = "usance_days")
	private Integer usanceDays;

	@Column(name = "red_clause_amount")
	private BigDecimal redClauseAmount;

	@Column(name = "positive_tolerance")
	private BigDecimal positiveTolerance;

	@Column(name = "negative_tolerance")
	private BigDecimal negativeTolerance;

	@Column(name = "doc_presentation_days")
	private Integer docPresentationDays;

	private String presentation;

	@Column(name = "presentation_basis")
	private Integer presentationBasisId;

	@Column(name = "partial_shipment_allowed")
	private String partialShipmentAllowed;

	@Column(name = "transhipment_allowed")
	private String transhipmentAllowed;

	@Column(name = "charges_account")
	private Integer chargesAccountId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "lc_amount_calculation")
	private String lcAmountCalculation;

	@Column(name = "annual_interest_rate")
	private BigDecimal annualInterestRate;

	@Column(name = "place_of_expiry_id")
	private Integer placeOfExpiryId;

	@Column(name = "latest_shipment_date")
	private Date latestShipmentDate;

	@Column(name = "latest_open_date")
	private Date latestOpenDate;

	@Column(name = "expiry_date_desc")
	private String expiryDateDesc;

	@Column(name = "letterofcredit_id")
	private Integer letterofcreditId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	@Column(name = "actual_lc_expiry_date")
	private Date actualLCExpiryDate;
	
	@Column(name = "edit_times")
	private Integer editTimes;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settlement_times")
	private Item settlementTimes;
	
	@Column(name = "comments")
	private String comments;

	public Item getSettlementTimes() {
		return settlementTimes;
	}

	public void setSettlementTimes(Item settlementTimes) {
		this.settlementTimes = settlementTimes;
	}
	
	public Integer getEditTimes() {
		return editTimes;
	}

	public void setEditTimes(Integer editTimes) {
		this.editTimes = editTimes;
	}

	public LetterofcreditHistory() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Date getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public BigDecimal getLcAmount() {
		return lcAmount;
	}

	public void setLcAmount(BigDecimal lcAmount) {
		this.lcAmount = lcAmount;
	}

	public Date getLcDate() {
		return lcDate;
	}

	public void setLcDate(Date lcDate) {
		this.lcDate = lcDate;
	}

	public String getLcReference() {
		return lcReference;
	}

	public void setLcReference(String lcReference) {
		this.lcReference = lcReference;
	}

	public String getLcShortDesc() {
		return lcShortDesc;
	}

	public void setLcShortDesc(String lcShortDesc) {
		this.lcShortDesc = lcShortDesc;
	}

	public Integer getCounterpartyId() {
		return counterpartyId;
	}

	public void setCounterpartyId(Integer counterpartyId) {
		this.counterpartyId = counterpartyId;
	}

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	public Integer getIssueBankId() {
		return issueBankId;
	}

	public void setIssueBankId(Integer issueBankId) {
		this.issueBankId = issueBankId;
	}

	public Integer getLcCurrencyId() {
		return lcCurrencyId;
	}

	public void setLcCurrencyId(Integer lcCurrencyId) {
		this.lcCurrencyId = lcCurrencyId;
	}

	public Integer getLcTypeId() {
		return lcTypeId;
	}

	public void setLcTypeId(Integer lcTypeId) {
		this.lcTypeId = lcTypeId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Integer getLegalEntityId() {
		return legalEntityId;
	}

	public void setLegalEntityId(Integer legalEntityId) {
		this.legalEntityId = legalEntityId;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}

	public String getDocCredit() {
		return docCredit;
	}

	public void setDocCredit(String docCredit) {
		this.docCredit = docCredit;
	}

	public String getSightUsance() {
		return sightUsance;
	}

	public void setSightUsance(String sightUsance) {
		this.sightUsance = sightUsance;
	}

	public String getBackToBack() {
		return backToBack;
	}

	public void setBackToBack(String backToBack) {
		this.backToBack = backToBack;
	}

	public String getRedClause() {
		return redClause;
	}

	public void setRedClause(String redClause) {
		this.redClause = redClause;
	}

	public String getImported() {
		return imported;
	}

	public void setImported(String imported) {
		this.imported = imported;
	}

	public Integer getFormOfCreditId() {
		return formOfCreditId;
	}

	public void setFormOfCreditId(Integer formOfCreditId) {
		this.formOfCreditId = formOfCreditId;
	}

	public Integer getApplicationRuleId() {
		return applicationRuleId;
	}

	public void setApplicationRuleId(Integer applicationRuleId) {
		this.applicationRuleId = applicationRuleId;
	}

	public Integer getApplicantId() {
		return applicantId;
	}

	public void setApplicantId(Integer applicantId) {
		this.applicantId = applicantId;
	}

	public String getReImbursement() {
		return reImbursement;
	}

	public void setReImbursement(String reImbursement) {
		this.reImbursement = reImbursement;
	}

	public Integer getDayTypeId() {
		return dayTypeId;
	}

	public void setDayTypeId(Integer dayTypeId) {
		this.dayTypeId = dayTypeId;
	}

	public Integer getHolidayTypeId() {
		return holidayTypeId;
	}

	public void setHolidayTypeId(Integer holidayTypeId) {
		this.holidayTypeId = holidayTypeId;
	}

	public String getRevolvingLC() {
		return revolvingLC;
	}

	public void setRevolvingLC(String revolvingLC) {
		this.revolvingLC = revolvingLC;
	}

	public String getExternalRef() {
		return externalRef;
	}

	public void setExternalRef(String externalRef) {
		this.externalRef = externalRef;
	}

	public Integer getConfirmingBankId() {
		return confirmingBankId;
	}

	public void setConfirmingBankId(Integer confirmingBankId) {
		this.confirmingBankId = confirmingBankId;
	}

	public Integer getAdvisingBankId() {
		return advisingBankId;
	}

	public void setAdvisingBankId(Integer advisingBankId) {
		this.advisingBankId = advisingBankId;
	}

	public Integer getReimbursingBankId() {
		return reimbursingBankId;
	}

	public void setReimbursingBankId(Integer reimbursingBankId) {
		this.reimbursingBankId = reimbursingBankId;
	}

	public Integer getNegotiatingBankId() {
		return negotiatingBankId;
	}

	public void setNegotiatingBankId(Integer negotiatingBankId) {
		this.negotiatingBankId = negotiatingBankId;
	}

	public Integer getAvailableBy() {
		return availableBy;
	}

	public void setAvailableBy(Integer availableBy) {
		this.availableBy = availableBy;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public Date getDocReciveDate() {
		return docReciveDate;
	}

	public void setDocReciveDate(Date docReciveDate) {
		this.docReciveDate = docReciveDate;
	}

	public String getPaymentAssured() {
		return paymentAssured;
	}

	public void setPaymentAssured(String paymentAssured) {
		this.paymentAssured = paymentAssured;
	}

	public Integer getUsanceDays() {
		return usanceDays;
	}

	public void setUsanceDays(Integer usanceDays) {
		this.usanceDays = usanceDays;
	}

	public BigDecimal getRedClauseAmount() {
		return redClauseAmount;
	}

	public void setRedClauseAmount(BigDecimal redClauseAmount) {
		this.redClauseAmount = redClauseAmount;
	}

	public BigDecimal getPositiveTolerance() {
		return positiveTolerance;
	}

	public void setPositiveTolerance(BigDecimal positiveTolerance) {
		this.positiveTolerance = positiveTolerance;
	}

	public BigDecimal getNegativeTolerance() {
		return negativeTolerance;
	}

	public void setNegativeTolerance(BigDecimal negativeTolerance) {
		this.negativeTolerance = negativeTolerance;
	}

	public Integer getDocPresentationDays() {
		return docPresentationDays;
	}

	public void setDocPresentationDays(Integer docPresentationDays) {
		this.docPresentationDays = docPresentationDays;
	}

	public String getPresentation() {
		return presentation;
	}

	public void setPresentation(String presentation) {
		this.presentation = presentation;
	}

	public Integer getPresentationBasisId() {
		return presentationBasisId;
	}

	public void setPresentationBasisId(Integer presentationBasisId) {
		this.presentationBasisId = presentationBasisId;
	}

	public String getPartialShipmentAllowed() {
		return partialShipmentAllowed;
	}

	public void setPartialShipmentAllowed(String partialShipmentAllowed) {
		this.partialShipmentAllowed = partialShipmentAllowed;
	}

	public String getTranshipmentAllowed() {
		return transhipmentAllowed;
	}

	public void setTranshipmentAllowed(String transhipmentAllowed) {
		this.transhipmentAllowed = transhipmentAllowed;
	}

	public Integer getChargesAccountId() {
		return chargesAccountId;
	}

	public void setChargesAccountId(Integer chargesAccountId) {
		this.chargesAccountId = chargesAccountId;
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

	public String getLcAmountCalculation() {
		return lcAmountCalculation;
	}

	public void setLcAmountCalculation(String lcAmountCalculation) {
		this.lcAmountCalculation = lcAmountCalculation;
	}

	public BigDecimal getAnnualInterestRate() {
		return annualInterestRate;
	}

	public void setAnnualInterestRate(BigDecimal annualInterestRate) {
		this.annualInterestRate = annualInterestRate;
	}

	public Integer getPlaceOfExpiryId() {
		return placeOfExpiryId;
	}

	public void setPlaceOfExpiryId(Integer placeOfExpiryId) {
		this.placeOfExpiryId = placeOfExpiryId;
	}

	public Date getLatestShipmentDate() {
		return latestShipmentDate;
	}

	public void setLatestShipmentDate(Date latestShipmentDate) {
		this.latestShipmentDate = latestShipmentDate;
	}

	public Date getLatestOpenDate() {
		return latestOpenDate;
	}

	public void setLatestOpenDate(Date latestOpenDate) {
		this.latestOpenDate = latestOpenDate;
	}

	public String getExpiryDateDesc() {
		return expiryDateDesc;
	}

	public void setExpiryDateDesc(String expiryDateDesc) {
		this.expiryDateDesc = expiryDateDesc;
	}

	public Integer getLetterofcreditId() {
		return letterofcreditId;
	}

	public void setLetterofcreditId(Integer letterofcreditId) {
		this.letterofcreditId = letterofcreditId;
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
		
	public Date getActualLCExpiryDate() {
		return actualLCExpiryDate;
	}

	public void setActualLCExpiryDate(Date actualLCExpiryDate) {
		this.actualLCExpiryDate = actualLCExpiryDate;
	}
	
	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}


	@Override
	public void paste(Object obj) {
		Letterofcredit letterofcredit = (Letterofcredit) obj;
		if (letterofcredit.getCounterparty() != null) {
			this.counterpartyId = letterofcredit.getCounterparty().getId();
		}
		this.effectiveDate = letterofcredit.getEffectiveDate();
		this.expiryDate = letterofcredit.getExpiryDate();
		this.requestDate = letterofcredit.getRequestDate();
		if (letterofcredit.getIssueBank() != null) {
			this.issueBankId = letterofcredit.getIssueBank().getId();
		}
		this.lcAmount = letterofcredit.getLcAmount();
		if (letterofcredit.getLcCurrency() != null) {
			this.lcCurrencyId = letterofcredit.getLcCurrency().getId();
		}
		this.lcDate = letterofcredit.getLcDate();
		this.lcReference = letterofcredit.getLcReference();
		this.lcShortDesc = letterofcredit.getLcShortDesc();
		if (letterofcredit.getLcType() != null) {
			this.lcTypeId = letterofcredit.getLcType().getId();
		}
		if (letterofcredit.getStatus() != null) {
			this.statusId = letterofcredit.getStatus().getId();
		}
		if (letterofcredit.getLegalEntity() != null) {
			this.legalEntityId = letterofcredit.getLegalEntity().getId();
		}
		this.tag = letterofcredit.getTag();
		this.docCredit = letterofcredit.getDocCredit();
		this.sightUsance = letterofcredit.getSightUsance();
		this.backToBack = letterofcredit.getBackToBack();
		this.redClause = letterofcredit.getRedClause();
		this.imported = letterofcredit.getImported();
		if (letterofcredit.getFormOfCredit() != null) {
			this.formOfCreditId = letterofcredit.getFormOfCredit().getId();
		}
		if (letterofcredit.getApplicationRule() != null) {
			this.applicationRuleId = letterofcredit.getApplicationRule().getId();
		}
		if (letterofcredit.getApplicant() != null) {
			this.applicantId = letterofcredit.getApplicant().getId();
		}
		if (letterofcredit.getReimbursingBank() != null) {
			this.reimbursingBankId = letterofcredit.getReimbursingBank().getId();
		}
		this.reImbursement = letterofcredit.getReImbursement();
		if (letterofcredit.getDayType() != null) {
			this.dayTypeId = letterofcredit.getDayType().getId();
		}
		if (letterofcredit.getHolidayType() != null) {
			this.holidayTypeId = letterofcredit.getHolidayType().getId();
		}
		this.revolvingLC = letterofcredit.getRevolvingLC();
		this.externalRef = letterofcredit.getExternalRef();
		if (letterofcredit.getConfirmingBank() != null) {
			this.confirmingBankId = letterofcredit.getConfirmingBank().getId();
		}
		if (letterofcredit.getAdvisingBank() != null) {
			this.advisingBankId = letterofcredit.getAdvisingBank().getId();
		}
		if (letterofcredit.getNegotiatingBank() != null) {
			this.negotiatingBankId = letterofcredit.getNegotiatingBank().getId();
		}
		if (letterofcredit.getAvailableBy() != null) {
			this.availableBy = letterofcredit.getAvailableBy().getId();
		}
		this.dueDate = letterofcredit.getDueDate();
		this.paymentAssured = letterofcredit.getPaymentAssured();
		this.usanceDays = letterofcredit.getUsanceDays();
		this.redClause = letterofcredit.getRedClause();
		this.redClauseAmount = letterofcredit.getRedClauseAmount();
		this.positiveTolerance = letterofcredit.getPositiveTolerance();
		this.negativeTolerance = letterofcredit.getNegativeTolerance();
		this.docPresentationDays = letterofcredit.getDocPresentationDays();
		this.presentation = letterofcredit.getPresentation();
		if (letterofcredit.getPresentationBasis() != null) {
			this.presentationBasisId = letterofcredit.getPresentationBasis().getId();
		}
		this.partialShipmentAllowed = letterofcredit.getPartialShipmentAllowed();
		this.transhipmentAllowed = letterofcredit.getTranshipmentAllowed();
		if (letterofcredit.getChargesAccount() != null) {
			this.chargesAccountId = letterofcredit.getChargesAccount().getId();
		}
		if (letterofcredit.getCreateBy() != null) {
			this.createBy = letterofcredit.getCreateBy().getId();
		}
		this.createTime = letterofcredit.getCreateTime();
		if (letterofcredit.getUpdateBy() != null) {
			this.updateBy = letterofcredit.getUpdateBy().getId();
		}
		this.updateTime = letterofcredit.getUpdateTime();
		this.lcAmountCalculation = letterofcredit.getLcAmountCalculation();
		this.annualInterestRate = letterofcredit.getAnnualInterestRate();
		if (letterofcredit.getPlaceOfExpiry() != null) {
			this.placeOfExpiryId = letterofcredit.getPlaceOfExpiry().getId();
		}
		this.latestShipmentDate = letterofcredit.getLatestShipmentDate();
		this.latestOpenDate = letterofcredit.getLatestOpenDate();
		this.expiryDateDesc = letterofcredit.getExpiryDateDesc();
		this.letterofcreditId = letterofcredit.getId();
		this.actualLCExpiryDate=letterofcredit.getActualLCExpiryDate();
		this.editTimes = letterofcredit.getEditTimes();
		this.setSettlementTimes(letterofcredit.getSettlementTimes());
		this.setComments(letterofcredit.getComments());
	}

}