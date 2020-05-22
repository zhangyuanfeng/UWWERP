package com.bpt.ui.view.physical.insurance.requestrespond;

import java.math.BigDecimal;
import java.util.Date;

public class InsuranceRespond {

	//保险id
	private Integer insuranceId;
	//资源id
	private Integer resourceId;
	//资源号
	private String resource;
	//hetong号
	private String resourceRef;
	//预报状态
	private String preInsurance;
    //保险范围
	private String insuranceOver;
	//业务经办人
	private String userName;
	//船名
	private String shipName;
	//贸易术语
	private String traderTerms;
	//贸易术语
	private String sellTerms;
	//客户
	private String counteryParty;
	//出保单日期
	private Date issueDate;
	//保单号
	private String insuranceRef;
	//保险费率
	private BigDecimal insuranceRatio;
	//保费
	private BigDecimal insuranceFee;
	//现金额
	private BigDecimal amount;
	//付款日
	private Date payDate;
	//赔付记录
	private String compensateRecord;
	//发票号
	private String invoiceRef;
	//合同号
	private String contractRef;
	
	private String status;
	
	//查询出保单日(from..to..)
	private Date issueDateFrom;
	private Date issueDateTo;
	
	//查询付款日(from..to..)
	private Date payDateFrom;
	private Date paydateTo;
	
	private Integer companyTeamId;
	
	private Integer currentUserId;

	public Integer getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(Integer currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}
	
	public Integer getInsuranceId() {
		return insuranceId;
	}
	
	public void setInsuranceId(Integer insuranceId) {
		this.insuranceId = insuranceId;
	}
	public Integer getResourceId() {
		return resourceId;
	}
	public void setResourceId(Integer resourceId) {
		this.resourceId = resourceId;
	}
	public String getResourceRef() {
		return resourceRef;
	}
	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}
	public String getPreInsurance() {
		return preInsurance;
	}
	public void setPreInsurance(String preInsurance) {
		this.preInsurance = preInsurance;
	}
	public String getInsuranceOver() {
		return insuranceOver;
	}
	public void setInsuranceOver(String insuranceOver) {
		this.insuranceOver = insuranceOver;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getShipName() {
		return shipName;
	}
	public void setShipName(String shipName) {
		this.shipName = shipName;
	}
	public String getTraderTerms() {
		return traderTerms;
	}
	public void setTraderTerms(String traderTerms) {
		this.traderTerms = traderTerms;
	}
	public String getCounteryParty() {
		return counteryParty;
	}
	public void setCounteryParty(String counteryParty) {
		this.counteryParty = counteryParty;
	}
	public Date getIssueDate() {
		return issueDate;
	}
	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}
	public String getInsuranceRef() {
		return insuranceRef;
	}
	public void setInsuranceRef(String insuranceRef) {
		this.insuranceRef = insuranceRef;
	}
	public BigDecimal getInsuranceRatio() {
		return insuranceRatio;
	}
	public void setInsuranceRatio(BigDecimal insuranceRatio) {
		this.insuranceRatio = insuranceRatio;
	}
	public BigDecimal getInsuranceFee() {
		return insuranceFee;
	}
	public void setInsuranceFee(BigDecimal insuranceFee) {
		this.insuranceFee = insuranceFee;
	}
	public Date getPayDate() {
		return payDate;
	}
	public void setPayDate(Date payDate) {
		this.payDate = payDate;
	}
	public String getCompensateRecord() {
		return compensateRecord;
	}
	public void setCompensateRecord(String compensateRecord) {
		this.compensateRecord = compensateRecord;
	}
	public String getInvoiceRef() {
		return invoiceRef;
	}
	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}
	public Date getIssueDateFrom() {
		return issueDateFrom;
	}
	public void setIssueDateFrom(Date issueDateFrom) {
		this.issueDateFrom = issueDateFrom;
	}
	public Date getIssueDateTo() {
		return issueDateTo;
	}
	public void setIssueDateTo(Date issueDateTo) {
		this.issueDateTo = issueDateTo;
	}
	public Date getPayDateFrom() {
		return payDateFrom;
	}
	public void setPayDateFrom(Date payDateFrom) {
		this.payDateFrom = payDateFrom;
	}
	public Date getPaydateTo() {
		return paydateTo;
	}
	public void setPaydateTo(Date paydateTo) {
		this.paydateTo = paydateTo;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	
	public String getContractRef() {
		return contractRef;
	}
	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getResource() {
		return resource;
	}

	public void setResource(String resource) {
		this.resource = resource;
	}

	public String getSellTerms() {
		return sellTerms;
	}

	public void setSellTerms(String sellTerms) {
		this.sellTerms = sellTerms;
	}

	
}
