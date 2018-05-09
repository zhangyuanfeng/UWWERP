package com.bpt.ui.view.physical.Contract.Cost.search;

import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.entity.User;

public class CostRequest {

	// 状态
	private Item status;

	// 资源号
	private String resourceRef;

	// 合同号
	private String conractRef;

	// 发票号
	private String invoiceRef;

	// 结算方
	private Company settleParty;

	// 业务经办人
	private User operationUser;

	// 状态
	private Item costType;

	// 申请起止日期
	private Date applyFromDate;

	private Date applyToDate;

	// 船名
	private Ship vesselName;

	// 进口、出口
	private Item costRole;

	private Integer commodityGroupId;

	private Integer companyTeamId;

	public Integer getCommodityGroupId() {
		return commodityGroupId;
	}

	public void setCommodityGroupId(Integer commodityGroupId) {
		this.commodityGroupId = commodityGroupId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getConractRef() {
		return conractRef;
	}

	public void setConractRef(String conractRef) {
		this.conractRef = conractRef;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public Company getSettleParty() {
		return settleParty;
	}

	public void setSettleParty(Company settleParty) {
		this.settleParty = settleParty;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public Item getCostType() {
		return costType;
	}

	public void setCostType(Item costType) {
		this.costType = costType;
	}

	public Date getApplyFromDate() {
		return applyFromDate;
	}

	public void setApplyFromDate(Date applyFromDate) {
		this.applyFromDate = applyFromDate;
	}

	public Date getApplyToDate() {
		return applyToDate;
	}

	public void setApplyToDate(Date applyToDate) {
		this.applyToDate = applyToDate;
	}

	public Item getCostRole() {
		return costRole;
	}

	public void setCostRole(Item costRole) {
		this.costRole = costRole;
	}

	public Ship getVesselName() {
		return vesselName;
	}

	public void setVesselName(Ship vesselName) {
		this.vesselName = vesselName;
	}

}
