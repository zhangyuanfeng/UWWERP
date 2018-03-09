package com.bpt.ui.view.report.Resource.Search;

import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;

/**
 * 根据条件查询合同，返回的对象
 * 
 */
public class ResourceReportRespond {

	// 合同号
	private String contractRef;
	// 资源号
	private String contractResourceRef;
	// 合同出口、进口
	private String sold;
	// 业务员
	private User operationUser;
	// 商品
	private Item commodity;
	// 商品中文名
	private String commodityGroup;
	// 月份起始
	private Date resourceMonthStart;
	// 月份截至
	private Date resourceMonthEnd;
	// 合同方
	private Company counterParty;
	// Regards As
	private Company regardAs;
	// Profit Center
	private CompanyTeam porfitCenter;
	// 宣港
	private String declearDisport;

	// 查询意向时间时用到的一个时间段(from..to..)
	private Date blFromDate;
	private Date blToDate;

	// 查询装期时间时用到的一个时间段(from..to..)
	private Date laycanFromDate;
	private Date laycanToDate;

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

	public String getSold() {
		return sold;
	}

	public void setSold(String sold) {
		this.sold = sold;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public Item getCommodity() {
		return commodity;
	}

	public void setCommodity(Item commodity) {
		this.commodity = commodity;
	}

	public String getCommodityGroup() {
		return commodityGroup;
	}

	public void setCommodityGroup(String commodityGroup) {
		this.commodityGroup = commodityGroup;
	}

	public Date getResourceMonthStart() {
		return resourceMonthStart;
	}

	public void setResourceMonthStart(Date resourceMonthStart) {
		this.resourceMonthStart = resourceMonthStart;
	}

	public Date getResourceMonthEnd() {
		return resourceMonthEnd;
	}

	public void setResourceMonthEnd(Date resourceMonthEnd) {
		this.resourceMonthEnd = resourceMonthEnd;
	}

	public Company getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(Company counterParty) {
		this.counterParty = counterParty;
	}

	public Company getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(Company regardAs) {
		this.regardAs = regardAs;
	}

	public CompanyTeam getPorfitCenter() {
		return porfitCenter;
	}

	public void setPorfitCenter(CompanyTeam porfitCenter) {
		this.porfitCenter = porfitCenter;
	}

	public Date getBlFromDate() {
		return blFromDate;
	}

	public void setBlFromDate(Date blFromDate) {
		this.blFromDate = blFromDate;
	}

	public Date getBlToDate() {
		return blToDate;
	}

	public void setBlToDate(Date blToDate) {
		this.blToDate = blToDate;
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

	public String getDeclearDisport() {
		return declearDisport;
	}

	public void setDeclearDisport(String declearDisport) {
		this.declearDisport = declearDisport;
	}

}
