package com.bpt.ui.view.derivative.derivativeTransaction;

import java.util.Date;

public class DerivativeTransactionRequest {

	private Integer accountId;
	private Integer futureGroupId;
	private Integer productId;
	private Date tradeDateStart;
	private Date tradeDateEnd;
	public Integer getAccountId() {
		return accountId;
	}
	public void setAccountId(Integer accountId) {
		this.accountId = accountId;
	}
	public Integer getFutureGroupId() {
		return futureGroupId;
	}
	public void setFutureGroupId(Integer futureGroupId) {
		this.futureGroupId = futureGroupId;
	}
	public Integer getProductId() {
		return productId;
	}
	public void setProductId(Integer productId) {
		this.productId = productId;
	}
	public Date getTradeDateStart() {
		return tradeDateStart;
	}
	public void setTradeDateStart(Date tradeDateStart) {
		this.tradeDateStart = tradeDateStart;
	}
	public Date getTradeDateEnd() {
		return tradeDateEnd;
	}
	public void setTradeDateEnd(Date tradeDateEnd) {
		this.tradeDateEnd = tradeDateEnd;
	}
}
