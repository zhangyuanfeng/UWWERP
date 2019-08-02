package com.bpt.ui.view.physical.Contract.MainDetail.respondrequest;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;

/**
 * 根据条件查询合同，返回的对象
 * 
 */
public class ContractRespond {

	// 合同Id
	private Integer contractId;
	// 合同号
	private String contractRef;
	// 资源号
	private String contractResourceRef;
	// 合同出口、进口
	private String roleName;
	// 状态id
	private int statusId;
	// 状态
	private String statusName;
	// 业务员
	private String operationUser;
	// 商品
	private String commodity;
	// 商品中文名
	private String commodityNameCn;
	// 数量
	private BigDecimal quantity;
	// 价格简述
	private String price;
	// 意向日期
	private Date offerDate;
	// 更新日期
	private Date updateDate;
	// 船名
	private String shipName;
	// 合同方
	private String counterParty;
	
	private String counterPartyRef;

	private String regardAs;
	// 代理
	private String broker;
	// 合同类型
	private String contractType;
	// 装期时间
	private String laycan;

	private String profitCenter;

	private Date laycanMonth;
	// 合同录入日期
	private Date createDate;
	// 合同实际日期
	private Date contractDate;
	// 产地
	private String origin;
	// 部门
	private String teamName;


	// 查询意向时间时用到的一个时间段(from..to..)
	private Date offerFromDate;
	private Date offerToDate;

	// 查询装期时间时用到的一个时间段(from..to..)
	private Date laycanFromDate;
	private Date laycanToDate;

	// 查询制单时间时用到的一个时间段(from..to..)
	private Date createFromDate;
	private Date createToDate;

	// 创建者
	private Integer createBy;

	private Date updateTime;

	private String rmbSales;

	private Integer companyTeamId;

	private Integer currentUserId;

	private String paymentTerm;

	private Date fromContractDate;

	private Date toContractDate;
	
	private String eventName;
	private String eventTime;
	private String locationName;
	private String vesselMovement;
	private String dhl;

	private String disport;
	
	private String agent;
	
	private String lastLC;
	
	private String paymentDueDate;
	
	public Date getFromContractDate() {
		return fromContractDate;
	}

	public void setFromContractDate(Date fromContractDate) {
		this.fromContractDate = fromContractDate;
	}

	public Date getToContractDate() {
		return toContractDate;
	}

	public void setToContractDate(Date toContractDate) {
		this.toContractDate = toContractDate;
	}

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

	public String getRmbSales() {
		return rmbSales;
	}

	public void setRmbSales(String rmbSales) {
		this.rmbSales = rmbSales;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}

	public String getContractRef() {
		return contractRef;
	}

	public void setContractRef(String contractRef) {
		this.contractRef = contractRef;
	}

	public String getContractResourceRef() {
		return contractResourceRef;
	}

	public void setContractResourceRef(String contractResourceRef) {
		this.contractResourceRef = contractResourceRef;
	}

	public String getStatusName() {
		return statusName;
	}

	public String getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(String regardAs) {
		this.regardAs = regardAs;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(String operationUser) {
		this.operationUser = operationUser;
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

	public String getShipName() {
		return shipName;
	}

	public void setShipName(String shipName) {
		this.shipName = shipName;
	}

	public String getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(String counterParty) {
		this.counterParty = counterParty;
	}

	public String getContractType() {
		return contractType;
	}

	public void setContractType(String contractType) {
		this.contractType = contractType;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}

	public Date getOfferFromDate() {
		return offerFromDate;
	}

	public void setOfferFromDate(Date offerFromDate) {
		this.offerFromDate = offerFromDate;
	}

	public Date getOfferToDate() {
		return offerToDate;
	}

	public void setOfferToDate(Date offerToDate) {
		this.offerToDate = offerToDate;
	}

	public Date getLaycanFromDate() {
		return laycanFromDate;
	}

	public void setLaycanFromDate(Date laycanFromDate) {
		this.laycanFromDate = laycanFromDate;
	}

	public Date getLaycanToDate() {
		return laycanToDate;
	}

	public void setLaycanToDate(Date laycanToDate) {
		this.laycanToDate = laycanToDate;
	}

	public String getLaycan() {
		return laycan;
	}

	public void setLaycan(String laycan) {
		this.laycan = laycan;
	}

	public String getTeamName() {
		return teamName;
	}

	public void setTeamName(String teamName) {
		this.teamName = teamName;
	}

	public Date getCreateFromDate() {
		return createFromDate;
	}

	public void setCreateFromDate(Date createFromDate) {
		this.createFromDate = createFromDate;
	}

	public Date getCreateToDate() {
		return createToDate;
	}

	public void setCreateToDate(Date createToDate) {
		this.createToDate = createToDate;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public int getStatusId() {
		return statusId;
	}

	public void setStatusId(int statusId) {
		this.statusId = statusId;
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

	public String getBroker() {
		return broker;
	}

	public void setBroker(String broker) {
		this.broker = broker;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Date getLaycanMonth() {
		return laycanMonth;
	}

	public void setLaycanMonth(Date laycanMonth) {
		this.laycanMonth = laycanMonth;
	}

	public String getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(String paymentTerm) {
		this.paymentTerm = paymentTerm;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public String getEventTime() {
		return eventTime;
	}

	public void setEventTime(String eventTime) {
		this.eventTime = eventTime;
	}

	public String getLocationName() {
		return locationName;
	}

	public void setLocationName(String locationName) {
		this.locationName = locationName;
	}

	public String getVesselMovement() {
		return vesselMovement;
	}

	public void setVesselMovement(String vesselMovement) {
		this.vesselMovement = vesselMovement;
	}

	public String getDhl() {
		return dhl;
	}

	public void setDhl(String dhl) {
		this.dhl = dhl;
	}

	public String getDisport() {
		return disport;
	}

	public void setDisport(String disport) {
		this.disport = disport;
	}

	public String getAgent() {
		return agent;
	}

	public void setAgent(String agent) {
		this.agent = agent;
	}

	public String getLastLC() {
		return lastLC;
	}

	public void setLastLC(String lastLC) {
		this.lastLC = lastLC;
	}

	public String getPaymentDueDate() {
		return paymentDueDate;
	}

	public void setPaymentDueDate(String paymentDueDate) {
		this.paymentDueDate = paymentDueDate;
	}

	public String getCounterPartyRef() {
		return counterPartyRef;
	}

	public void setCounterPartyRef(String counterPartyRef) {
		this.counterPartyRef = counterPartyRef;
	}

	
	
}
