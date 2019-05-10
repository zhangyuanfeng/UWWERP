package com.bpt.ui.view.derivative;

import com.bpt.ui.view.derivative.action.DerivativeActionView;
import com.bpt.ui.view.derivative.commoditymarketvalue.CommodityMarketValueView;
import com.bpt.ui.view.derivative.derivativeBalance.DerivativeBalanceManageView;
import com.bpt.ui.view.derivative.derivativeProductPrice.DerivativeProductPriceManageView;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionExcelView;
import com.bpt.ui.view.derivative.derivativeTransaction.DerivativeTransactionManageView;
import com.bpt.ui.view.derivative.teamPorfit.DerivativeTeamProfitView;
import com.bpt.ui.view.derivative.trust.DerivativeTrustView;
import com.bpt.ui.view.report.CompanyRisk.CompanyRiskReportView;
import com.bpt.ui.view.report.CompanyRisk.CompanyTraderReportView;
import com.bpt.ui.view.report.ContractExecute.ContractExecuteView;
import com.bpt.ui.view.report.FinalCostImport.FianlCostExportView;
import com.bpt.ui.view.report.FinalCostImport.FianlCostImportView;
import com.bpt.ui.view.report.Position.PositionView;
import com.bpt.ui.view.report.RiskResource.RiskResourceView;
import com.bpt.ui.view.report.pnl.PNLView;

public enum DerivativeType {

	DERIVATIVE_TRANSACTION_EXCEL("每日期货交易", DerivativeTransactionExcelView.DERIVATIVE_TRANSACTION_EXCEL_VIEW,
			"每日期货交易数据Excel导入、模版"),
	TSI_SWAP_EXCEL("每日期货交易数据查询", DerivativeTransactionManageView.DERIVATIVE_TRANSACTION_MANAGE_VIEW, "每日期货交易数据查询"),
	TSI_SWAP_MANAGE("每日期货交易账户数据查询",DerivativeBalanceManageView.DERIVATIVE_BALANCE_MANAGE_VIEW,"每日期货交易账户数据查询"),
	TRSUT_MANAGE("基金损益表",DerivativeTrustView.DERIVATIVE_TRUST_VIEW,"基金损益表"),
	DERIVATIVE_PRODUCT_PRICE("期货价格查询",DerivativeProductPriceManageView.DERIVATIVE_PRODUCT_PRICE_MANAGE_VIEW,"期货价格查询"),
	//DERIVATIVE_ACTION("每日期货交易账户结算",DerivativeActionView.DERIVATIVE_ACTION_VIEW,"每日期货交易账户结算"),
	COMMODITY_MARKET_VALUE("商品市值公式", CommodityMarketValueView.COMMODITY_MARKET_VALUE_VIEW, "商品市值公式"),
	PNL_VIEW("PNL", PNLView.PNL_VIEW, "利润表"),
	Position_VIEW("Position Report", PositionView.POSITION_VIEW, "头寸表"),
	ContractExecute_VIEW("Contract Execute Report", ContractExecuteView.ContractExecuteView, "合同执行表"),
	RiskResource_View("ResourceReport", RiskResourceView.RiskResourceView, "资源表"),
	TeamProfit_View("TeamProfitReport", DerivativeTeamProfitView.DERIVATIVE_TRUST_VIEW, "团队损益表"),
	FinalCost_View("FinalCostReport", FianlCostImportView.FianlCost_Import_VIEW , "进口尾款表"),
	FinalCostExport_View("FinalCostExportReport", FianlCostExportView.FianlCost_Export_VIEW , "出口尾款表"),
	CompanyRiskReport_View("Company Risk Report", CompanyRiskReportView.CompanyRiskReportView , "客户履约情况表"),
	CompanyTraderReport_View("Company Trader Report", CompanyTraderReportView.CompanyTraderReportView , "客户信息表");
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

	private DerivativeType(String module, String viewName, String description) {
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
