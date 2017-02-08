package com.bpt.ui.view.excel;

import com.bpt.ui.view.excel.derivativeTransaction.DerivativeTransactionExcelView;
import com.bpt.ui.view.excel.market.MarketElementExcelView;

public enum ExcelType {

	MARKET_EXCEL("市场数据", MarketElementExcelView.MARKET_ELEMENT_EXCEL_VIEW, "市场数据Excel导入、模版"),
	DERIVATIVE_TRANSACTION_EXCEL("每日期货交易", DerivativeTransactionExcelView.DERIVATIVE_TRANSACTION_EXCEL_VIEW, "每日期货交易数据Excel导入、模版");

	/**
	 * 模块
	 */
	private final String module;

	/**
	 * 视图名称
	 */
	private final String viewName;

	/**
	 * 描述
	 */
	private final String description;

	private ExcelType(String module, String viewName, String description) {
		this.module = module;
		this.viewName = viewName;
		this.description = description;
	}

	public String getModule() {
		return module;
	}

	public String getViewName() {
		return viewName;
	}

	public String getDescription() {
		return description;
	}
}
