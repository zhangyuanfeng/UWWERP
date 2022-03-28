package com.bpt.ui.view.report;

import com.bpt.ui.view.physical.Contract.needingLC.NeedingLCContractView;
import com.bpt.ui.view.report.BalancePayment.ResourcePaymentReportView;
import com.bpt.ui.view.report.CombineCost.CombineCostView;
import com.bpt.ui.view.report.CostExport.AllCostView;
import com.bpt.ui.view.report.CostExport.CostExportView;
import com.bpt.ui.view.report.CostExport.FinalCostView;
import com.bpt.ui.view.report.CostExport.RGLUnsettleView;
import com.bpt.ui.view.report.CostImport.CostImportView;
import com.bpt.ui.view.report.FMGRebate.FMGRebateReportView;
import com.bpt.ui.view.report.Index.IndexView;
import com.bpt.ui.view.report.InvoiceExport.InvoiceExportView;
import com.bpt.ui.view.report.InvoiceImport.InvoiceImportView;
import com.bpt.ui.view.report.LCforcast.ExportLCForecastView;
import com.bpt.ui.view.report.LCforcast.ExportLCPresentView;
import com.bpt.ui.view.report.LCforcast.ImportLCForecastView;
import com.bpt.ui.view.report.MonthIndex.MonthIndexView;
import com.bpt.ui.view.report.Offer.OfferView;
import com.bpt.ui.view.report.OutstandingPayment.DADPInvoiceView;
import com.bpt.ui.view.report.OutstandingPayment.OutstandingExportPaymentView;
import com.bpt.ui.view.report.OutstandingPayment.OutstandingImportPaymentView;
import com.bpt.ui.view.report.OutstandingPayment.OutstandingTTPaymentView;
import com.bpt.ui.view.report.Position.PositionView;
import com.bpt.ui.view.report.Resource.AllResourceView;
import com.bpt.ui.view.report.Resource.AtlasResourceView;
import com.bpt.ui.view.report.Resource.AllResourceRMBView;
import com.bpt.ui.view.report.Resource.ResourceCIQView;
import com.bpt.ui.view.report.Resource.ResourceDebugView;
import com.bpt.ui.view.report.Resource.ResourceParameterView;
import com.bpt.ui.view.report.Resource.ResourceQPView;
import com.bpt.ui.view.report.Resource.ResourceView;
import com.bpt.ui.view.report.RiskResource.InvoiceOverDueView;
import com.bpt.ui.view.report.Resource.RMBBalanceView;
import com.bpt.ui.view.report.Resource.ResourceBalanceView;
import com.bpt.ui.view.report.SettlementExport.SettlementExportView;
import com.bpt.ui.view.report.SettlementImport.SettlementImportView;
import com.bpt.ui.view.report.commodityIndex.CommodityIndexView;
import com.bpt.ui.view.report.lcmanagement.LCManagementView;
import com.bpt.ui.view.report.pnl.MonthlyPNLView;
import com.bpt.ui.view.report.pnl.PNLView;
import com.bpt.ui.view.report.remindtask.CompleteInvoiceTaskView;
import com.bpt.ui.view.report.remindtask.RemindTaskRGLView;
import com.bpt.ui.view.report.remindtask.RemindTaskView;
import com.bpt.ui.view.report.vesselMovement.VesselLaycanReportView;
import com.bpt.ui.view.report.vesselMovement.VesselMovementReportView;
import com.bpt.ui.view.report.workload.WorkLoadReportView;

public enum ReportType {

