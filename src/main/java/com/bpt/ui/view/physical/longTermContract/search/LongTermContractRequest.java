package com.bpt.ui.view.physical.longTermContract.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.User;

public class LongTermContractRequest {
	// 长协合同号
	private String ltContractRef;
	// 业务部门
	private CompanyTeam intBu;
	// 对手方
	private Company counterparty;
	// 合同状态
	private ContractStatus status;
	// 交易员
	private User trader;
	// 操作员
	private User operator;
	// 中介方
	private Company broker;
	// 合同创建日To
	private Date contractCreateDateTo;
	// 合同创建日From
	private Date contractCreateDateFrom;
	// 合同签署日To
	private Date contractDateTo;
	// 合同签署日From
	private Date contractDateFrom;
	// 合同有效期To
	private Date contractExpiredDateTo;
	// 合同有效期From
	private Date contractExpiredDateFrom;
	// 长协重量To
	private BigDecimal quantityTo;
	// 长协重量From
	private BigDecimal quantityFrom;
	// 计重单位
	private Item quantityUnit;
	// 实际买家/等同效力方
	private Company regardAs;

	private String counterpartyRef;

	private String additionalRemarks;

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

	public String getLtContractRef() {
		return ltContractRef;
	}

	public void setLtContractRef(String ltContractRef) {
		this.ltContractRef = ltContractRef;
	}

	public CompanyTeam getIntBu() {
		return intBu;
	}

	public void setIntBu(CompanyTeam intBu) {
		this.intBu = intBu;
	}

	public Company getCounterparty() {
		return counterparty;
	}

	public void setCounterparty(Company counterparty) {
		this.counterparty = counterparty;
	}

	public ContractStatus getStatus() {
		return status;
	}

	public void setStatus(ContractStatus status) {
		this.status = status;
	}

	public User getTrader() {
		return trader;
	}

	public void setTrader(User trader) {
		this.trader = trader;
	}

	public User getOperator() {
		return operator;
	}

	public void setOperator(User operator) {
		this.operator = operator;
	}

	public Company getBroker() {
		return broker;
	}

	public void setBroker(Company broker) {
		this.broker = broker;
	}

	public Date getContractCreateDateTo() {
		return contractCreateDateTo;
	}

	public void setContractCreateDateTo(Date contractCreateDateTo) {
		this.contractCreateDateTo = contractCreateDateTo;
	}

	public Date getContractCreateDateFrom() {
		return contractCreateDateFrom;
	}

	public void setContractCreateDateFrom(Date contractCreateDateFrom) {
		this.contractCreateDateFrom = contractCreateDateFrom;
	}

	public Date getContractDateTo() {
		return contractDateTo;
	}

	public void setContractDateTo(Date contractDateTo) {
		this.contractDateTo = contractDateTo;
	}

	public Date getContractDateFrom() {
		return contractDateFrom;
	}

	public void setContractDateFrom(Date contractDateFrom) {
		this.contractDateFrom = contractDateFrom;
	}

	public Date getContractExpiredDateTo() {
		return contractExpiredDateTo;
	}

	public void setContractExpiredDateTo(Date contractExpiredDateTo) {
		this.contractExpiredDateTo = contractExpiredDateTo;
	}

	public Date getContractExpiredDateFrom() {
		return contractExpiredDateFrom;
	}

	public void setContractExpiredDateFrom(Date contractExpiredDateFrom) {
		this.contractExpiredDateFrom = contractExpiredDateFrom;
	}

	public BigDecimal getQuantityTo() {
		return quantityTo;
	}

	public void setQuantityTo(BigDecimal quantityTo) {
		this.quantityTo = quantityTo;
	}

	public BigDecimal getQuantityFrom() {
		return quantityFrom;
	}

	public void setQuantityFrom(BigDecimal quantityFrom) {
		this.quantityFrom = quantityFrom;
	}

	public Item getQuantityUnit() {
		return quantityUnit;
	}

	public void setQuantityUnit(Item quantityUnit) {
		this.quantityUnit = quantityUnit;
	}

	public Company getRegardAs() {
		return regardAs;
	}

	public void setRegardAs(Company regardAs) {
		this.regardAs = regardAs;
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

	public void clear() {
		this.ltContractRef = null;
		this.intBu = null;
		this.counterparty = null;
		this.status = null;
		this.trader = null;
		this.operator = null;
		this.broker = null;
		this.contractCreateDateFrom = null;
		this.contractCreateDateTo = null;
		this.contractDateFrom = null;
		this.contractDateTo = null;
		this.contractExpiredDateFrom = null;
		this.contractExpiredDateTo = null;
		this.quantityFrom = null;
		this.quantityTo = null;
		this.quantityUnit = null;
		this.regardAs = null;
		this.counterpartyRef = null;
		this.additionalRemarks = null;
	}
}
