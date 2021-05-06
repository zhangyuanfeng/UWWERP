package com.bpt.ui.view.physical.Contract.LC.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Item;
import com.bpt.ui.component.EntityKey;
import com.bpt.ui.component.EntityKey.EntityType;
import com.bpt.ui.component.EntityKey.KeyType;
import com.bpt.ui.component.EntityKey.ViewType;
import com.bpt.ui.view.physical.Contract.ContractDetail;

public class LCResponse {

	private Integer lcId;
	// 信用证状态
	private Item status;
	// 信用证状态
	private String lxStatus;
	// 结算次数
	private String settlementTimes;
	// 资源号
	private String resourceRef;
	
	private String regardAs;
	
	private Date importProvInvPmtDueDate;
	// 合同号
	@EntityKey(entityType = EntityType.CONTRACT, keyType = KeyType.CODE, viewType = ViewType.VIEW, viewName = ContractDetail.CONTRACT_DETAIL)
	private String contractRef;

	// 信用证号
	private String lcNo;
	// 信用证日期
	private Date lcDate;
	// 受益人
	private String beneficiary;
	private String applicant;
	
	private Date blDate;
	
	public String getApplicant() {
		return applicant;
	}

	public void setApplicant(String applicant) {
		this.applicant = applicant;
	}

	// 合同方
	private String counterCompanyCode;
	// 品名
	private String commodity;
	// 开证单价
	private String price;
	// 开证数量
	private BigDecimal quantity;
	// 开证金额
	private BigDecimal amount;
	
	private BigDecimal maxamount;
	// 开证银行
	private String issuingBank;
	
	private String advisingBank;
	// 信用证有效期
	private Date expiryDate;
	// 到单日期
	private Date documentsPresentationDate;
	// 最迟交单日
	private Date dueDate;

	private Date keyinDate;
	
	private Date updateDate;
	// 财务经办
	private String finaceOperater;
	// 部门
	private String group;

	private String creater;
	
	// 2017-08-30
	// Latest LC issue date
	private String latestLCIssueDate;

	// vessel movement 沒有值refer Laycan / Shipment Date
	private String vesselMovement;

	private String vessel;
	
	private Date presentedDocsActionDate;
	
	private BigDecimal payment_amount;
	
	private BigDecimal bl_weight;

	private String tolerance;
	
	private Integer presentDate;
	
	private Integer presentBais;
	
	public Date getBlDate() {
		return blDate;
	}

	public void setBlDate(Date blDate) {
		this.blDate = blDate;
	}

	public String getVessel() {
		return vessel;
	}

	public void setVessel(String vessel) {
		this.vessel = vessel;
	}

	public String getTolerance() {
		return tolerance;
	}

	public void setTolerance(String tolerance) {
		this.tolerance = tolerance;
	}

	public BigDecimal getMaxamount() {
		return maxamount;
	}

	public void setMaxamount(BigDecimal maxamount) {
		this.maxamount = maxamount;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public String getLxStatus() {
		return lxStatus;
	}

	public void setLxStatus(String lxStatus) {
		this.lxStatus = lxStatus;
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

	public String getLcNo() {
		return lcNo;
	}

	public void setLcNo(String lcNo) {
		this.lcNo = lcNo;
	}

	public Date getLcDate() {
		return lcDate;
	}

	public void setLcDate(Date lcDate) {
		this.lcDate = lcDate;
	}

	public String getBeneficiary() {
		return beneficiary;
	}

	public void setBeneficiary(String beneficiary) {
		this.beneficiary = beneficiary;
	}

	public String getCounterCompanyCode() {
		return counterCompanyCode;
	}

	public void setCounterCompanyCode(String counterCompanyCode) {
		this.counterCompanyCode = counterCompanyCode;
	}

	public String getCommodity() {
		return commodity;
	}

	public void setCommodity(String commodity) {
		this.commodity = commodity;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getIssuingBank() {
		return issuingBank;
	}

	public void setIssuingBank(String issuingBank) {
		this.issuingBank = issuingBank;
	}

	public Date getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public Date getDocumentsPresentationDate() {
		return documentsPresentationDate;
	}

	public void setDocumentsPresentationDate(Date documentsPresentationDate) {
		this.documentsPresentationDate = documentsPresentationDate;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public String getFinaceOperater() {
		return finaceOperater;
	}

	public void setFinaceOperater(String finaceOperater) {
		this.finaceOperater = finaceOperater;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public Integer getLcId() {
		return lcId;
	}

	public void setLcId(Integer lcId) {
		this.lcId = lcId;
	}

	public String getSettlementTimes() {
		return settlementTimes;
	}

	public void setSettlementTimes(String settlementTimes) {
		this.settlementTimes = settlementTimes;
	}

	public Date getKeyinDate() {
		return keyinDate;
	}

	public void setKeyinDate(Date keyinDate) {
		this.keyinDate = keyinDate;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public String getLatestLCIssueDate() {
		return latestLCIssueDate;
	}

	public void setLatestLCIssueDate(String latestLCIssueDate) {
		this.latestLCIssueDate = latestLCIssueDate;
	}

	public String getVesselMovement() {
		return vesselMovement;
	}

	public void setVesselMovement(String vesselMovement) {
		this.vesselMovement = vesselMovement;
	}

	public Date getPresentedDocsActionDate() {
		return presentedDocsActionDate;
	}

	public void setPresentedDocsActionDate(Date presentedDocsActionDate) {
		this.presentedDocsActionDate = presentedDocsActionDate;
	}

	public Date getImportProvInvPmtDueDate() {
		return importProvInvPmtDueDate;
	}

	public void setImportProvInvPmtDueDate(Date importProvInvPmtDueDate) {
		this.importProvInvPmtDueDate = importProvInvPmtDueDate;
	}

	public String getAdvisingBank() {
		return advisingBank;
	}

	public void setAdvisingBank(String advisingBank) {
		this.advisingBank = advisingBank;
	}

	public BigDecimal getPayment_amount() {
		return payment_amount;
	}

	public void setPayment_amount(BigDecimal payment_amount) {
		this.payment_amount = payment_amount;
	}

	public BigDecimal getBl_weight() {
		return bl_weight;
	}

	public void setBl_weight(BigDecimal bl_weight) {
		this.bl_weight = bl_weight;
	}

	public String getCreater() {
		return creater;
	}

	public void setCreater(String creater) {
		this.creater = creater;
	}

	public String getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(String regardAs) {
		this.regardAs = regardAs;
	}

	public Integer getPresentDate() {
		return presentDate;
	}

	public void setPresentDate(Integer presentDate) {
		this.presentDate = presentDate;
	}

	public Integer getPresentBais() {
		return presentBais;
	}

	public void setPresentBais(Integer presentBais) {
		this.presentBais = presentBais;
	}

	
}
