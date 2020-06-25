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
@Entity(name = "payrec_posting_entry")
public class PayRecPostingEntry {//extends FinIntegrationBase {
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
	@Column(name = "payrec_date")
	private Date payRecDate;
	@Column(name = "payrec_no", unique = true)
	private String payRecNo;

	@Column(name = "resource_no")
	private String resourceNo;
	@Column(name = "role_id")
	private Integer roleId;

	//contract paymynet table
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
	private BigDecimal xRate = new BigDecimal("1.0000");
	@Column (name = "original_amt")
	private BigDecimal originalAMT = new BigDecimal("0.00");
	@Column(name = "local_amt")
	private BigDecimal localAMT = new BigDecimal("0.00");

	@Column(name = "account")
	private String account;
	@Column(name = "opposite_account")
	private String oppositeAccount;
	@Column(name = "action")
	private String action;
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "post_time")
	private Date postTime;
	@Column(name = "post_flag")
	private Integer postFlag;

	@Column(name = "invoice_no")
	private String invoiceNo;
	@Column(name = "quantity")
	private BigDecimal quantity;
	
	@Transient
	private BigDecimal ttAmount;
	
	@Transient
	private BigDecimal trAmount;
	
	@Transient
	private String ttAccount;
	
	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getInvoiceNo() {
		return invoiceNo;
	}

	public void setInvoiceNo(String invoiceNo) {
		this.invoiceNo = invoiceNo;
	}

	public String getDc() {
		return dc;
	}

	public void setDc(String dc) {
		this.dc = dc;
	}

	@Column(name = "dc")
	private String dc;
	
	
	public BigDecimal getTtAmount() {
		return ttAmount;
	}

	public void setTtAmount(BigDecimal ttAmount) {
		this.ttAmount = ttAmount;
	}

	public BigDecimal getTrAmount() {
		return trAmount;
	}

	public void setTrAmount(BigDecimal trAmount) {
		this.trAmount = trAmount;
	}

	public String getTtAccount() {
		return ttAccount;
	}

	public void setTtAccount(String ttAccount) {
		this.ttAccount = ttAccount;
	}

	public PayRecPostingEntry(){

	}

	public PayRecPostingEntry(FinPostingLog log, 
			String docType,
			Date payRecDate,
			String payRecNo,
			String ccy,
			BigDecimal xRate,
			BigDecimal originalAMT ,
			BigDecimal localAMT ,
			String action){
		setLogId(log);
		setDocType(docType);
		setPayRecDate(payRecDate);
		setPayRecNo(payRecNo);
		setCcy(ccy);
		setXRate(xRate);
		setOriginalAMT(originalAMT);
		setLocalAMT(localAMT);
		setAction(action);

	}
	//generate class instance without description, arap account and phase. These 3 fields will be filled later
	public PayRecPostingEntry(String docType,
			Date payRecDate,
			String payRecNo,
			String resourceNo,
			Integer roleId,
			String customerCode,
			String vendorCode,
			String invType,
			String vessel,
			String description,
			String ccy,
			BigDecimal xRate,
			BigDecimal originalAMT ,
			BigDecimal localAMT ,
			String account,
			String oppositeAccount,
			String action
			){
		setDocType(docType);
		setPayRecDate(payRecDate);
		setPayRecNo(payRecNo);
		setResourceNo(resourceNo);
		setRoleId(roleId);
		setCustomerCode(customerCode);
		setVendorCode(vendorCode);
		setInvType(invType);
		setVessel(vessel);
		setCcy(ccy);
		setXRate(xRate);
		setOriginalAMT(originalAMT);
		setLocalAMT(localAMT);
		setOppositeAccount(oppositeAccount);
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
	public Date getPayRecDate() {
		return payRecDate;
	}
	public void setPayRecDate(Date payRecDate) {
		this.payRecDate = payRecDate;
	}
	public String getPayRecNo() {
		return payRecNo;
	}
	public void setPayRecNo(String payRecNo) {
		this.payRecNo = payRecNo;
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
	public BigDecimal getLocalAMT() {
		return localAMT;
	}
	public void setLocalAMT(BigDecimal localAMT) {
		this.localAMT = localAMT;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	public String getOppositeAccount() {
		return oppositeAccount;
	}
	public void setOppositeAccount(String oppositeAccount) {
		this.oppositeAccount = oppositeAccount;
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

	public FinPostingLog getLog() {
		return log;
	}

	public void setLogId(FinPostingLog log) {
		this.log = log;
	}

}
