package com.bpt.ui.view.physical.Contract.returnbl;

import java.math.BigDecimal;
import java.util.Date;

public class ReturnBLResponse {

	private Integer disportDeclarationId;

	private String contractType;
	
	private String resourceRef;
	
	private String operator;
	
	private String profitTeam;
	
	private String profitCenter;

	private String oblStatus;

	private String counterparty;
	
	private String commodityGrop;

	private String importCounterparty;

	private Date norDate;

	private String disport;

	private String disportAgent;

	private BigDecimal loadingQuantity;

	private String disportDeclarationMemo;
	
	private String vesselName;
	
	private String blDate;
	
	private Integer pendingDay;
	
	private String loiStatus;
	
	private String dueAfterNor;
	
	private Date oblDueDay;
	

	
	public String getContractType() {
		return contractType;
	}

	public void setContractType(String contractType) {
		this.contractType = contractType;
	}

	public Integer getDisportDeclarationId() {
		return disportDeclarationId;
	}

	public void setDisportDeclarationId(Integer disportDeclarationId) {
		this.disportDeclarationId = disportDeclarationId;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	
	
	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getOblStatus() {
		return oblStatus;
	}

	public void setOblStatus(String oblStatus) {
		this.oblStatus = oblStatus;
	}

	public String getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(String counterparty) {
		this.counterparty = counterparty;
	}

	public String getImportCounterparty() {
		return importCounterparty;
	}
	
	public String getProfitTeam() {
		return profitTeam;
	}

	public void setProfitTeam(String profitTeam) {
		this.profitTeam = profitTeam;
	}

	public String getCommodityGrop() {
		return commodityGrop;
	}

	public void setCommodityGrop(String commodityGrop) {
		this.commodityGrop = commodityGrop;
	}

	public void setImportCounterparty(String importCounterparty) {
		this.importCounterparty = importCounterparty;
	}

	public Date getNorDate() {
		return norDate;
	}

	public void setNorDate(Date norDate) {
		this.norDate = norDate;
	}

	public String getDisport() {
		return disport;
	}

	public void setDisport(String disport) {
		this.disport = disport;
	}

	public String getDisportAgent() {
		return disportAgent;
	}

	public void setDisportAgent(String disportAgent) {
		this.disportAgent = disportAgent;
	}

	public BigDecimal getLoadingQuantity() {
		return loadingQuantity;
	}

	public void setLoadingQuantity(BigDecimal loadingQuantity) {
		this.loadingQuantity = loadingQuantity;
	}

	public String getDisportDeclarationMemo() {
		return disportDeclarationMemo;
	}

	public void setDisportDeclarationMemo(String disportDeclarationMemo) {
		this.disportDeclarationMemo = disportDeclarationMemo;
	}

	public String getVesselName() {
		return vesselName;
	}

	public void setVesselName(String vesselName) {
		this.vesselName = vesselName;
	}

	public String getBlDate() {
		return blDate;
	}

	public void setBlDate(String blDate) {
		this.blDate = blDate;
	}

	public Integer getPendingDay() {
		return pendingDay;
	}

	public void setPendingDay(Integer pendingDay) {
		this.pendingDay = pendingDay;
	}

	public String getLoiStatus() {
		return loiStatus;
	}

	public void setLoiStatus(String loiStatus) {
		this.loiStatus = loiStatus;
	}

	public String getDueAfterNor() {
		return dueAfterNor;
	}

	public void setDueAfterNor(String dueAfterNor) {
		this.dueAfterNor = dueAfterNor;
	}

	public Date getOblDueDay() {
		return oblDueDay;
	}

	public void setOblDueDay(Date oblDueDay) {
		this.oblDueDay = oblDueDay;
	}

	public String getProfitCenter() {
		return profitCenter;
	}

	public void setProfitCenter(String profitCenter) {
		this.profitCenter = profitCenter;
	}
	
	
}
