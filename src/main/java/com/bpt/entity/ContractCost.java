package com.bpt.entity;

import java.io.Serializable;
import javax.persistence.*;
import java.util.Date;


/**
 * The persistent class for the contract_cost database table.
 * 
 */
@Entity
@Table(name="contract_cost")
@NamedQuery(name="ContractCost.findAll", query="SELECT c FROM ContractCost c")
public class ContractCost implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	private Double amount;
	
	private Double quantity;
	
	private Double unit_price;
	
	@Column(name="payed_amount")
	private Double payedAmount;
	
	@Column(name="requested_amount")
	private Double requestedAmount;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="cost_type")
	private Item costType;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="currency_id")
	private Item currency;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="cost_status")
	private Item status;

	@Temporal(TemporalType.DATE)
	private Date date;

	private String detail;
	
	@Column(name="quantity_period_name")
	private String quantityPeriodName;
	
	@Column(name="parameter_period_name")
	private String parameterPeriodName;

	//bi-directional many-to-one association to Company
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="counterparty_id")
	private Company company;

	//bi-directional many-to-one association to Contract
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="contract_id")
	private Contract contract;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="contractresource_id")
	private Contractresource contractresource;
	
	// 2017-02-14 BE-32
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="create_by")
	private User createBy;
	
	@Column(name="create_time")
	private Date createTime;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="update_by")
	private User updateBy;
	
	@Column(name="update_time")
	private Date updateTime;
	
	@Column(name="quantity_period")
	private Integer quantityPeriod;
	
	@Column(name="parameter_period")
	private Integer parameterPeriod;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="payment_term")
	private Item  paymentTerm;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="bl_id")
	private Ladingbill  bl;

	public ContractCost() {
	}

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

	public Ladingbill getBl() {
		return bl;
	}

	public void setBl(Ladingbill bl) {
		this.bl = bl;
	}	
	
	
}