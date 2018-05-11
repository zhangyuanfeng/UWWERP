package com.bpt.ui.view.physical.Contract.Invoice.search;

import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class InvoiceRequest {

	// 合同进口、出口
	private Item role;

	// 合同号
	private String contractRef;

	// 资源号
	private String resourceRef;

	// 发票号
	private String invoiceRef;

	// 合同中的合同方
	private Company counterParty;

	// 状态
	private Item status;

	// 申请日期From
	private Date applyDateFrom;

	// 申请日期To
	private Date applyDateTo;

	// 生效日期From
	private Date effectiveDateFrom;

	// 生效日期To
	private Date effectiveDateTo;

	// 业务经办
	private User operationUser;

	// paymentRole
	private Item paymentRole;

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

	public Item getRole() {
		return role;
	}

	public void setRole(Item role) {
		this.role = role;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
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

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Date getApplyDateFrom() {
		return applyDateFrom;
	}

	public void setApplyDateFrom(Date applyDateFrom) {
		this.applyDateFrom = applyDateFrom;
	}

	public Date getApplyDateTo() {
		return applyDateTo;
	}

	public void setApplyDateTo(Date applyDateTo) {
		this.applyDateTo = applyDateTo;
	}

	public Date getEffectiveDateFrom() {
		return effectiveDateFrom;
	}

	public void setEffectiveDateFrom(Date effectiveDateFrom) {
		this.effectiveDateFrom = effectiveDateFrom;
	}

	public Date getEffectiveDateTo() {
		return effectiveDateTo;
	}

	public void setEffectiveDateTo(Date effectiveDateTo) {
		this.effectiveDateTo = effectiveDateTo;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}

}
