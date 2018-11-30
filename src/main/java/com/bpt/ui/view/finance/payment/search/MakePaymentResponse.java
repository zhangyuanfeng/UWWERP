package com.bpt.ui.view.finance.payment.search;

import java.math.BigDecimal;
import java.util.Date;

public class MakePaymentResponse {

	//付款号
	private String paymentRef;

	//发票号
	private String invoiceRef;

	//结算单位
	private String counterParty;

	//付款方式
	private String paymentTerm;

	//付款方式
	private String MT;

	//金额
	private BigDecimal amount;

	//币种
	private String currency;

	//付款状态
	private String paymentStatus;

	//付款角色
	private String paymentRole;

	//创建者
	private String createBy;

	//付款截止日期
	private Date paymentDueDate;

	// 收款日期
	private Date paymentDate;

	//创建日期
	private Date createDate;

	//详情
	private String detail;
	
	//ID
	private Integer paymentId;

	public String getPaymentRef() {
		return paymentRef;
	}

	public void setPaymentRef(String paymentRef) {
		this.paymentRef = paymentRef;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public String getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(String counterParty) {
		this.counterParty = counterParty;
	}

	public String getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(String paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public String getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(String paymentRole) {
		this.paymentRole = paymentRole;
	}

	public String getCreateBy() {
		return createBy;
	}

	public void setCreateBy(String createBy) {
		this.createBy = createBy;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public String getMT() {
		return MT;
	}

	public void setMT(String mT) {
		MT = mT;
	}

	public Integer getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(Integer paymentId) {
		this.paymentId = paymentId;
	}

	
}
