package com.bpt.entity.history;

import java.util.Date;

import javax.persistence.*;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractInvoiceDetail;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "contract_invoice_detail_history")
public class ContractInvoiceDetailHistory implements BaseEntityHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@Column(name = "invoice_id")
	private Integer contractInvoiceId;

	@Column(name = "cost_id")
	private Integer contractCostId;

	private Double amount;

	@Column(name = "currency")
	private Integer currencyId;

	@Column(name = "contract_invoice_detail_id")
	private Integer contractInvoiceDetailId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;
	
	private Double percentage;

	public ContractInvoiceDetailHistory() {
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

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public Integer getContractCostId() {
		return contractCostId;
	}

	public void setContractCostId(Integer contractCostId) {
		this.contractCostId = contractCostId;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getContractInvoiceDetailId() {
		return contractInvoiceDetailId;
	}

	public void setContractInvoiceDetailId(Integer contractInvoiceDetailId) {
		this.contractInvoiceDetailId = contractInvoiceDetailId;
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

	public Double getPercentage() {
		return percentage;
	}

	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}

	@Override
	public void paste(Object obj) {
		ContractInvoiceDetail contractInvoiceDetail = (ContractInvoiceDetail) obj;
		this.amount = contractInvoiceDetail.getAmount();
		if (contractInvoiceDetail.getContractCost() != null) {
			this.contractCostId = contractInvoiceDetail.getContractCost().getId();
		} else {
			this.contractCostId = null;
		}
		this.contractInvoiceDetailId = contractInvoiceDetail.getId();
		if (contractInvoiceDetail.getContractInvoice() != null) {
			this.contractInvoiceId = contractInvoiceDetail.getContractInvoice().getId();
		} else {
			this.contractInvoiceId = null;
		}
		if (contractInvoiceDetail.getCurrency() != null) {
			this.currencyId = contractInvoiceDetail.getCurrency().getId();
		} else {
			this.currencyId = null;
		}
		this.percentage = contractInvoiceDetail.getPercentage();
	}

}