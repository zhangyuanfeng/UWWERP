package com.bpt.ui.view.derivative.derivativeProductPrice.search;

import java.util.Date;

import com.bpt.entity.DerivativeProduct;

public class DerivativeProductPriceRequest {

	private Date tradeDateStart;
	private Date tradeDateEnd;
	
	private DerivativeProduct product;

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

	public DerivativeProduct getProduct() {
		return product;
	}

	public void setProduct(DerivativeProduct product) {
		this.product = product;
	}
}
