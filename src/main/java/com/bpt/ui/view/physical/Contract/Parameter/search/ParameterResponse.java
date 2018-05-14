package com.bpt.ui.view.physical.Contract.Parameter.search;

import java.util.Date;

/**
 * 根据条件查询，返回的对象
 * 
 */

public class ParameterResponse {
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
	// 商品
	private String commodity;
	// 商品中文名
	private String commodityNameCn;
	// 船名
	private String shipName;
	// 合同类型
	private String contractType;
	// 合同实际日期
	private Date contractDate;
	// 更新时间
	private Date updateTime;
	// 装港状态
	private String blStatus;
	// 卸港状态
	private String ddStatus;
	// 结算状态
	private String settleStatus;

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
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

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getCommodity() {
		return commodity;
	}

	public void setCommodity(String commodity) {
		this.commodity = commodity;
	}

	public String getCommodityNameCn() {
		return commodityNameCn;
	}

	public void setCommodityNameCn(String commodityNameCn) {
		this.commodityNameCn = commodityNameCn;
	}

	public String getShipName() {
		return shipName;
	}

	public void setShipName(String shipName) {
		this.shipName = shipName;
	}

	public String getContractType() {
		return contractType;
	}

	public void setContractType(String contractType) {
		this.contractType = contractType;
	}

	public Date getContractDate() {
		return contractDate;
	}

	public void setContractDate(Date contractDate) {
		this.contractDate = contractDate;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getDdStatus() {
		return ddStatus;
	}

	public void setDdStatus(String ddStatus) {
		this.ddStatus = ddStatus;
	}

	public String getSettleStatus() {
		return settleStatus;
	}

	public void setSettleStatus(String settleStatus) {
		this.settleStatus = settleStatus;
	}

	public String getBlStatus() {
		return blStatus;
	}

	public void setBlStatus(String blStatus) {
		this.blStatus = blStatus;
	}
}