	//INVENTORY_VIEW("Inventory",InventoryView.INVENTORY_VIEW,"Inventory Report"),
	RESOURCE_VIEW("Resource", ResourceView.RESOURCE_VIEW, "Resource Report"),
	All_RESOURCE_VIEW("All Resource", AllResourceView.AllRESOURCE_VIEW, "All Resource Report"),
	RMB_RESOURCE_VIEW("RMB Balance Resource", RMBBalanceView.RMB_BALANCE_VIEW, "RMB Balance Resource Report"),
	//WEEKLY_SUMMARY_VIEW("WeeklySummary", WeeklySummaryView.WEEKLY_SUMMARY_VIEW, "WeeklySummary Report"),
	//BALANCEPAYMENT_VIEW("BalancePayment", BalancePaymentView.BALANCEPAYMENT_VIEW, "BalancePayment Report"),
	//BALANCE_PAYMENT_SUMMARY_VIEW("BalancePaymentSummary", BalancePaymentSummaryView.BALANCE_PAYMENT_SUMMARY_VIEW, "BalancePaymentSummary Report"),
	//WEEKLY_PAYMENT_VIEW("WeeklyPayment", WeeklyPaymentView.WEEKLY_PAYMENT_VIEW, "WeeklyPayment Report"),
	//OPERATION_VIEW("Operation", OperationView.OPERATION_VIEW, "Operation Report"),
	OFFER_VIEW("Offer", OfferView.OFFER_VIEW, "Offer Report"),
	//PSU_Purchse_VIEW("PSU-Purchse", PurchaseView.PURCHASE_VIEW, "PSU-Purchse Report"),
	//PSU_Sales_VIEW("PSU-Sales", SalesView.SALES_VIEW, "PSU-Sales Report"),
	Settlement_Import_VIEW("Settlement_Import", SettlementImportView.Settlement_Import_VIEW, "Settlement Report-Import"),
	Settlement_Export_VIEW("Settlement_Export", SettlementExportView.Settlement_Export_VIEW, "Settlement Report-Export"),
	Invoice_Import_VIEW("Invoice_Import", InvoiceImportView.InvoiceImport_VIEW, "Invoice Report-Import"),
	Invoice_Export_VIEW("Invoice_Export", InvoiceExportView.InvoiceExport_VIEW, "Invoice Report-Export"),
	Invoice_DADP_VIEW("Invoice_DADP", DADPInvoiceView.DADPINVOICE_VIEW, "DADP Invoice Report"),
	Outstanding_Import_VIEW("Outstanding_Import", OutstandingImportPaymentView.OUTIMPORTPAYMENT_VIEW, "Outstadning Payment Report-Import"),
	Outstanding_Export_VIEW("Outstanding_Export", OutstandingExportPaymentView.OUTEXPORTPAYMENT_VIEW, "Outstadning Payment Report-Export"),
	//ImportLCForecast_VIEW("LCForecast_Import", ImportLCForecastView.ImportLCForecastView_VIEW, "LC Forecast Report-Import"),
	//ExportLCForecast_VIEW("LCForecast_Export", ExportLCForecastView.ExportLCForecastView_VIEW, "LC Forecast Report-Export"),
	REMIND_TASK_VIEW("RemindTask", RemindTaskView.REMIND_TASK_VIEW, "Remind Task Report"),
	RGL_REMIND_TASK_VIEW("RGLRemindTask", RemindTaskRGLView.REMIND_RGLTASK_VIEW, "RGL Remind Task Report"),
	//COMPLETED_INVOICE_VIEW("Completed Inovice", CompleteInvoiceTaskView.REMIND_TASK_VIEW, "Completed Inovice Report"),
	PNL_VIEW("PNL", PNLView.PNL_VIEW, "PNL Report"),
	Monthly_PNL_VIEW("Monthly PNL", MonthlyPNLView.PNL_VIEW, "Monthly PNL Report"),
	Position_VIEW("Position Report", PositionView.POSITION_VIEW, "Position Report"),
	INDEX_VIEW("Index", IndexView.INDEX_VIEW, "Index Report"),
	MONTH_INDEX_VIEW("Month Index", MonthIndexView.MONTH_INDEX_VIEW, "Month Index Report"),
	Cost_Import_VIEW("Cost_Import", CostImportView.Cost_Import_VIEW, "Cost Report-Import"),
	Cost_Export_VIEW("Cost_Export", CostExportView.Cost_Export_VIEW, "Cost Report-Export"),
	COMBINE_COST_VIEW("Combine Cost", CombineCostView.COMBINE_COST_VIEW, "Combine Cost Report"),
	//ISSUANCE_MANAGEMENT_VIEW("L/C Management Report",LCManagementView.ISSUANCE_MANAGEMENT_VIEW,""),
	FINAL_PAYMENT_SUMMARY_VIEW("CP Summary",FinalPaymentSummaryView.FinalPaymentSummary_VIEW,""),
	//LC_PRESENT_VIEW("LC Present Report",ExportLCPresentView.ExportLCPresentView_VIEW,""),
	VESSELMOV_VIEW("Vessel Mov Report",VesselMovementReportView.VesselMovemen_VIEW,""),
	VESSELAYTIME_VIEW("Vessel Laytime Report",VesselLaycanReportView.VesselLaytime_VIEW,""),
	RESOURCECIQ_VIEW("Resource CIQ Report",ResourceCIQView.RESOURCECIQ_VIEW,""),
	RESOURCEPayment_VIEW("Resource Payment Report",ResourcePaymentReportView.ResourcePaymentReport_View,""),
	FINALCOSTREPORT_VIEW("Final Cost Report",FinalCostView.Final_Cost_VIEW,""),
	CONTRACT_NEEDLC_VIEW("Contract NeedLC Report",NeedingLCContractView.NEEDING_LC_CONTRACT_VIEW,""),
	FMGREBATE_VIEW("FMG Rebate Report",FMGRebateReportView.FMGRebateReportView,""),
	INVOICEOVERDUE_VIEW("Invoice Over Due Report",InvoiceOverDueView.InvoiceOverDueView,""),
	UNPAYTTINVOICE_VIEW("Outstanding TT Invoice Report",OutstandingTTPaymentView.OutstandingTTPayment_VIEW,""),
	RESOURCE_QP_VIEW("Resource QP Report",ResourceQPView.RESOURCEQP_VIEW,""),
	RESOURCE_BALANCE_VIEW("Resource Balance Report",ResourceBalanceView.RESOURCEBALANCE_VIEW,""),
	RESOURCE_PARAMETER_VIEW("Iron Resource Parameter Report",ResourceParameterView.RESOURCEPARAMETER_VIEW,""),
	COMMODITY_INDEX_VIEW("Commodity Index Report",CommodityIndexView.COMMODITYINDEX_VIEW,""),
	WORKLOAD_VIEW("Work Load Report",WorkLoadReportView.WORKLOAD_REPORT_VIEW,""),
	All_RESOURCE_RMB_VIEW("All Resource include RMB", AllResourceRMBView.AllRESOURCE_VIEW, "All Resource include RMB Report"),
	ATLAS_RESOURCE_VIEW("Atlas Resource Price Forcast", AtlasResourceView.ATLASRESOURCE_VIEW, "Atlas Resource Price Forcast"),
	RGL_UNSETTLE_VIEW("RGL UnSettle Report", RGLUnsettleView.RGLUnsettleVIEW, "RGL UnSettle Report"),
	ALLCOST_VIEW("All Cost Report", AllCostView.All_Cost_VIEW, "All Cost Report");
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

	private ReportType(String module, String viewName, String description) {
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