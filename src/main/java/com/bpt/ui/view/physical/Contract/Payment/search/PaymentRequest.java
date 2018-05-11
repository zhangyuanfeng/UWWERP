package com.bpt.ui.view.physical.Contract.Payment.search;

import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class PaymentRequest {

	// 状态
	private Item status;

	// 结算单位
	private Company settleParty;

	// 收款日期
	private Date receivingDate;

	// 合同号
	private String conractRef;

	// 资源号
	private String resourceRef;

	// 业务员
	private User operationUser;

	// 录入人员
	private User inputUser;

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

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Company getSettleParty() {
		return settleParty;
	}

	public void setSettleParty(Company settleParty) {
		this.settleParty = settleParty;
	}

	public Date getReceivingDate() {
		return receivingDate;
	}

	public void setReceivingDate(Date receivingDate) {
		this.receivingDate = receivingDate;
	}

	public String getConractRef() {
		return conractRef;
	}

	public void setConractRef(String conractRef) {
		this.conractRef = conractRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public User getInputUser() {
		return inputUser;
	}

	public void setInputUser(User inputUser) {
		this.inputUser = inputUser;
	}

}
