package com.bpt.ui.view.physical.longTermContract.search;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 根据条件查询意向，返回的对象
 * 
 */

public class LongTermContractResponse {
	// 序号
	private Integer longTermContractId;
	// 长协合同号
	private String ltContractRef;
	// 业务部门
	private String intBu;
	
	private String role;
	// 对手方
	private String counterparty;
	// 合同状态
	private String statusName;
	// 交易员
	private String traderUser;
	// 操作员
	private String operatorUser;
	// 中介方
	private String brokerCompany;
	// 合同创建日
	private Date contractCreateDate;
	// 合同签署日
	private Date contractDate;
	// 合同有效期
	private Date contractExpiredDate;
	// 长协重量
	private BigDecimal quantity;
	// 计重单位
	private String quantityUnit;
	// 实际买家/等同效力方
	private String regardAsCompany;
	
	private String counterpartyRef;
	
	private String additionalRemarks;

	public Integer getLongTermContractId() {
		return longTermContractId;
	}

	public void setLongTermContractId(Integer longTermContractId) {
		this.longTermContractId = longTermContractId;
	}

	public String getLtContractRef() {
		return ltContractRef;
	}

	public void setLtContractRef(String ltContractRef) {
		this.ltContractRef = ltContractRef;
	}

	public String getIntBu() {
		return intBu;
	}

	public void setIntBu(String intBu) {
		this.intBu = intBu;
	}

	public String getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(String counterparty) {
		this.counterparty = counterparty;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getTraderUser() {
		return traderUser;
	}

	public void setTraderUser(String traderUser) {
		this.traderUser = traderUser;
	}

	public String getOperatorUser() {
		return operatorUser;
	}

	public void setOperatorUser(String operatorUser) {
		this.operatorUser = operatorUser;
	}

	public String getBrokerCompany() {
		return brokerCompany;
	}

	public void setBrokerCompany(String brokerCompany) {
		this.brokerCompany = brokerCompany;
	}

	public Date getContractCreateDate() {
		return contractCreateDate;
	}

	public void setContractCreateDate(Date contractCreateDate) {
		this.contractCreateDate = contractCreateDate;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public Date getContractExpiredDate() {
		return contractExpiredDate;
	}

	public void setContractExpiredDate(Date contractExpiredDate) {
		this.contractExpiredDate = contractExpiredDate;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getQuantityUnit() {
		return quantityUnit;
	}

	public void setQuantityUnit(String quantityUnit) {
		this.quantityUnit = quantityUnit;
	}

	public String getRegardAsCompany() {
		return regardAsCompany;
	}

	public void setRegardAsCompany(String regardAsCompany) {
		this.regardAsCompany = regardAsCompany;
	}

	public String getCounterpartyRef() {
		return counterpartyRef;
	}

	public void setCounterpartyRef(String counterpartyRef) {
		this.counterpartyRef = counterpartyRef;
	}

	public String getAdditionalRemarks() {
		return additionalRemarks;
	}

	public void setAdditionalRemarks(String additionalRemarks) {
		this.additionalRemarks = additionalRemarks;
	}

	
	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public void clear() {
		this.longTermContractId = null;
		this.ltContractRef = null;
		this.intBu = null;
		this.counterparty = null;
		this.statusName = null;
		this.traderUser = null;
		this.operatorUser = null;
		this.brokerCompany = null;
		this.contractCreateDate = null;
		this.contractDate = null;
		this.contractExpiredDate = null;
		this.quantity = null;
		this.quantityUnit = null;
		this.regardAsCompany = null;
		this.counterpartyRef = null;
		this.additionalRemarks = null;
		this.role = null;
	}
}
