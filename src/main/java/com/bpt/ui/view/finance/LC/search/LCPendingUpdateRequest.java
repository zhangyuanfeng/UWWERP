package com.bpt.ui.view.finance.LC.search;

import java.math.BigDecimal;
import java.util.Date;

import com.bpt.entity.Company;
import com.bpt.entity.Item;

public class LCPendingUpdateRequest {

	private String lcRef;

	private String resourceRef;

	private Date lcDate;

	private Company beneficiary;

	private String imported;

	private Item status;

	private Company issuingBank;

	private BigDecimal lcAmount;

	private BigDecimal lcSettled;

	private Item lcCurrency;

	private Item lcType;

	private Date expiryDate;

	private String operator;

	public String getLcRef() {
		return lcRef;
	}

	public void setLcRef(String lcRef) {
		this.lcRef = lcRef;
	}

	public String getResourceRef() {
		return resourceRef;
	}

	public void setResourceRef(String resourceRef) {
		this.resourceRef = resourceRef;
	}

	public Company getBeneficiary() {
		return beneficiary;
	}

	public void setBeneficiary(Company beneficiary) {
		this.beneficiary = beneficiary;
	}

	public String getImported() {
		return imported;
	}

	public void setImported(String imported) {
		this.imported = imported;
	}

	public Item getStatus() {
		return status;
	}

	public void setStatus(Item status) {
		this.status = status;
	}

	public Company getIssuingBank() {
		return issuingBank;
	}

	public void setIssuingBank(Company issuingBank) {
		this.issuingBank = issuingBank;
	}

	public BigDecimal getLcAmount() {
		return lcAmount;
	}

	public void setLcAmount(BigDecimal lcAmount) {
		this.lcAmount = lcAmount;
	}

	public BigDecimal getLcSettled() {
		return lcSettled;
	}

	public void setLcSettled(BigDecimal lcSettled) {
		this.lcSettled = lcSettled;
	}

	public Item getLcCurrency() {
		return lcCurrency;
	}

	public void setLcCurrency(Item lcCurrency) {
		this.lcCurrency = lcCurrency;
	}

	public Item getLcType() {
		return lcType;
	}

	public void setLcType(Item lcType) {
		this.lcType = lcType;
	}

	public Date getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(Date expiryDate) {
		this.expiryDate = expiryDate;
	}

	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public Date getLcDate() {
		return lcDate;
	}

	public void setLcDate(Date lcDate) {
		this.lcDate = lcDate;
	}

}
