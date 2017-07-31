package com.bpt.ui.view.physical.Contract.confirmpayment.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class ConfirmPaymentRequest {

	// 付款号
	private String paymentRef;

	// 合同方
	private Company counterParty;

	// 支付条件
	private Item paymentTerm;

	// 金额
	private BigDecimal amount;

	// 币种
	private Item currency;

	// 付款角色
	private Item paymentRole;

	// 银行
	private Company bank;

	// 账号
	private BankAccount accountNo;

	// 资源号
	private Contractresource resourceRef;

	// 付款日期
	private Date paymentDate;

	// 创建时间
	private Date creatDate;

	// 创建人
	private User creatBy;
	
	private Item invoiceType;

	public String getPaymentRef() {
		return paymentRef;
	}

	public void setPaymentRef(String paymentRef) {
		this.paymentRef = paymentRef;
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

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}

	public Company getBank() {
		return bank;
	}

	public void setBank(Company bank) {
		this.bank = bank;
	}

	public BankAccount getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(BankAccount accountNo) {
		this.accountNo = accountNo;
	}
	
	public Contractresource getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(Contractresource resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Date getCreatDate() {
		return creatDate;
	}

	public void setCreatDate(Date creatDate) {
		this.creatDate = creatDate;
	}

	public User getCreatBy() {
		return creatBy;
	}

	public void setCreatBy(User creatBy) {
		this.creatBy = creatBy;
	}

	public Item getInvoiceType() {
		return invoiceType;
	}

	public void setInvoiceType(Item invoiceType) {
		this.invoiceType = invoiceType;
	}

}
