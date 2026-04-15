package com.bpt.ui.view.physical.Contract.Cost.search;

import java.math.BigDecimal;
import java.util.Date;

public class CostResponse {

	// 费用Id
	private Integer costId;

	// 费用状态
	private String statusName;

	// 费用类型
	private String costTypeName;

	// 费用类型大类
	private Integer costTypeGroupId;

	// 结算方
	private String settlementCompanyCode;

	// 单价
	private BigDecimal price;

	// 金额
	private BigDecimal amount;
	
	// 金额
	private BigDecimal qty;

	// 资源号
	private String resourceRef;

	// 船名
	private String vesselName;

	// 卸货港
	private String dischargePort;

	// 合同号
	private String contractRef;

	// 合同方
	private String counterCompanyCode;

	// 结算日期
	private Date applyDate;

	// 业务人员
	private String operationUserName;
	
	private String paymentRoleName;

	public Integer getCostId() {
		return costId;
	}

	public void setCostId(Integer costId) {
		this.costId = costId;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getCostTypeName() {
		return costTypeName;
	}

	public void setCostTypeName(String costTypeName) {
		this.costTypeName = costTypeName;
	}

	public Integer getCostTypeGroupId() {
		return costTypeGroupId;
	}

	public void setCostTypeGroupId(Integer costTypeGroupId) {
		this.costTypeGroupId = costTypeGroupId;
	}

	public String getSettlementCompanyCode() {
		return settlementCompanyCode;
	}

	public void setSettlementCompanyCode(String settlementCompanyCode) {
		this.settlementCompanyCode = settlementCompanyCode;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	
	

	public BigDecimal getQty() {
		return qty;
	}

	public void setQty(BigDecimal qty) {
		this.qty = qty;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public String getDischargePort() {
		return dischargePort;
	}

	public void setDischargePort(String dischargePort) {
		this.dischargePort = dischargePort;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getCounterCompanyCode() {
		return counterCompanyCode;
	}

	public void setCounterCompanyCode(String counterCompanyCode) {
		this.counterCompanyCode = counterCompanyCode;
	}

	public Date getApplyDate() {
		return applyDate;
	}

	public void setApplyDate(Date applyDate) {
		this.applyDate = applyDate;
	}

	public String getOperationUserName() {
		return operationUserName;
	}

	public void setOperationUserName(String operationUserName) {
		this.operationUserName = operationUserName;
	}

	public String getPaymentRoleName() {
		return paymentRoleName;
	}

	public void setPaymentRoleName(String paymentRoleName) {
		this.paymentRoleName = paymentRoleName;
	}

	
}
