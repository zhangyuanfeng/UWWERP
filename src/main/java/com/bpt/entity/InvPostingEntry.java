package com.bpt.entity;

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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
@Entity(name = "inv_posting_entry")
public class InvPostingEntry extends FinIntegrationBase {
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="id")
	private Integer id;
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "log_id")
	private FinPostingLog log;
	@Column(name = "doc_type")
	private String docType ;
	@Temporal(TemporalType.DATE)
	@Column(name = "inv_date")
	private Date invDate;
	@Column(name = "inv_no")
	private String invNo;
	@Column(name = "resource_no")
	private String resourceNo;
	@Column(name = "role_id")
	private Integer roleId;
	
	@Transient
	private Integer companyId;
	
	@Column(name = "customer_code")
	private String customerCode;
	@Column(name = "vendor_code")
	private String vendorCode;
	
	@Column(name = "inv_type")
	private String invType;
	@Column(name = "vessel")
	private String vessel;
	
	@Column(name = "description")
	private String description;
	@Column(name = "ccy")
	private String ccy;
	@Column(name = "exchange_rate")
	private BigDecimal xRate = new BigDecimal(1.0000);
	@Column (name = "original_amt")
	private BigDecimal originalAMT =  new BigDecimal(0.00);
	@Column(name = "original_tax_amt")
	private BigDecimal originalTaxAMT =  new BigDecimal(0.00);
	@Column(name = "original_amt_ex_tax")
	private BigDecimal originalAMTExTax =  new BigDecimal(0.00);
	@Column(name = "local_amt")
	private BigDecimal localAMT =  new BigDecimal(0.00);
	@Column(name = "local_tax_amt")
	private BigDecimal localTaxAMT =  new BigDecimal(0.00);
	@Column(name = "local_amt_ex_tax")
	private BigDecimal localAMTExTax =  new BigDecimal(0.00);
	@Column(name = "bl_quantity")
	private BigDecimal blQuantity =  new BigDecimal(0.00);
	@Column(name = "arap_account")
	private String arapAccount;
	@Column(name = "tax_account")
	private String taxAccount ;
	@Column(name = "opposite_account")
	private String oppositeAccount;
	@Column(name = "phase")
	private Integer phase ;
	@Column(name = "ex_inv_no")
	private String exInvNo;
	@Column(name = "ex_inv_amt")
	private String exInvAmt;
	@Column(name = "action")
	private String action;
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "post_time")
	private Date postTime;
	@Column(name = "post_flag")
	private Integer postFlag;
	
	public InvPostingEntry(){
		
	}
	//generate class instance without description, arap account and phase. These 3 fields will be filled later
	public InvPostingEntry(String docType,
			Date invDate,
			String invNo,
			String resourceNo,
			Integer roleId,
			Integer companyId,
			String customerCode,
			String vendorCode,
			String invType,
			String vessel,
			String description,
			String ccy,
			BigDecimal xRate ,
			BigDecimal originalAMT ,
			BigDecimal originalTaxAMT ,
			BigDecimal originalAMTExTax ,
			BigDecimal localAMT ,
			BigDecimal localTaxAMT ,
			BigDecimal localAMTExTax ,
			BigDecimal blQuantity ,
			String arapaccount,
			String taxAccount ,
			String oppositeAccount,
			Integer phase,
			String exInvNo,
			String exInvAmt,
			String action
			){
		setDocType(docType);
		setInvDate(invDate);
		setInvNo(invNo);
		setResourceNo(resourceNo);
		setRoleId(roleId);
		setCompanyId(companyId);
		setCustomerCode(customerCode);
		setVendorCode(vendorCode);
		setInvType(invType);
		setVessel(vessel);
		setCcy(ccy);
		setXRate(xRate);
		setOriginalAMT(originalAMT);
		setOriginalTaxAMT(originalTaxAMT);
		setOriginalAMTExTax(originalAMTExTax);
		setLocalAMT(localAMT);
		setLocalTaxAMT(localTaxAMT);
		setLocalAMTExTax(localAMTExTax);
		setBlQuantity(blQuantity);
		setTaxAccount(taxAccount);
		setOppositeAccount(oppositeAccount);
		setExInvNo(exInvNo);
		setExInvAmt(exInvAmt);
		setAction(action);
		
		//set values for description , arap account  and phase
		//setDescription(FinIntegrationUtil.getDescription(docType, invType, vessel));
	}
	
	public String getDocType() {
		return docType;
	}
	public void setDocType(String docType) {
		this.docType = docType;
	}
	public Date getInvDate() {
		return invDate;
	}
	public void setInvDate(Date invDate) {
		this.invDate = invDate;
	}
	public String getInvNo() {
		return invNo;
	}
	public void setInvNo(String invNo) {
		this.invNo = invNo;
	}
	public String getResourceNo() {
		return resourceNo;
	}
	public void setResourceNo(String resourceNo) {
		this.resourceNo = resourceNo;
	}
	public String getCustomerCode() {
		return customerCode;
	}
	public void setCustomerCode(String customerCode) {
		this.customerCode = customerCode;
	}
	public String getVendorCode() {
		return vendorCode;
	}
	public void setVendorCode(String vendorCode) {
		this.vendorCode = vendorCode;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getCcy() {
		return ccy;
	}
	public void setCcy(String ccy) {
		this.ccy = ccy;
	}
	public BigDecimal getXRate() {
		return xRate;
	}
	public void setXRate(BigDecimal xRate) {
		this.xRate = xRate;
	}
	public BigDecimal getOriginalAMT() {
		return originalAMT;
	}
	public void setOriginalAMT(BigDecimal originalAMT) {
		this.originalAMT = originalAMT;
	}
	public BigDecimal getOriginalTaxAMT() {
		return originalTaxAMT;
	}
	public void setOriginalTaxAMT(BigDecimal originalTaxAMT) {
		this.originalTaxAMT = originalTaxAMT;
	}
	public BigDecimal getOriginalAMTExTax() {
		return originalAMTExTax;
	}
	public void setOriginalAMTExTax(BigDecimal originalAMTExTax) {
		this.originalAMTExTax = originalAMTExTax;
	}
	public BigDecimal getLocalAMT() {
		return localAMT;
	}
	public void setLocalAMT(BigDecimal localAMT) {
		this.localAMT = localAMT;
	}
	public BigDecimal getLocalTaxAMT() {
		return localTaxAMT;
	}
	public void setLocalTaxAMT(BigDecimal localTaxAMT) {
		this.localTaxAMT = localTaxAMT;
	}
	public BigDecimal getLocalAMTExTax() {
		return localAMTExTax;
	}
	public void setLocalAMTExTax(BigDecimal localAMTExTax) {
		this.localAMTExTax = localAMTExTax;
	}
	public BigDecimal getBlQuantity() {
		return blQuantity;
	}
	public void setBlQuantity(BigDecimal blQuantity) {
		this.blQuantity = blQuantity;
	}
	public String getArapAccount() {
		return arapAccount;
	}
	public void setArapAccount(String arapAccount) {
		this.arapAccount = arapAccount;
	}
	public String getTaxAccount() {
		return taxAccount;
	}
	public void setTaxAccount(String taxAccount) {
		this.taxAccount = taxAccount;
	}
	public String getOppositeAccount() {
		return oppositeAccount;
	}
	public void setOppositeAccount(String oppositeAccount) {
		this.oppositeAccount = oppositeAccount;
	}
	public Integer getPhase() {
		return phase;
	}
	public void setPhase(Integer phase) {
		this.phase = phase;
	}
	public String getExInvNo() {
		return exInvNo;
	}
	public void setExInvNo(String exInvNo) {
		this.exInvNo = exInvNo;
	}
	public String getExInvAmt() {
		return exInvAmt;
	}
	public void setExInvAmt(String exInvAmt) {
		this.exInvAmt = exInvAmt;
	}
	public String getAction() {
		return action;
	}
	public void setAction(String action) {
		this.action = action;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Date getPostTime() {
		return postTime;
	}

	public void setPostTime(Date postTime) {
		this.postTime = postTime;
	}

	public Integer getPostFlag() {
		return postFlag;
	}

	public void setPostFlag(Integer postFlag) {
		this.postFlag = postFlag;
	}

	public String getInvType() {
		return invType;
	}

	public void setInvType(String invType) {
		this.invType = invType;
	}

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}
	public Integer getCompanyId() {
		return companyId;
	}
	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}
	public FinPostingLog getLog() {
		return log;
	}
	public void setLog(FinPostingLog log) {
		this.log = log;
	}
	
}
