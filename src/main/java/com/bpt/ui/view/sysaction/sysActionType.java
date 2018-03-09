package com.bpt.ui.view.sysaction;

import com.bpt.ui.view.derivative.action.DerivativeActionView;
import com.bpt.ui.view.report.BalancePayment.BalancePaymentView;
import com.bpt.ui.view.report.BalancePaymentSummary.BalancePaymentSummaryView;
import com.bpt.ui.view.report.CostExport.CostExportView;
import com.bpt.ui.view.report.CostImport.CostImportView;
import com.bpt.ui.view.report.Index.IndexView;
import com.bpt.ui.view.report.Inventory.InventoryView;
import com.bpt.ui.view.report.InvoiceExport.InvoiceExportView;
import com.bpt.ui.view.report.InvoiceImport.InvoiceImportView;
import com.bpt.ui.view.report.LCforcast.ExportLCForecastView;
import com.bpt.ui.view.report.LCforcast.ImportLCForecastView;
import com.bpt.ui.view.report.Offer.OfferView;
import com.bpt.ui.view.report.Operation.OperationView;
import com.bpt.ui.view.report.OutstandingPayment.OutstandingExportPaymentView;
import com.bpt.ui.view.report.OutstandingPayment.OutstandingImportPaymentView;
import com.bpt.ui.view.report.PSU_Purchase.PurchaseView;
import com.bpt.ui.view.report.PSU_Sales.SalesView;
import com.bpt.ui.view.report.Position.PositionView;
import com.bpt.ui.view.report.Resource.ResourceView;
import com.bpt.ui.view.report.SettlementExport.SettlementExportView;
import com.bpt.ui.view.report.SettlementImport.SettlementImportView;
import com.bpt.ui.view.report.WeeklyPayment.WeeklyPaymentView;
import com.bpt.ui.view.report.WeeklySummary.WeeklySummaryView;
import com.bpt.ui.view.report.pnl.PNLView;
import com.bpt.ui.view.report.remindtask.RemindTaskView;

public enum sysActionType {

	DERIVATIVE_ACTION("每日期货交易账户结算",DerivativeActionView.DERIVATIVE_ACTION_VIEW,"每日期货交易账户结算");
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

	private sysActionType(String module, String viewName, String description) {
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