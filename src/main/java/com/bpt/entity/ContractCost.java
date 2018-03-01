package com.bpt.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Item;

/**
 * The persistent class for the contract_cost database table.
 *
 */
@Entity
@Table(name = "contract_cost")
@NamedQuery(name = "ContractCost.findAll", query = "SELECT c FROM ContractCost c")
public class ContractCost implements Serializable, BaseEntity {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private BigDecimal amount;

	private BigDecimal quantity;

	private BigDecimal unit_price;

	@Column(name = "payed_amount")
	private BigDecimal payedAmount;

	@Column(name = "requested_amount")
	private BigDecimal requestedAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cost_type")
	private Item costType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "currency_id")
	private Item currency;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cost_status")
	private Item status;

	@Temporal(TemporalType.DATE)
	private Date date;

	private String detail;

	@Column(name = "quantity_period_name")
	private String quantityPeriodName;

	@Column(name = "parameter_period_name")
	private String parameterPeriodName;

	// bi-directional many-to-one association to Company
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "counterparty_id")
	private Company company;

	// bi-directional many-to-one association to Contract
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contract_id")
	private Contract contract;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "contractresource_id")
	private Contractresource contractresource;

	// 2017-02-14 BE-32
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "create_by")
	private User createBy;

	@Column(name = "create_time")
	private Date createTime;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "update_by")
	private User updateBy;

	@Column(name = "update_time")
	private Date updateTime;

	@Column(name = "quantity_period")
	private Integer quantityPeriod;

	@Column(name = "parameter_period")
	private Integer parameterPeriod;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_term")
	private Item paymentTerm;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "bl_id")
	private Ladingbill bl;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "payment_role")
	private Item paymentRole;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "cost_stage_id")
	private Item costStage;

	@Column(name = "out_database_id")
	private Integer databaseId;

	@Column(name = "out_database_name")
	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

	public ContractCost() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Item getCostType() {
		return costType;
	}

	public void setCostType(Item costType) {
		this.costType = costType;
	}

	public Item getCurrency() {
		return currency;
	}

	public void setCurrency(Item currency) {
		this.currency = currency;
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

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public BigDecimal getPayedAmount() {
		return payedAmount;
	}

	public void setPayedAmount(BigDecimal payedAmount) {
		this.payedAmount = payedAmount;
	}

	public BigDecimal getRequestedAmount() {
		return requestedAmount;
	}

	public void setRequestedAmount(BigDecimal requestedAmount) {
		this.requestedAmount = requestedAmount;
	}

	public Contractresource getContractresource() {
		return contractresource;
	}

	public void setContractresource(Contractresource contractresource) {
		this.contractresource = contractresource;
	}

	public User getCreateBy() {
		return createBy;
	}

	public void setCreateBy(User createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public User getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(User updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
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

	public Item getPaymentTerm() {
		return paymentTerm;
	}

	public void setPaymentTerm(Item paymentTerm) {
		this.paymentTerm = paymentTerm;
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

	public BigDecimal getQuantity() {
		return quantity;
	}

	public void setQuantity(BigDecimal quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getUnit_price() {
		return unit_price;
	}

	public void setUnit_price(BigDecimal unit_price) {
		this.unit_price = unit_price;
	}

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}

	public Item getPaymentRole() {
		return paymentRole;
	}

	public void setPaymentRole(Item paymentRole) {
		this.paymentRole = paymentRole;
	}

	public Item getCostStage() {
		return costStage;
	}

	public void setCostStage(Item costStage) {
		this.costStage = costStage;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractCost other = (ContractCost) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	@Override
	public boolean entityEqual(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractCost other = (ContractCost) obj;
		if (amount == null) {
			if (other.amount != null)
				return false;
		} else if (!amount.equals(other.amount))
			return false;
		if (bl == null) {
			if (other.bl != null)
				return false;
		} else if (!bl.equals(other.bl))
			return false;
		if (company == null) {
			if (other.company != null)
				return false;
		} else if (!company.equals(other.company))
			return false;
		if (contract == null) {
			if (other.contract != null)
				return false;
		} else if (!contract.equals(other.contract))
			return false;
		if (contractresource == null) {
			if (other.contractresource != null)
				return false;
		} else if (!contractresource.equals(other.contractresource))
			return false;
		if (costType == null) {
			if (other.costType != null)
				return false;
		} else if (!costType.equals(other.costType))
			return false;
		if (createBy == null) {
			if (other.createBy != null)
				return false;
		} else if (!createBy.equals(other.createBy))
			return false;
		if (createTime == null) {
			if (other.createTime != null)
				return false;
		} else if (!createTime.equals(other.createTime))
			return false;
		if (currency == null) {
			if (other.currency != null)
				return false;
		} else if (!currency.equals(other.currency))
			return false;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (detail == null) {
			if (other.detail != null)
				return false;
		} else if (!detail.equals(other.detail))
			return false;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		if (parameterPeriod == null) {
			if (other.parameterPeriod != null)
				return false;
		} else if (!parameterPeriod.equals(other.parameterPeriod))
			return false;
		if (parameterPeriodName == null) {
			if (other.parameterPeriodName != null)
				return false;
		} else if (!parameterPeriodName.equals(other.parameterPeriodName))
			return false;
		if (payedAmount == null) {
			if (other.payedAmount != null)
				return false;
		} else if (!payedAmount.equals(other.payedAmount))
			return false;
		if (paymentTerm == null) {
			if (other.paymentTerm != null)
				return false;
		} else if (!paymentTerm.equals(other.paymentTerm))
			return false;
		if (quantity == null) {
			if (other.quantity != null)
				return false;
		} else if (!quantity.equals(other.quantity))
			return false;
		if (quantityPeriod == null) {
			if (other.quantityPeriod != null)
				return false;
		} else if (!quantityPeriod.equals(other.quantityPeriod))
			return false;
		if (quantityPeriodName == null) {
			if (other.quantityPeriodName != null)
				return false;
		} else if (!quantityPeriodName.equals(other.quantityPeriodName))
			return false;
		if (requestedAmount == null) {
			if (other.requestedAmount != null)
				return false;
		} else if (!requestedAmount.equals(other.requestedAmount))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (unit_price == null) {
			if (other.unit_price != null)
				return false;
		} else if (!unit_price.equals(other.unit_price))
			return false;
		if (updateBy == null) {
			if (other.updateBy != null)
				return false;
		} else if (!updateBy.equals(other.updateBy))
			return false;
		if (updateTime == null) {
			if (other.updateTime != null)
				return false;
		} else if (!updateTime.equals(other.updateTime))
			return false;
		if (databaseId == null) {
			if (other.databaseId != null)
				return false;
		} else if (!databaseId.equals(other.databaseId))
			return false;
		if (databaseName == null) {
			if (other.databaseName != null)
				return false;
		} else if (!databaseName.equals(other.databaseName))
			return false;
		return true;
	}

}