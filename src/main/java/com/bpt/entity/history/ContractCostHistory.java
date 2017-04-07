package com.bpt.entity.history;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractCost;

import java.util.Date;

/**
 * The persistent class for the contract_cost database table.
 * 
 */
@Entity
@Table(name = "contract_cost_history")
public class ContractCostHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double amount;

	private Double quantity;

	private Double unit_price;

	@Column(name = "payed_amount")
	private Double payedAmount;

	@Column(name = "requested_amount")
	private Double requestedAmount;

	@Column(name = "cost_type")
	private Integer costTypeId;

	@Column(name = "currency_id")
	private Integer currencyId;

	@Column(name = "cost_status")
	private Integer statusId;

	@Temporal(TemporalType.DATE)
	private Date date;

	private String detail;

	@Column(name = "quantity_period_name")
	private String quantityPeriodName;

	@Column(name = "parameter_period_name")
	private String parameterPeriodName;

	@Column(name = "counterparty_id")
	private Integer companyId;

	@Column(name = "contract_id")
	private Integer contractId;

	@Column(name = "contractresource_id")
	private Integer contractresourceId;

	@Column(name = "create_by")
	private Integer createBy;

	@Column(name = "create_time")
	private Date createTime;

	@Column(name = "update_by")
	private Integer updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "quantity_period")
	private Integer quantityPeriod;

	@Column(name = "parameter_period")
	private Integer parameterPeriod;

	@Column(name = "payment_term")
	private Integer paymentTermId;

	@Column(name = "bl_id")
	private Integer blId;

	@Column(name = "contract_cost_id")
	private Integer contractCostId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public Double getQuantity() {
		return quantity;
	}

	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}

	public Double getUnit_price() {
		return unit_price;
	}

	public void setUnit_price(Double unit_price) {
		this.unit_price = unit_price;
	}

	public Double getPayedAmount() {
		return payedAmount;
	}

	public void setPayedAmount(Double payedAmount) {
		this.payedAmount = payedAmount;
	}

	public Double getRequestedAmount() {
		return requestedAmount;
	}

	public void setRequestedAmount(Double requestedAmount) {
		this.requestedAmount = requestedAmount;
	}

	public Integer getCostTypeId() {
		return costTypeId;
	}

	public void setCostTypeId(Integer costTypeId) {
		this.costTypeId = costTypeId;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getStatusId() {
		return statusId;
	}

	public void setStatusId(Integer statusId) {
		this.statusId = statusId;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public String getQuantityPeriodName() {
		return quantityPeriodName;
	}

	public void setQuantityPeriodName(String quantityPeriodName) {
		this.quantityPeriodName = quantityPeriodName;
	}

	public String getParameterPeriodName() {
		return parameterPeriodName;
	}

	public void setParameterPeriodName(String parameterPeriodName) {
		this.parameterPeriodName = parameterPeriodName;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public Integer getContractId() {
		return contractId;
	}

	public void setContractId(Integer contractId) {
		this.contractId = contractId;
	}

	public Integer getContractresourceId() {
		return contractresourceId;
	}

	public void setContractresourceId(Integer contractresourceId) {
		this.contractresourceId = contractresourceId;
	}

	public Integer getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Integer createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Integer getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Integer updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Integer getQuantityPeriod() {
		return quantityPeriod;
	}

	public void setQuantityPeriod(Integer quantityPeriod) {
		this.quantityPeriod = quantityPeriod;
	}

	public Integer getParameterPeriod() {
		return parameterPeriod;
	}

	public void setParameterPeriod(Integer parameterPeriod) {
		this.parameterPeriod = parameterPeriod;
	}

	public Integer getPaymentTermId() {
		return paymentTermId;
	}

	public void setPaymentTermId(Integer paymentTermId) {
		this.paymentTermId = paymentTermId;
	}

	public Integer getBlId() {
		return blId;
	}

	public void setBlId(Integer blId) {
		this.blId = blId;
	}

	public Integer getContractCostId() {
		return contractCostId;
	}

	public void setContractCostId(Integer contractCostId) {
		this.contractCostId = contractCostId;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public Integer getUpdateUserId() {
		return updateUserId;
	}

	public void setUpdateUserId(Integer updateUserId) {
		this.updateUserId = updateUserId;
	}

	public Date getUpdateDate() {
		return updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Integer getOperationType() {
		return operationType;
	}

	public void setOperationType(Integer operationType) {
		this.operationType = operationType;
	}

	@Override
	public void paste(Object obj) {
		ContractCost contractCost = (ContractCost) obj;
		this.contractCostId = contractCost.getId();
		this.amount = contractCost.getAmount();
		if (contractCost.getBl() != null) {
			this.blId = contractCost.getBl().getId();
		} else {
			this.blId = null;
		}
		if (contractCost.getCompany() != null) {
			this.companyId = contractCost.getCompany().getId();
		} else {
			this.companyId = null;
		}
		if (contractCost.getContract() != null) {
			this.contractId = contractCost.getContract().getId();
		} else {
			this.contractId = null;
		}
		this.contractresourceId = contractCost.getId();
		if (contractCost.getCostType() != null) {
			this.costTypeId = contractCost.getCostType().getId();
		} else {
			this.costTypeId = null;
		}
		if (contractCost.getCreateBy() != null) {
			this.createBy = contractCost.getCreateBy().getId();
		} else {
			this.createBy = null;
		}
		this.createTime = contractCost.getCreateTime();
		if (contractCost.getCurrency() != null) {
			this.currencyId = contractCost.getCurrency().getId();
		} else {
			this.currencyId = null;
		}
		this.date = contractCost.getDate();
		this.detail = contractCost.getDetail();
		this.parameterPeriod = contractCost.getParameterPeriod();
		this.parameterPeriodName = contractCost.getParameterPeriodName();
		this.payedAmount = contractCost.getPayedAmount();
		if (contractCost.getPaymentTerm() != null) {
			this.paymentTermId = contractCost.getPaymentTerm().getId();
		} else {
			this.paymentTermId = null;
		}
		this.quantity = contractCost.getQuantity();
		this.quantityPeriod = contractCost.getQuantityPeriod();
		this.quantityPeriodName = contractCost.getQuantityPeriodName();
		this.requestedAmount = contractCost.getRequestedAmount();
		if (contractCost.getStatus() != null) {
			this.statusId = contractCost.getStatus().getId();
		} else {
			this.statusId = null;
		}
		this.unit_price = contractCost.getUnit_price();
		if (contractCost.getUpdateBy() != null) {
			this.updateBy = contractCost.getUpdateBy().getId();
		} else {
			this.updateBy = null;
		}
		this.updateTime = contractCost.getUpdateTime();
	}

}