package com.bpt.entity.history;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.bpt.aop.history.BaseEntityHistory;
import com.bpt.entity.ContractPaymentDetail;

/**
 * The persistent class for the company database table.
 * 
 */
@Entity
@Table(name = "contract_payment_detail_history")
public class ContractPaymentDetailHistory implements BaseEntityHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(unique = true, nullable = false)
	private Integer id;

	@Column(name = "payment_id")
	private Integer paymentId;

	@Column(name = "contract_invoice_id")
	private Integer contractInvoiceId;

	private BigDecimal amount;

	@Column(name = "currency")
	private Integer currencyId;

	@Column(name = "contract_payment_detail_id")
	private Integer contractPaymentDetailId;

	private Integer version;

	@Column(name = "update_user_id")
	private Integer updateUserId;

	@Column(name = "update_date")
	private Date updateDate;

	@Column(name = "operation_type")
	private Integer operationType;

	public ContractPaymentDetailHistory() {
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(Integer paymentId) {
		this.paymentId = paymentId;
	}

	public Integer getContractInvoiceId() {
		return contractInvoiceId;
	}

	public void setContractInvoiceId(Integer contractInvoiceId) {
		this.contractInvoiceId = contractInvoiceId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Integer getCurrencyId() {
		return currencyId;
	}

	public void setCurrencyId(Integer currencyId) {
		this.currencyId = currencyId;
	}

	public Integer getContractPaymentDetailId() {
		return contractPaymentDetailId;
	}

	public void setContractPaymentDetailId(Integer contractPaymentDetailId) {
		this.contractPaymentDetailId = contractPaymentDetailId;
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
		ContractPaymentDetail contractPaymentDetail = (ContractPaymentDetail) obj;
		this.contractPaymentDetailId = contractPaymentDetail.getId();
		if (contractPaymentDetail.getContractInvoice() != null) {
			this.contractInvoiceId = contractPaymentDetail.getContractInvoice().getId();
		} else {
			this.contractInvoiceId = null;
		}
		this.amount = contractPaymentDetail.getAmount();
		if (contractPaymentDetail.getCurrency() != null) {
			this.currencyId = contractPaymentDetail.getCurrency().getId();
		} else {
			this.currencyId = null;
		}
	}

}