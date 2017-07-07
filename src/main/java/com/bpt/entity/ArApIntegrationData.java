package com.bpt.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
@Entity(name = "inv_posting_entry")
public class ArApIntegrationData extends FinIntegrationBase {
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO)
	@Column(name="id")
	private Integer id;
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
	private Double xRate = 1.0000;
	@Column (name = "original_amt")
	private Double originalAMT = 0.00;
	@Column(name = "original_tax_amt")
	private Double originalTaxAMT = 0.00;
	@Column(name = "original_amt_ex_tax")
	private Double originalAMTExTax = 0.00;
	@Column(name = "local_amt")
	private Double localAMT = 0.00;
	@Column(name = "local_tax_amt")
	private Double localTaxAMT = 0.00;
	@Column(name = "local_amt_ex_tax")
	private Double localAMTExTax = 0.00;
	@Column(name = "bl_quantity")
	private Double blQuantity = 0.00;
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
	private Double exInvAmt;
	@Column(name = "action")
	private String action;
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "post_time")
	private Date postTime;
	@Column(name = "post_flag")
	private Integer postFlag;
	
	public ArApIntegrationData(){
		
	}
	//generate class instance without description, arap account and phase. These 3 fields will be filled later
	public ArApIntegrationData(String docType,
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
			Double xRate ,
			Double originalAMT ,
			Double originalTaxAMT ,
			Double originalAMTExTax ,
			Double localAMT ,
			Double localTaxAMT ,
			Double localAMTExTax ,
			Double blQuantity ,
			String arapaccount,
			String taxAccount ,
			String oppositeAccount,
			Integer phase,
			String exInvNo,
			Double exInvAmt,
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
	public Double getXRate() {
		return xRate;
	}
	public void setXRate(Double xRate) {
		this.xRate = xRate;
	}
	public Double getOriginalAMT() {
		return originalAMT;
	}
	public void setOriginalAMT(Double originalAMT) {
		this.originalAMT = originalAMT;
	}
	public Double getOriginalTaxAMT() {
		return originalTaxAMT;
	}
	public void setOriginalTaxAMT(Double originalTaxAMT) {
		this.originalTaxAMT = originalTaxAMT;
	}
	public Double getOriginalAMTExTax() {
		return originalAMTExTax;
	}
	public void setOriginalAMTExTax(Double originalAMTExTax) {
		this.originalAMTExTax = originalAMTExTax;
	}
	public Double getLocalAMT() {
		return localAMT;
	}
	public void setLocalAMT(Double localAMT) {
		this.localAMT = localAMT;
	}
	public Double getLocalTaxAMT() {
		return localTaxAMT;
	}
	public void setLocalTaxAMT(Double localTaxAMT) {
		this.localTaxAMT = localTaxAMT;
	}
	public Double getLocalAMTExTax() {
		return localAMTExTax;
	}
	public void setLocalAMTExTax(Double localAMTExTax) {
		this.localAMTExTax = localAMTExTax;
	}
	public Double getBlQuantity() {
		return blQuantity;
	}
	public void setBlQuantity(Double blQuantity) {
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
	public Double getExInvAmt() {
		return exInvAmt;
	}
	public void setExInvAmt(Double exInvAmt) {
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
	
}
