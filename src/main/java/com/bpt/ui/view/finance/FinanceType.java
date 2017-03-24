package com.bpt.ui.view.finance;

import com.bpt.ui.view.finance.payment.PayMentView;
import com.bpt.ui.view.finance.receivepayment.ReceivePayMent;
import com.bpt.ui.view.finance.LC.LCFinanceView;
import com.bpt.ui.view.finance.noticeofarrival.QueryContractByLCView;
import com.bpt.ui.view.finance.tr.TrustReceiptView;

public enum FinanceType {
	TRUST_RECEIPT("Trust Receipt", TrustReceiptView.TRUST_RECEIPT_VIEW, "Trust Receipt..."),
	PAYMENT_VIEW("PayMent",PayMentView.PAYMENT_VIEW,"PayMent"),
	FINANCE_LC_VIEW("LC", LCFinanceView.FINANCE_LC_VIEW, "L/C Book"),
	RECEIVE_PAYMENT("Receive PayMent",ReceivePayMent.RECEIVEPAYMENT_VIEW,"Create a payment"),
	NOTICE_OF_ARRIVAL("Notice of arrival",QueryContractByLCView.QUERYCONTRACTBYLC_VIEW,"Notice of arrival");
	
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
