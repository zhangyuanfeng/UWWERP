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
import javax.persistence.Transient;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the letterofcredit database table.
 *
 */
@Entity
@NamedQuery(name = "Letterofcredit.findAll", query = "SELECT l FROM Letterofcredit l")
public class Letterofcredit implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_id")
	private Company counterparty;

	@Temporal(TemporalType.DATE)
	@Column(name = "effective_date")
	private Date effectiveDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "expiry_date")
	private Date expiryDate;

	@Temporal(TemporalType.DATE)
	@Column(name = "request_date")
	private Date requestDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "issue_bank_id")
	private Company issueBank;

	@Column(name = "lc_amount")
	private BigDecimal lcAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_currency_id")
	private Item lcCurrency;

	@Temporal(TemporalType.DATE)
	@Column(name = "lc_date")
	private Date lcDate;

	@Column(name = "lc_reference")
	private String lcReference;

	@Column(name = "lc_short_desc")
	private String lcShortDesc;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_type_id")
	private Item lcType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id")
	private Item status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "legal_entity")
	private Company legalEntity;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "form_of_credit")
	private Item formOfCredit;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "application_rule")
	private Item applicationRule;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "applicant")
	private Company applicant;

	@Column(name = "re_imbursement")
	private String reImbursement;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "day_type")
	private Item dayType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "holiday_type")
	private Item holidayType;

	@Column(name = "revolving_lc")
	private String revolvingLC;

	@Column(name = "external_ref")
	private String externalRef;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "confirming_bank")
	private Company confirmingBank;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "advising_bank")
	private Company advisingBank;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "reimbursing_bank")
	private Company reimbursingBank;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "negotiating_bank")
	private Company negotiatingBank;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "available_by")
	private Item availableBy;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "presentation_basis")
	private Item presentationBasis;

	@Column(name = "partial_shipment_allowed")
	private String partialShipmentAllowed;

	@Column(name = "transhipment_allowed")
	private String transhipmentAllowed;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "charges_account")
	private BankAccount chargesAccount;

	// 2017-02-14 BE-31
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

	@Column(name = "lc_amount_calculation")
	private String lcAmountCalculation;

	@Column(name = "annual_interest_rate")
	private BigDecimal annualInterestRate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "place_of_expiry_id")
	private Place placeOfExpiry;

	@Column(name = "latest_shipment_date")
	private Date latestShipmentDate;

	@Column(name = "latest_open_date")
	private Date latestOpenDate;

	@Column(name = "expiry_date_desc")
	private String expiryDateDesc;

	@Column(name = "actual_lc_expiry_date")
	private Date actualLCExpiryDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settlement_times")
	private Item settlementTimes;

	@Column(name = "settled_amt")
	private BigDecimal settledAmt;

	@Transient
	private BigDecimal settlingAmt;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "available_by_bank")
	private Item availableByBank;

	@Column(name = "edit_times")
	private Integer editTimes = 0;
	
	@Column(name = "dhl_no")
	private String dhlNo;
	
	@Column(name = "presentation_stage")
	private String presentationStage;
	
	@Column(name = "presentation_comment")
	private String presentationComment;
	
	@Column(name = "presentation_date")
	private Date presentationDate;
	
	@Column(name = "comments")
	private String comments;

	@Column(name = "btb_amount")
	private BigDecimal btbAmount;

	public Integer getEditTimes() {
		if(editTimes==null)
			editTimes = 0;
		return editTimes;
	}

	public void setEditTimes(Integer editTimes) {
		this.editTimes = editTimes;
	}

	public BigDecimal getSettlingAmt() {
		return (settlingAmt == null) ? getLcAmount().subtract(getSettledAmt()) : settlingAmt;
		// return settlingAmt;
	}

	public void setSettlingAmt(BigDecimal settlingAmt) {
		this.settlingAmt = settlingAmt;
	}

	public BigDecimal getSettledAmt() {

		return settledAmt == null ? new BigDecimal("0") : settledAmt;
	}

	public void setSettledAmt(BigDecimal settledAmt) {
		this.settledAmt = settledAmt;
	}

	public Letterofcredit() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Company getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(Company counterparty) {
		this.counterparty = counterparty;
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

	public Company getIssueBank() {
		return issueBank;
	}

	public void setIssueBank(Company issueBank) {
		this.issueBank = issueBank;
	}

	public BigDecimal getLcAmount() {
		return lcAmount;
	}

	public void setLcAmount(BigDecimal lcAmount) {
		this.lcAmount = lcAmount;
	}

	public Item getLcCurrency() {
		return lcCurrency;
	}

	public void setLcCurrency(Item lcCurrency) {
		this.lcCurrency = lcCurrency;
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

	public Item getLcType() {
		return lcType;
	}

	public void setLcType(Item lcType) {
		this.lcType = lcType;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Company getLegalEntity() {
		return legalEntity;
	}

	public void setLegalEntity(Company legalEntity) {
		this.legalEntity = legalEntity;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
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

	public Item getFormOfCredit() {
		return formOfCredit;
	}

	public void setFormOfCredit(Item formOfCredit) {
		this.formOfCredit = formOfCredit;
	}

	public Item getApplicationRule() {
		return applicationRule;
	}

	public void setApplicationRule(Item applicationRule) {
		this.applicationRule = applicationRule;
	}

	public Company getApplicant() {
		return applicant;
	}

	public void setApplicant(Company applicant) {
		this.applicant = applicant;
	}

	public String getReImbursement() {
		return reImbursement;
	}

	public void setReImbursement(String reImbursement) {
		this.reImbursement = reImbursement;
	}

	public Item getDayType() {
		return dayType;
	}

	public void setDayType(Item dayType) {
		this.dayType = dayType;
	}

	public Item getHolidayType() {
		return holidayType;
	}

	public void setHolidayType(Item holidayType) {
		this.holidayType = holidayType;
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

	public Company getConfirmingBank() {
		return confirmingBank;
	}

	public void setConfirmingBank(Company confirmingBank) {
		this.confirmingBank = confirmingBank;
	}

	public Company getAdvisingBank() {
		return advisingBank;
	}

	public void setAdvisingBank(Company advisingBank) {
		this.advisingBank = advisingBank;
	}

	public Company getReimbursingBank() {
		return reimbursingBank;
	}

	public void setReimbursingBank(Company reimbursingBank) {
		this.reimbursingBank = reimbursingBank;
	}

	public Company getNegotiatingBank() {
		return negotiatingBank;
	}

	public void setNegotiatingBank(Company negotiatingBank) {
		this.negotiatingBank = negotiatingBank;
	}

	public Item getAvailableBy() {
		return availableBy;
	}

	public void setAvailableBy(Item availableBy) {
		this.availableBy = availableBy;
	}

	public String getPaymentAssured() {
		return paymentAssured;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public void setPaymentAssured(String paymentAssured) {
		this.paymentAssured = paymentAssured;
	}

	public Place getPlaceOfExpiry() {
		return placeOfExpiry;
	}

	public void setPlaceOfExpiry(Place placeOfExpiry) {
		this.placeOfExpiry = placeOfExpiry;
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

	public Item getPresentationBasis() {
		return presentationBasis;
	}

	public void setPresentationBasis(Item presentationBasis) {
		this.presentationBasis = presentationBasis;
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

	public BankAccount getChargesAccount() {
		return chargesAccount;
	}

	public void setChargesAccount(BankAccount chargesAccount) {
		this.chargesAccount = chargesAccount;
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

	public Date getRequestDate() {
		return requestDate;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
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

	public Date getDocReciveDate() {
		return docReciveDate;
	}

	public void setDocReciveDate(Date docReciveDate) {
		this.docReciveDate = docReciveDate;
	}

	public Date getActualLCExpiryDate() {
		return actualLCExpiryDate;
	}

	public void setActualLCExpiryDate(Date actualLCExpiryDate) {
		this.actualLCExpiryDate = actualLCExpiryDate;
	}

	public Item getSettlementTimes() {
		return settlementTimes;
	}

	public void setSettlementTimes(Item settlementTimes) {
		this.settlementTimes = settlementTimes;
	}

	public Item getAvailableByBank() {
		return availableByBank;
	}

	public void setAvailableByBank(Item availableByBank) {
		this.availableByBank = availableByBank;
	}
	
	

	public String getDhlNo() {
		return dhlNo;
	}

	public void setDhlNo(String dhlNo) {
		this.dhlNo = dhlNo;
	}

	public String getPresentationStage() {
		return presentationStage;
	}

	public void setPresentationStage(String presentationStage) {
		this.presentationStage = presentationStage;
	}

	public String getPresentationComment() {
		return presentationComment;
	}

	public void setPresentationComment(String presentationComment) {
		this.presentationComment = presentationComment;
	}

	public Date getPresentationDate() {
		return presentationDate;
	}

	public void setPresentationDate(Date presentationDate) {
		this.presentationDate = presentationDate;
	}

	
	
	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	
	
	public BigDecimal getBtbAmount() {
		return btbAmount;
	}

	public void setBtbAmount(BigDecimal btbAmount) {
		this.btbAmount = btbAmount;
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
		Letterofcredit other = (Letterofcredit) obj;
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
		Letterofcredit other = (Letterofcredit) obj;
		if (advisingBank == null) {
			if (other.advisingBank != null)
				return false;
		} else if (!advisingBank.equals(other.advisingBank))
			return false;
		if (annualInterestRate == null) {
			if (other.annualInterestRate != null)
				return false;
		} else if (!annualInterestRate.equals(other.annualInterestRate))
			return false;
		if (applicant == null) {
			if (other.applicant != null)
				return false;
		} else if (!applicant.equals(other.applicant))
			return false;
		if (applicationRule == null) {
			if (other.applicationRule != null)
				return false;
		} else if (!applicationRule.equals(other.applicationRule))
			return false;
		if (availableBy == null) {
			if (other.availableBy != null)
				return false;
		} else if (!availableBy.equals(other.availableBy))
			return false;
		if (backToBack == null) {
			if (other.backToBack != null)
				return false;
		} else if (!backToBack.equals(other.backToBack))
			return false;
		if (chargesAccount == null) {
			if (other.chargesAccount != null)
				return false;
		} else if (!chargesAccount.equals(other.chargesAccount))
			return false;
		if (confirmingBank == null) {
			if (other.confirmingBank != null)
				return false;
		} else if (!confirmingBank.equals(other.confirmingBank))
			return false;
		if (counterparty == null) {
			if (other.counterparty != null)
				return false;
		} else if (!counterparty.equals(other.counterparty))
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
		if (dayType == null) {
			if (other.dayType != null)
				return false;
		} else if (!dayType.equals(other.dayType))
			return false;
		if (docCredit == null) {
			if (other.docCredit != null)
				return false;
		} else if (!docCredit.equals(other.docCredit))
			return false;
		if (docPresentationDays == null) {
			if (other.docPresentationDays != null)
				return false;
		} else if (!docPresentationDays.equals(other.docPresentationDays))
			return false;
		if (docReciveDate == null) {
			if (other.docReciveDate != null)
				return false;
		} else if (!docReciveDate.equals(other.docReciveDate))
			return false;
		if (dueDate == null) {
			if (other.dueDate != null)
				return false;
		} else if (!dueDate.equals(other.dueDate))
			return false;
		if (effectiveDate == null) {
			if (other.effectiveDate != null)
				return false;
		} else if (!effectiveDate.equals(other.effectiveDate))
			return false;
		if (expiryDate == null) {
			if (other.expiryDate != null)
				return false;
		} else if (!expiryDate.equals(other.expiryDate))
			return false;
		if (expiryDateDesc == null) {
			if (other.expiryDateDesc != null)
				return false;
		} else if (!expiryDateDesc.equals(other.expiryDateDesc))
			return false;
		if (externalRef == null) {
			if (other.externalRef != null)
				return false;
		} else if (!externalRef.equals(other.externalRef))
			return false;
		if (formOfCredit == null) {
			if (other.formOfCredit != null)
				return false;
		} else if (!formOfCredit.equals(other.formOfCredit))
			return false;
		if (holidayType == null) {
			if (other.holidayType != null)
				return false;
		} else if (!holidayType.equals(other.holidayType))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (imported == null) {
			if (other.imported != null)
				return false;
		} else if (!imported.equals(other.imported))
			return false;
		if (issueBank == null) {
			if (other.issueBank != null)
				return false;
		} else if (!issueBank.equals(other.issueBank))
			return false;
		if (latestOpenDate == null) {
			if (other.latestOpenDate != null)
				return false;
		} else if (!latestOpenDate.equals(other.latestOpenDate))
			return false;
		if (latestShipmentDate == null) {
			if (other.latestShipmentDate != null)
				return false;
		} else if (!latestShipmentDate.equals(other.latestShipmentDate))
			return false;
		if (lcAmount == null) {
			if (other.lcAmount != null)
				return false;
		} else if (!lcAmount.equals(other.lcAmount))
			return false;
		if (lcAmountCalculation == null) {
			if (other.lcAmountCalculation != null)
				return false;
		} else if (!lcAmountCalculation.equals(other.lcAmountCalculation))
			return false;
		if (lcCurrency == null) {
			if (other.lcCurrency != null)
				return false;
		} else if (!lcCurrency.equals(other.lcCurrency))
			return false;
		if (availableByBank == null) {
			if (other.availableByBank != null)
				return false;
		} else if (!availableByBank.equals(other.availableByBank))
			return false;

		if (lcDate == null) {
			if (other.lcDate != null)
				return false;
		} else if (!lcDate.equals(other.lcDate))
			return false;
		if (lcReference == null) {
			if (other.lcReference != null)
				return false;
		} else if (!lcReference.equals(other.lcReference))
			return false;
		if (lcShortDesc == null) {
			if (other.lcShortDesc != null)
				return false;
		} else if (!lcShortDesc.equals(other.lcShortDesc))
			return false;
		if (lcType == null) {
			if (other.lcType != null)
				return false;
		} else if (!lcType.equals(other.lcType))
			return false;
		if (legalEntity == null) {
			if (other.legalEntity != null)
				return false;
		} else if (!legalEntity.equals(other.legalEntity))
			return false;
		if (negativeTolerance == null) {
			if (other.negativeTolerance != null)
				return false;
		} else if (!negativeTolerance.equals(other.negativeTolerance))
			return false;
		if (negotiatingBank == null) {
			if (other.negotiatingBank != null)
				return false;
		} else if (!negotiatingBank.equals(other.negotiatingBank))
			return false;
		if (partialShipmentAllowed == null) {
			if (other.partialShipmentAllowed != null)
				return false;
		} else if (!partialShipmentAllowed.equals(other.partialShipmentAllowed))
			return false;
		if (paymentAssured == null) {
			if (other.paymentAssured != null)
				return false;
		} else if (!paymentAssured.equals(other.paymentAssured))
			return false;
		if (placeOfExpiry == null) {
			if (other.placeOfExpiry != null)
				return false;
		} else if (!placeOfExpiry.equals(other.placeOfExpiry))
			return false;
		if (positiveTolerance == null) {
			if (other.positiveTolerance != null)
				return false;
		} else if (!positiveTolerance.equals(other.positiveTolerance))
			return false;
		if (presentation == null) {
			if (other.presentation != null)
				return false;
		} else if (!presentation.equals(other.presentation))
			return false;
		if (presentationBasis == null) {
			if (other.presentationBasis != null)
				return false;
		} else if (!presentationBasis.equals(other.presentationBasis))
			return false;
		if (reImbursement == null) {
			if (other.reImbursement != null)
				return false;
		} else if (!reImbursement.equals(other.reImbursement))
			return false;
		if (redClause == null) {
			if (other.redClause != null)
				return false;
		} else if (!redClause.equals(other.redClause))
			return false;
		if (redClauseAmount == null) {
			if (other.redClauseAmount != null)
				return false;
		} else if (!redClauseAmount.equals(other.redClauseAmount))
			return false;
		if (reimbursingBank == null) {
			if (other.reimbursingBank != null)
				return false;
		} else if (!reimbursingBank.equals(other.reimbursingBank))
			return false;
		if (requestDate == null) {
			if (other.requestDate != null)
				return false;
		} else if (!requestDate.equals(other.requestDate))
			return false;
		if (revolvingLC == null) {
			if (other.revolvingLC != null)
				return false;
		} else if (!revolvingLC.equals(other.revolvingLC))
			return false;
		if (sightUsance == null) {
			if (other.sightUsance != null)
				return false;
		} else if (!sightUsance.equals(other.sightUsance))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (tag == null) {
			if (other.tag != null)
				return false;
		} else if (!tag.equals(other.tag))
			return false;
		if (transhipmentAllowed == null) {
			if (other.transhipmentAllowed != null)
				return false;
		} else if (!transhipmentAllowed.equals(other.transhipmentAllowed))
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
		if (usanceDays == null) {
			if (other.usanceDays != null)
				return false;
		} else if (!usanceDays.equals(other.usanceDays))
			return false;
		if (actualLCExpiryDate == null) {
			if (other.actualLCExpiryDate != null)
				return false;
		} else if (!actualLCExpiryDate.equals(other.actualLCExpiryDate))
			return false;
		if (editTimes == null) {
			if (other.editTimes != null)
				return false;
		} else if (!editTimes.equals(other.editTimes))
			return false;
		if (settlementTimes == null) {
			if (other.settlementTimes != null)
				return false;
		} else if (!settlementTimes.equals(other.settlementTimes))
			return false;
		if (comments == null) {
			if (other.comments != null)
				return false;
		} else if (!comments.equals(other.comments))
			return false;
		return true;
	}

	public void paste(Object obj) {
		// TODO Auto-generated method stub
		LetterofcreditHist lc = (LetterofcreditHist) obj;
		this.id = lc.getLc().getId();
		this.counterparty = lc.getCounterparty();
		this.effectiveDate = lc.getEffectiveDate();
		this.expiryDate = lc.getExpiryDate();
		this.requestDate = lc.getRequestDate();
		this.issueBank = lc.getIssueBank();
		this.lcAmount = lc.getLcAmount();
		this.lcCurrency = lc.getLcCurrency();
		this.lcDate = lc.getLcDate();
		this.lcReference = lc.getLcReference();
		this.lcShortDesc = lc.getLcShortDesc();
		this.lcType = lc.getLcType();
		this.status = lc.getStatus();
		this.legalEntity = lc.getLegalEntity();
		this.tag = lc.getTag();
		this.docCredit = lc.getDocCredit();
		this.sightUsance = lc.getSightUsance();
		this.backToBack = lc.getBackToBack();
		this.redClause = lc.getRedClause();
		this.imported = lc.getImported();
		this.formOfCredit = lc.getFormOfCredit();
		this.applicationRule = lc.getApplicationRule();
		this.applicant = lc.getApplicant();
		this.reImbursement = lc.getReImbursement();
		this.dayType = lc.getDayType();
		this.holidayType = lc.getHolidayType();
		this.revolvingLC = lc.getRevolvingLC();
		this.externalRef = lc.getExternalRef();
		this.confirmingBank = lc.getConfirmingBank();
		this.advisingBank = lc.getAdvisingBank();
		this.reimbursingBank = lc.getReimbursingBank();
		this.negotiatingBank = lc.getNegotiatingBank();
		this.availableBy = lc.getAvailableBy();
		this.paymentAssured = lc.getPaymentAssured();
		this.usanceDays = lc.getUsanceDays();
		this.redClauseAmount = lc.getRedClauseAmount();
		this.positiveTolerance = lc.getPositiveTolerance();
		this.negativeTolerance = lc.getNegativeTolerance();
		this.docPresentationDays = lc.getDocPresentationDays();
		this.presentation = lc.getPresentation();
		this.presentationBasis = lc.getPresentationBasis();
		this.partialShipmentAllowed = lc.getPartialShipmentAllowed();
		this.transhipmentAllowed = lc.getTranshipmentAllowed();
		this.chargesAccount = lc.getChargesAccount();
		this.createBy = lc.getCreateBy();
		this.createTime = lc.getCreateTime();
		this.updateBy = lc.getUpdateBy();
		this.updateTime = lc.getUpdateTime();
		this.lcAmountCalculation = lc.getLcAmountCalculation();
		this.annualInterestRate = lc.getAnnualInterestRate();
		this.placeOfExpiry = lc.getPlaceOfExpiry();
		this.latestShipmentDate = lc.getLatestShipmentDate();
		this.latestOpenDate = lc.getLatestOpenDate();
		this.expiryDateDesc = lc.getExpiryDateDesc();
		this.dueDate = lc.getDueDate();
		this.docReciveDate = lc.getDocReciveDate();
		this.actualLCExpiryDate = lc.getActualLCExpiryDate();
		this.availableByBank = lc.getAvailableByBank();
		this.editTimes = lc.getEditTimes();
		this.settlementTimes = lc.getSettlementTimes();
	}
}