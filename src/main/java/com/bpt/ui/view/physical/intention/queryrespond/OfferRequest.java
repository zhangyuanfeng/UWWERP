package com.bpt.ui.view.physical.intention.queryrespond;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 根据条件查询意向，返回的对象
 * 
 */

public class OfferRequest {
	// 意向Id
	private Integer contractId;
	// 报盘号
	private String contractRef;
	// 进口、出口
	private String roleName;
	// 资源号
	private String contractResourceRef;
	// 状态
	private String statusName;
	// 业务员
	private String operationUser;
	// 报盘客户
	private String offerCounterparty;
	// 商品
	private String commodity;
	// 商品中文名
	private String commodityNameCn;
	// 数量
	private BigDecimal quantity;
	// 单价
	private String price;
	// 意向日期
	private Date offerDate;

	private Date fromOfferDate;

	private Date toOfferDate;

	private Date fromDate;

	private Date toDate;

	private Date fromCreateTime;

	private Date toCreateTime;

	private Date createDate;
	// 创建者
	private Integer createBy;

	private String profitCenter;

	private String regardCounterparty;

	private Integer companyTeamId;

	private Integer currentUserId;

	public Date getFromOfferDate() {
		return fromOfferDate;
	}

	public void setFromOfferDate(Date fromOfferDate) {
		this.fromOfferDate = fromOfferDate;
	}

	public Date getToOfferDate() {
		return toOfferDate;
	}

	public void setToOfferDate(Date toOfferDate) {
		this.toOfferDate = toOfferDate;
	}

	public Integer getCurrentUserId() {
		return currentUserId;
	}

	public void setCurrentUserId(Integer currentUserId) {
		this.currentUserId = currentUserId;
	}

	public Date getFromCreateTime() {
		return fromCreateTime;
	}

	public void setFromCreateTime(Date fromCreateTime) {
		this.fromCreateTime = fromCreateTime;
	}

	public Date getToCreateTime() {
		return toCreateTime;
	}

	public void setToCreateTime(Date toCreateTime) {
		this.toCreateTime = toCreateTime;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public String getContractResourceRef() {
		return contractResourceRef;
	}

	public void setContractResourceRef(String contractResourceRef) {
		this.contractResourceRef = contractResourceRef;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(String operationUser) {
		this.operationUser = operationUser;
	}

	public String getOfferCounterparty() {
		return offerCounterparty;
	}

	public void setOfferCounterparty(String offerCounterparty) {
		this.offerCounterparty = offerCounterparty;
	}

	public String getCommodity() {
		return commodity;
	}

	public void setCommodity(String commodity) {
		this.commodity = commodity;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public Date getFromDate() {
		return fromDate;
	}

	public void setFromDate(Date fromDate) {
		this.fromDate = fromDate;
	}

	public Date getToDate() {
		return toDate;
	}

	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public String getCommodityNameCn() {
		return commodityNameCn;
	}

	public void setCommodityNameCn(String commodityNameCn) {
		this.commodityNameCn = commodityNameCn;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}

	public String getRegardCounterparty() {
		return regardCounterparty;
	}

	public void setRegardCounterparty(String regardCounterparty) {
		this.regardCounterparty = regardCounterparty;
	}

	public void clear() {
		this.contractId = null;
		this.contractResourceRef = null;
		this.roleName = null;
		this.contractRef = null;
		this.operationUser = null;
		this.offerCounterparty = null;
		this.commodity = null;
		this.quantity = null;
		this.price = null;
		this.offerDate = null;
		this.statusName = null;
		this.fromDate = null;
		this.toDate = null;
		this.createBy = null;
		this.commodityNameCn = null;
		this.createDate = null;
		this.profitCenter = null;
		this.regardCounterparty = null;
	}

}
