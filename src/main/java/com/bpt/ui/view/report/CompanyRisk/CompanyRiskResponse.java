package com.bpt.ui.view.report.CompanyRisk;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class CompanyRiskResponse {
	
	private Integer contractId;
	
	private String resourceRef;
	
	private String profitCenter;
	
	private String regards;
	
	private String ship;
	
	private String role;
	
	private String offerParty;
	
	private Date offerDate;
	
	private String company;
	
	private String paymentMode;
	
	private Date ttDueDate;
	
	private BigDecimal paydiff;
	
	private Date signDueDate;
	
	private Date signDate;
	
	private String lcParty;
	
	private Date lcDueDate;
	
	private Date lcIssueDate;
	
	private String paymentParty ;
	
	private String remain;
	
	private String invoiceStatus;
	
	private Date paydate;
	
	private String obl;
	
	private Date paymentDueDate;

	private Date laycanFromDate;
	
	private String paymentDue;
	
	private BigDecimal lcdiff;
	
	private BigDecimal signdiff;
	
	private String invoiceRef;
	
	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getRegards() {
		return regards;
	}

	public void setRegards(String regards) {
		this.regards = regards;
	}

	public String getShip() {
		return ship;
	}

	public void setShip(String ship) {
		this.ship = ship;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getOfferParty() {
		return offerParty;
	}

	public void setOfferParty(String offerParty) {
		this.offerParty = offerParty;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}
	
	public String getPaymentMode() {
		return paymentMode;
	}

	public void setPaymentMode(String paymentMode) {
		this.paymentMode = paymentMode;
	}

	public Date getTtDueDate() {
		return ttDueDate;
	}

	public void setTtDueDate(Date ttDueDate) {
		this.ttDueDate = ttDueDate;
	}

	public BigDecimal getPaydiff() {
		if(paymentDueDate!=null&&paydate!=null){
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				Date paymentDueDates = paymentDueDate;
				Date paymentDate = paydate;
				long diff = paymentDate.getTime() - paymentDueDates.getTime();
				return new BigDecimal((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));

		}else{
			return null;
		}
	}

	public void setPaydiff(BigDecimal paydiff) {
		this.paydiff = paydiff;
	}

	public Date getSignDueDate() {
		return signDueDate;
	}

	public void setSignDueDate(Date signDueDate) {
		this.signDueDate = signDueDate;
	}

	public Date getSignDate() {
		return signDate;
	}

	public void setSignDate(Date signDate) {
		this.signDate = signDate;
	}

	public String getLcParty() {
		return lcParty;
	}

	public void setLcParty(String lcParty) {
		this.lcParty = lcParty;
	}

	public void setLcDueDate(Date lcDueDate) {
		this.lcDueDate = lcDueDate;
	}

	public Date getLcIssueDate() {
		return lcIssueDate;
	}

	public void setLcIssueDate(Date lcIssueDate) {
		this.lcIssueDate = lcIssueDate;
	}

	public String getPaymentParty() {
		return paymentParty;
	}

	public void setPaymentParty(String paymentParty) {
		this.paymentParty = paymentParty;
	}

	public String getRemain() {
		return remain;
	}

	public void setRemain(String remain) {
		this.remain = remain;
	}

	public String getInvoiceStatus() {
		return invoiceStatus;
	}

	public void setInvoiceStatus(String invoiceStatus) {
		this.invoiceStatus = invoiceStatus;
	}

	public Date getPaydate() {
		return paydate;
	}

	public void setPaydate(Date paydate) {
		this.paydate = paydate;
	}

	public String getObl() {
		return obl;
	}

	public void setObl(String obl) {
		this.obl = obl;
	}

	public Date getLaycanFromDate() {
		return laycanFromDate;
	}

	public void setLaycanFromDate(Date laycanFromDate) {
		this.laycanFromDate = laycanFromDate;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}
	
	
	public String getPaymentDue() {
		return paymentDue;
	}

	public void setPaymentDue(String paymentDue) {
		this.paymentDue = paymentDue;
	}

	public BigDecimal getLcdiff() {
		if(lcDueDate!=null&&lcIssueDate!=null){
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				Date lcDueIssueDate = lcDueDate;
				long diff = lcIssueDate.getTime() - lcDueIssueDate.getTime();
				return new BigDecimal((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));

		}else{
			return null;
		}
	}

	public void setLcdiff(BigDecimal lcdiff) {
		this.lcdiff = lcdiff;
	}

	public Date getLcDueDate() {
		return lcDueDate;
	}


	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public BigDecimal getSigndiff() {
		if(signDueDate!=null&&signDate!=null){
			long diff = signDate.getTime() - signDueDate.getTime();
			return new BigDecimal((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));
		}else{
			return null;
		}
	}

	public void setSigndiff(BigDecimal signdiff) {
		this.signdiff = signdiff;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}
	
	
	
	
}
