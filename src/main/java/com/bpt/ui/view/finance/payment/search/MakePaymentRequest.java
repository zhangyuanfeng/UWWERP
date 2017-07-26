package com.bpt.ui.view.finance.payment.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class MakePaymentRequest {
	// 付款号
	private String paymentRef;

	// 发票号
	private String invoiceRef;

	// 结算单位
	private Company counterParty;

	// 付款方式
	private Item paymentTerm;

	// 金额
	private BigDecimal amount;

	// 币种
	private Item currency;

	// 状态
	private Item paymentStatus;

	private Item paymentRole;

	// 创建者
	private User createBy;

	// 付款截止日期
	private Date paymentDueDate;

	// 收款日期
	private Date paymentDate;

	// 创建日期
	private Date createDate;

	// 详情
	private String detail;

	// 录入人员
	private User inputUser;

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

	public Company getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(Company counterParty) {
		this.counterParty = counterParty;
	}

	public Item getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(Item paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
	}

	public Item getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(Item paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}
	
	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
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

	public User getInputUser() {
		return inputUser;
	}

	public void setInputUser(User inputUser) {
		this.inputUser = inputUser;
	}

}
