package com.bpt.ui.view.physical.Contract.Payment.search;

import java.math.BigDecimal;
import java.util.Date;

public class PaymentResponse {

	// id
	private Integer paymentId;

	// 收款号
	private String paymentRef;

	private Integer statusId;

	// 状态
	private String statusName;

	// 资源号
	private String resourceRef;

	// 合同号
	private String contractRef;

	// 业务方向：
	private String roleName;

	// 合同方
	private String counterCompanyCode;

	// 结算方
	private String settlementCompanyCode;

	// 金额
	private BigDecimal amount;

	//Bank Charge
	private BigDecimal bankCharge;
	
	// 业务人员
	private String operationUserName;

	// 支付类型
	private String paymentTermsName;

	// 收款银行
	private String bankCompanyCode;

	// 收款帐号
	private String account;

	private Date paymentDueDate;

	// 收款日期
	private Date paymentDate;
	
	private String MT;

	// 录入日期
	private Date inputDate;

	// 录入人员
	private String inputUserName;

	private Integer paymentRoleId;

	private String dnRef;

	private Date updateTime;

	public String getDnRef() {
		return dnRef;
	}

	public void setDnRef(String dnRef) {
		this.dnRef = dnRef;
	}

	public Integer getPaymentRoleId() {
		return paymentRoleId;
	}

	public void setPaymentRoleId(Integer paymentRoleId) {
		this.paymentRoleId = paymentRoleId;
	}

	public Date getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(Date paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public Integer getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(Integer paymentId) {
		this.paymentId = paymentId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public String getPaymentRef() {
		return paymentRef;
	}

	public void setPaymentRef(String paymentRef) {
		this.paymentRef = paymentRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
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

	public String getSettlementCompanyCode() {
		return settlementCompanyCode;
	}

	public void setSettlementCompanyCode(String settlementCompanyCode) {
		this.settlementCompanyCode = settlementCompanyCode;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getBankCharge() {
		return bankCharge;
	}

	public void setBankCharge(BigDecimal bankCharge) {
		this.bankCharge = bankCharge;
	}

	public String getOperationUserName() {
		return operationUserName;
	}

	public void setOperationUserName(String operationUserName) {
		this.operationUserName = operationUserName;
	}

	public String getBankCompanyCode() {
		return bankCompanyCode;
	}

	public void setBankCompanyCode(String bankCompanyCode) {
		this.bankCompanyCode = bankCompanyCode;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public Date getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(Date paymentDate) {
		this.paymentDate = paymentDate;
	}

	public Date getInputDate() {
		return inputDate;
	}

	public void setInputDate(Date inputDate) {
		this.inputDate = inputDate;
	}

	public String getInputUserName() {
		return inputUserName;
	}

	public void setInputUserName(String inputUserName) {
		this.inputUserName = inputUserName;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getPaymentTermsName() {
		return paymentTermsName;
	}

	public void setPaymentTermsName(String paymentTermsName) {
		this.paymentTermsName = paymentTermsName;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getMT() {
		return MT;
	}

	public void setMT(String mT) {
		MT = mT;
	}


}
