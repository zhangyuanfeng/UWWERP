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
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.entity.Item;

/**
 * The persistent class for the letterofcredit database table.
 *
 */
@Entity
@Table(name = "letterofcredit_history")
@NamedQuery(name = "LetterofcreditHistory.findAll", query = "SELECT l FROM LetterofcreditHistory l")
public class LetterofcreditHist implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "lc_id")
	private Letterofcredit lc;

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

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "available_by_bank")
	private Item availableByBank;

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

	@Column(name = "version")
	private Integer version;

	@Column(name = "due_date")
	private Date dueDate;

	@Column(name = "doc_recive_date")
	private Date docReciveDate;

	@Column(name = "actual_lc_expiry_date")
	private Date actualLCExpiryDate;

	@Column(name = "edit_times")
	private Integer editTimes;

	@Column(name = "amend_no")
	private String amendNo;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "settlement_times")
	private Item settlementTimes;
	
	@Column(name = "amend_memo")
	private String amendMemo;
	
	@Column(name = "comments")
	private String comments;

	public String getAmendMemo() {
		return amendMemo;
	}

	public void setAmendMemo(String amendMemo) {
		this.amendMemo = amendMemo;
	}

	public Item getSettlementTimes() {
		return settlementTimes;
	}

	public void setSettlementTimes(Item settlementTimes) {
		this.settlementTimes = settlementTimes;
	}

	public String getAmendNo() {
		return amendNo;
	}

	public void setAmendNo(String amendNo) {
		this.amendNo = amendNo;
	}

	public Integer getEditTimes() {
		return editTimes;
	}

	public void setEditTimes(Integer editTimes) {
		this.editTimes = editTimes;
	}

	public LetterofcreditHist() {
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

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Item getAvailableByBank() {
		return availableByBank;
	}

	public void setAvailableByBank(Item availableByBank) {
		this.availableByBank = availableByBank;
	}

	public Letterofcredit getLc() {
		return lc;
	}

	public void setLc(Letterofcredit lc) {
		this.lc = lc;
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


	public void paste(Object obj) {
		// TODO Auto-generated method stub
		Letterofcredit lc = (Letterofcredit) obj;
		this.lc = lc;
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
		this.comments = lc.getComments();
	}
}