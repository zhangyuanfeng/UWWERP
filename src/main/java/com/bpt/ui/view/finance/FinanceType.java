package com.bpt.ui.view.finance;

import com.bpt.ui.view.finance.payment.MakePaymentView;
import com.bpt.ui.view.finance.payment.PaymentSearchView;
import com.bpt.ui.view.finance.receivepayment.ReceivePayMent;
import com.bpt.ui.view.finance.LC.LCFinanceView;
import com.bpt.ui.view.finance.blpool.BLPoolView;
import com.bpt.ui.view.finance.creditusage.BankCreditNewView;
import com.bpt.ui.view.finance.creditusage.BankCreditView;
import com.bpt.ui.view.finance.creditusage.CreditUsageView;
import com.bpt.ui.view.finance.noticeofarrival.NoticeLCArrivalView;
import com.bpt.ui.view.finance.tr.TrRateView;
import com.bpt.ui.view.finance.tr.TrustReceiptView;
import com.bpt.ui.view.physical.Contract.Payment.PaymentView;
import com.bpt.ui.view.report.trReport.TRReportView;

public enum FinanceType {
	TRUST_RECEIPT("Trust Receipt", TrustReceiptView.TRUST_RECEIPT_VIEW, "Trust Receipt..."),
	NAKE_PAYMENT_VIEW("Make Payment",MakePaymentView.PAYMENT_VIEW,"Make a Payment"),
	PAYMENT_VIEW("Payment",PaymentSearchView.PAYMENT_VIEW,"Payment Detail"),
	FINANCE_LC_VIEW("LC Pending Update",LCFinanceView.FINANCE_LC_VIEW, "LC Pending Update"),
	RECEIVE_PAYMENT("Receive PayMent",ReceivePayMent.RECEIVEPAYMENT_VIEW,"Create a payment"),
	Credit_Usage("Credit Usage",CreditUsageView.CREDIT_USAGE_VIEW,"处理trust_receipt"),
	NOTICE_OF_ARRIVAL("Notice of Arrival",NoticeLCArrivalView.NOTICEARRIVAL_VIEW,"Notice of Arrival"),
	BL_POOL("BL Pool",BLPoolView.BL_POOL_VIEW,"BL Pool"),
	TR_DUE("TR Due Date Report",TRReportView.TRReportView,"TR Due Date Report"),
	BANK_CREDIT("Bank Credit Report",BankCreditView.BANKCREDIT_VIEW,"Bank Credit Report"),
	BANK_NEW_CREDIT("New Bank Credit Report",BankCreditNewView.BANKCREDIT_VIEW,"New Bank Credit Report"),
	TRRATTE_CREDIT("TR Rate Report",TrRateView.TR_RATE_VIEW,"TR Rate Report");
	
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

	private FinanceType(final String module, final String viewName, final String description) {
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
