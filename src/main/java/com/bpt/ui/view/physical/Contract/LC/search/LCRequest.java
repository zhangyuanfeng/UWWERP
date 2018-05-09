package com.bpt.ui.view.physical.Contract.LC.search;

import java.util.Date;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class LCRequest {

	// 信用证状态
	private Item status;
	private String lcstatus;

	// 资源号
	private String resourceRef;

	// 合同号
	private String conractRef;

	// 业务员
	private User operationUser;

	// 客户
	private Company counterParty;

	// 制单日期
	private Date keyInDateFrom;
	private Date keyInDateTo;

	// 开证日期
	private Date issuingDateFrom;
	private Date issuingDateTo;

	// 信用证号
	private String lcNo;

	// 财务经办
	private User finaceOperater;

	// 开证银行
	private Company issuingBank;

	// 部门
	private CompanyTeam group;
	// 品名
	private Commodity commodity;
	// 最迟付款日期 DUE DATE
	private Date dueDate;

	// 到单状态 Documents presentation status
	private String docPresentationStatus;
	private Date documentsPresentationDate;

	private Item lcRole;

	private String imported;

	private Integer commodityGroupId;

	private Integer companyTeamId;

	public Integer getCommodityGroupId() {
		return commodityGroupId;
	}

	public void setCommodityGroupId(Integer commodityGroupId) {
		this.commodityGroupId = commodityGroupId;
	}

	public Integer getCompanyTeamId() {
		return companyTeamId;
	}

	public void setCompanyTeamId(Integer companyTeamId) {
		this.companyTeamId = companyTeamId;
	}

	public Date getDocumentsPresentationDate() {
		return documentsPresentationDate;
	}

	public void setDocumentsPresentationDate(Date documentsPresentationDate) {
		this.documentsPresentationDate = documentsPresentationDate;
	}

	public String getDocPresentationStatus() {
		return docPresentationStatus;
	}

	public void setDocPresentationStatus(String docPresentationStatus) {
		this.docPresentationStatus = docPresentationStatus;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public String getImported() {
		return imported;
	}

	public void setImported(String imported) {
		this.imported = imported;
	}

	public String getLcstatus() {
		return lcstatus;
	}

	public void setLcstatus(String lcstatus) {
		this.lcstatus = lcstatus;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public String getConractRef() {
		return conractRef;
	}

	public void setConractRef(String conractRef) {
		this.conractRef = conractRef;
	}

	public User getOperationUser() {
		return operationUser;
	}

	public void setOperationUser(User operationUser) {
		this.operationUser = operationUser;
	}

	public Company getCounterParty() {
		return counterParty;
	}

	public void setCounterParty(Company counterParty) {
		this.counterParty = counterParty;
	}

	public Date getKeyInDateFrom() {
		return keyInDateFrom;
	}

	public void setKeyInDateFrom(Date keyInDateFrom) {
		this.keyInDateFrom = keyInDateFrom;
	}

	public Date getKeyInDateTo() {
		return keyInDateTo;
	}

	public void setKeyInDateTo(Date keyInDateTo) {
		this.keyInDateTo = keyInDateTo;
	}

	public Date getIssuingDateFrom() {
		return issuingDateFrom;
	}

	public void setIssuingDateFrom(Date issuingDateFrom) {
		this.issuingDateFrom = issuingDateFrom;
	}

	public Date getIssuingDateTo() {
		return issuingDateTo;
	}

	public void setIssuingDateTo(Date issuingDateTo) {
		this.issuingDateTo = issuingDateTo;
	}

	public String getLcNo() {
		return lcNo;
	}

	public void setLcNo(String lcNo) {
		this.lcNo = lcNo;
	}

	public User getFinaceOperater() {
		return finaceOperater;
	}

	public void setFinaceOperater(User finaceOperater) {
		this.finaceOperater = finaceOperater;
	}

	public Company getIssuingBank() {
		return issuingBank;
	}

	public void setIssuingBank(Company issuingBank) {
		this.issuingBank = issuingBank;
	}

	public CompanyTeam getGroup() {
		return group;
	}

	public void setGroup(CompanyTeam group) {
		this.group = group;
	}

	public Commodity getCommodity() {
		return commodity;
	}

	public void setCommodity(Commodity commodity) {
		this.commodity = commodity;
	}

	public Item getLcRole() {
		return lcRole;
	}

	public void setLcRole(Item lcRole) {
		this.lcRole = lcRole;
	}

}
