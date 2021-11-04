package com.bpt.ui.view.excel;

import com.bpt.ui.view.excel.market.MarketElementExcelView;
import com.bpt.ui.view.excel.market.MarketElementManageView;
import com.bpt.ui.view.excel.market.approval.MarketElementTmpApproval;
import com.bpt.ui.view.excel.market.summary.MarketElementSummaryView;
import com.bpt.ui.view.excel.nimarketvalue.NiMarketValueView;
import com.bpt.ui.view.excel.rmbHKD.RMBHKDManageView;
import com.bpt.ui.view.excel.rmbUSD.RMBUSDManageView;
import com.bpt.ui.view.excel.tradeRecord.TradeRecordCNView;
import com.bpt.ui.view.excel.tradeRecord.TradeRecordUSView;
import com.bpt.ui.view.excel.tradeinfo.TradeInfoDailyReport;
import com.bpt.ui.view.excel.tradeinfo.TradeInfoExcelView;
import com.bpt.ui.view.excel.tradeinfo.TradeInfoRGLSellReport;
import com.bpt.ui.view.excel.tsiSwap.TsiSwapExcelView;
import com.bpt.ui.view.excel.tsiSwap.TsiSwapManageView;
import com.bpt.ui.view.report.Index.IndexView;
import com.bpt.ui.view.report.MonthIndex.MonthIndexView;
import com.bpt.ui.view.report.swapReport.SwapReportView;

public enum ExcelType {

	MARKET_EXCEL("市场数据导入", MarketElementExcelView.MARKET_ELEMENT_EXCEL_VIEW, "市场数据Excel导入、模版"),
	MARKET_APPROVAL("市场数据审批", MarketElementTmpApproval.MARK_ETELEMENT_TMP_APPROVAL,"市场数据审批"),
    MARKET_MANAGE("市场数据查询", MarketElementManageView.MARKET_ELEMENT_MANAGE_VIEW,"市场数据查询"),
	MARKET_SUMMARY("市场数据摘要", MarketElementSummaryView.MARKET_ELEMENT__VIEW,"市场数据摘要"),
	TSI_SWAP_EXCEL("掉期价格数据导入", TsiSwapExcelView.TSI_SWAP_EXCEL_VIEW, "掉期价格数据Excel导入、模版"),
	TSI_SWAP_MANAGE("掉期价格数据查询",TsiSwapManageView.TSI_SWAP_EXCEL_MANAGE_VIEW,"掉期价格数据查询"),
	//TSI_SWAP_REPROT("历史掉期价格数据查询",SwapReportView.SwapReportView,"历史掉期价格数据查询"),
	INDEX_VIEW("市场指数报表", IndexView.INDEX_VIEW, "市场指数报表"),
	MONTH_INDEX_VIEW("市场指数月均报表", MonthIndexView.MONTH_INDEX_VIEW, "市场指数月均报表"),
	RMB_USD_MANAGE("美元外汇数据查询",RMBUSDManageView.RMB_USD_EXCEL_MANAGE_VIEW,"美元外汇数据查询"),
	RMB_HKD_MANAGE("港元外汇数据查询",RMBHKDManageView.RMB_HKD_EXCEL_MANAGE_VIEW,"港元外汇数据查询"),
	TradeRecordCN("人民币交易数据查询",TradeRecordCNView.TradeRecordCN_VIEW,"人民币交易数据查询"),
	TradeRecordUS("美元交易数据查询",TradeRecordUSView.TradeRecordUS_VIEW,"美元交易数据查询"),
	NI_MKT_MANAGE("镍矿市场数据管理",NiMarketValueView.NI_MARKET_VALUE_VIEW,"镍矿市场数据管理"),
	TRADE_INFO("集团交易数据导入",TradeInfoExcelView.TRADEINFO_EXCEL_VIEW,"集团交易数据导入"),
	TRADE_INFO_REPORT("集团交易数据查询",TradeInfoDailyReport.RMB_TRADEINFO_REPORT,"集团交易数据查询"),
	RGLTRADE_INFO_REPORT("销售集团数据查询",TradeInfoRGLSellReport.RMBRGL_TRADEINFO_REPORT,"销售集团数据查询");	
	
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
