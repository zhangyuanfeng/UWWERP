package com.bpt.ui.view.physical.intention.queryrespond;

import java.util.Date;

/**
 *根据条件查询意向，返回的对象
 * 
 */

public class OfferRespond {
	//意向Id
	private Integer contractId;
	//资源Id
	private Integer contractResourceId; 
	//报盘号
	private String contractRef;
	//资源号
	private String contractResourceRef;
	//状态
	private String statusName;
	//业务员
	private String operationUser;
	//报盘客户
	private String offerCounterparty;
	//商品
	private String commodity;
	//数量
    private Double quantity;
    //单价
    private Double price;
    //意向日期
    private Date offerDate;
    
    private Date formdate;
    
    private Date toDate;
     
	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getContractResourceId() {
		return contractResourceId;
	}

	public void setContractResourceId(Integer contractResourceId) {
		this.contractResourceId = contractResourceId;
	}

	public String getContractResourceRef() {
		return contractResourceRef;
	}

	public void setContractResourceRef(String contractResourceRef) {
		this.contractResourceRef = contractResourceRef;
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

	public Double getQuantity() {
		return quantity;
	}

	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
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

	public Date getFormdate() {
		return formdate;
	}

	public void setFormdate(Date formdate) {
		this.formdate = formdate;
	}

	public Date getToDate() {
		return toDate;
	}

	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}
	
}
