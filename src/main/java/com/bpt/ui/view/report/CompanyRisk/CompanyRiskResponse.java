package com.bpt.ui.view.report.CompanyRisk;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class CompanyRiskResponse {
	
	private Integer contractId;
	
	private String resourceRef;
	
	private String regards;
	
	private String ship;
	
	private String role;
	
	private String offerParty;
	
	private Date offerDate;
	
	private String company;
	
	private String paymentMode;
	
	private Date ttDueDate;
	
	private Integer paydiff;
	
	private Date signDueDate;
	
	private Date signDate;
	
	private String lcParty;
	
	private String lcDueDate;
	
	private Date lcIssueDate;
	
	private String paymentParty ;
	
	private String remain;
	
	private String invoiceStatus;
	
	private String paydate;
	
	private String obl;
	
	private String paymentDueDate;

	private Date laycanFromDate;
	
	private String paymentDue;
	
	private Integer lcdiff;
	
	private Integer signdiff;
	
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

	public Integer getPaydiff() {
		if(paymentDueDate!=null&&paydate!=null){
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date paymentDueDates = dateFormat.parse(paymentDueDate);
				Date paymentDate = dateFormat.parse(paydate);
				long diff = paymentDate.getTime() - paymentDueDates.getTime();
				return new Integer((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return null;
			}
		}else{
			return null;
		}
	}

	public void setPaydiff(Integer paydiff) {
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

	public void setLcDueDate(String lcDueDate) {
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

	public String getPaydate() {
		return paydate;
	}

	public void setPaydate(String paydate) {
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

	public String getPaymentDueDate() {
		return paymentDueDate;
	}
	
	
	public String getPaymentDue() {
		return paymentDue;
	}

	public void setPaymentDue(String paymentDue) {
		this.paymentDue = paymentDue;
	}

	public Integer getLcdiff() {
		if(lcDueDate!=null&&lcIssueDate!=null){
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date lcDueIssueDate = dateFormat.parse(lcDueDate);
				long diff = lcIssueDate.getTime() - lcDueIssueDate.getTime();
				return new Integer((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return null;
			}
		}else{
			return null;
		}
	}

	public void setLcdiff(Integer lcdiff) {
		this.lcdiff = lcdiff;
	}

	public String getLcDueDate() {
		if(lcDueDate!=null){
			return lcDueDate;
		}else{
			return "";
		}
	}


	public void setPaymentDueDate(String paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Integer getSigndiff() {
		if(signDueDate!=null&&signDate!=null){
			long diff = signDate.getTime() - signDueDate.getTime();
			return new Integer((int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS));
		}else{
			return null;
		}
	}

	public void setSigndiff(Integer signdiff) {
		this.signdiff = signdiff;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}
	
	
	
	
}
