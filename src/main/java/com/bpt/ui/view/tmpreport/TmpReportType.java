package com.bpt.ui.view.tmpreport;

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

public enum TmpReportType {

	INVENTORY_VIEW("Inventory",InventoryView.INVENTORY_VIEW,"Inventory Report"),
	WEEKLY_SUMMARY_VIEW("WeeklySummary", WeeklySummaryView.WEEKLY_SUMMARY_VIEW, "WeeklySummary Report"),
	BALANCEPAYMENT_VIEW("BalancePayment", BalancePaymentView.BALANCEPAYMENT_VIEW, "BalancePayment Report"),
	BALANCE_PAYMENT_SUMMARY_VIEW("BalancePaymentSummary", BalancePaymentSummaryView.BALANCE_PAYMENT_SUMMARY_VIEW, "BalancePaymentSummary Report"),
	WEEKLY_PAYMENT_VIEW("WeeklyPayment", WeeklyPaymentView.WEEKLY_PAYMENT_VIEW, "WeeklyPayment Report"),
	OPERATION_VIEW("Operation", OperationView.OPERATION_VIEW, "Operation Report"),
	PSU_Purchse_VIEW("PSU-Purchse", PurchaseView.PURCHASE_VIEW, "PSU-Purchse Report"),
	PSU_Sales_VIEW("PSU-Sales", SalesView.SALES_VIEW, "PSU-Sales Report");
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

	private TmpReportType(String module, String viewName, String description) {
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