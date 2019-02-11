package com.bpt.ui.view.physical.Contract.Invoice.search;

import java.math.BigDecimal;
import java.util.Date;

public class InvoiceResponse {

	// 状态名称
	private String statusName;

	// 状态id
	private Integer statusId;

	// 发票Id
	private Integer invoiceId;

	// 发票编号
	private String invoiceRef;

	// 发票方
	private String invoicePartyCode;

	// 发票类型
	private String typeName;

	// 合同合同方
	private String counterPartyCode;

	// 资源号
	private String resourceRef;

	// 品名
	private String commodityName;

	// 船名
	private String vesselName;

	// 单价
	private String price;

	// 数量
	private String quantity;

	// 金额
	private BigDecimal amount;

	// 发票日期
	private Date createDate;
	
	//更新日期
	private Date updateDate;

	// 合同经办人
	private String operationUserName;

	// PaymentRole
	private String paymentRole;

	private String contractRef;

	private String settlementStatus;
	
	private String creator;

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public Integer getInvoiceId() {
		return invoiceId;
	}

	public void setInvoiceId(Integer invoiceId) {
		this.invoiceId = invoiceId;
	}

	public String getInvoiceRef() {
		return invoiceRef;
	}

	public void setInvoiceRef(String invoiceRef) {
		this.invoiceRef = invoiceRef;
	}

	public String getInvoicePartyCode() {
		return invoicePartyCode;
	}

	public void setInvoicePartyCode(String invoicePartyCode) {
		this.invoicePartyCode = invoicePartyCode;
	}

	public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public String getCounterPartyCode() {
		return counterPartyCode;
	}

	public void setCounterPartyCode(String counterPartyCode) {
		this.counterPartyCode = counterPartyCode;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getCommodityName() {
		return commodityName;
	}

	public void setCommodityName(String commodityName) {
		this.commodityName = commodityName;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getQuantity() {
		return quantity;
	}

	public void setQuantity(String quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getOperationUserName() {
		return operationUserName;
	}

	public void setOperationUserName(String operationUserName) {
		this.operationUserName = operationUserName;
	}

	public String getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(String paymentRole) {
		this.paymentRole = paymentRole;
	}

	public String getSettlementStatus() {
		return settlementStatus;
	}

	public void setSettlementStatus(String settlementStatus) {
		this.settlementStatus = settlementStatus;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public String getCreator() {
		return creator;
	}

	public void setCreator(String creator) {
		this.creator = creator;
	}

	
}
