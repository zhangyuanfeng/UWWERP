package com.bpt.ui.view.physical;

import com.bpt.ui.view.physical.Contract.ContractSummaryView;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.Cost.CostView;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceView;
import com.bpt.ui.view.physical.Contract.LC.LCView;
import com.bpt.ui.view.physical.Contract.NoticeOfArrival.NoticePaymentArrivalView;
import com.bpt.ui.view.physical.Contract.Payment.PaymentView;
import com.bpt.ui.view.physical.Contract.blpool.ContractBLPoolView;
import com.bpt.ui.view.physical.Contract.confirmpayment.ConfirmPaymentView;
import com.bpt.ui.view.physical.Contract.needingLC.NeedingLCContractView;
import com.bpt.ui.view.physical.Contract.notPreInsured.NotPreInsuredContractView;
import com.bpt.ui.view.physical.Contract.resource.ResourceNotFinalInvoiceView;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnBLView;
import com.bpt.ui.view.physical.Contract.returnbl.ReturnedBLView;
import com.bpt.ui.view.physical.Contract.unsigned.UnsignedContractView;
import com.bpt.ui.view.physical.Contract.vesselMovement.ResourceVesselMovementView;
import com.bpt.ui.view.physical.insurance.InsuranceMainView;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.bpt.ui.view.physical.intention.OfferSummaryView;
import com.bpt.ui.view.physical.longTermContract.LongTermContractView;
import com.bpt.ui.view.physical.noticeofdebet.NoticeDebetView;

/**
 * Excel类型
 * 
 * @author 宋永
 *
 */
public enum PhysicalType {

//	ELEMENTDATA_HISTORY("指数", ElementDataView.ElementData_VIEW, "历史指数值"),
	LONGTERMCONTRACT_VIEW("Long Term Contract",LongTermContractView.LONGTERMCONTRACT_VIEW,"Long Term Contract Book"),
	CONTRACTiNTENTION_VIEW("Offer",IntentionView.INTENTION_VIEW,"Offer Book"),
	CONTRACT_VIEW("Contract", ContractView.CONTRACT_VIEW, "Contract Book"),
	CONTRACT_SUMMARY_VIEW("Contract Summary", ContractSummaryView.CONTRACT_SUMMARY_VIEW, "Contract Summary Book"),
	RESOURCE_NOT_FINAL_INVOICE_VIEW("Resource Not Final Invoice", ResourceNotFinalInvoiceView.RESOURCE_NOT_FINAL_INVOICE_VIEW , "Resource Not Final Invoice Book"),
	OFFER_SUMMARY_VIEW("Offer Summary", OfferSummaryView.OFFER_SUMMARY_VIEW, "Offer Summary Book"),
	COST_VIEW("Cost", CostView.CONTRACTCOST_VIEW, "Cost Book"),
	LC_VIEW("LC", LCView.LC_VIEW, "LC Book"),
	INVOICE_VIEW("Invoice", InvoiceView.INVOICE_VIEW, "Invoice Book"),
	PAYMENT_VIEW("Payment", PaymentView.PAYMENT_VIEW, "Payment Book"),
	CONFIRMPAYMENT_VIEW("Fund Received", ConfirmPaymentView.CONFIRMPAYMENT_VIEW, "Fund Received Book"),
	NOTICEDEBET_VIEW("Issued DN", NoticeDebetView.NOTICEDEBET_VIEW, "Issued DN Book"),

//	CONFIRMPREINSURANCE_VIEW("Confirm Pre-Insurance", ConfirmPreInsuranceView.CONFIRMPREINSURANCE_VIEW, "Confirm Pre-Insurance Book"),
	INSURANCE_VIEW("Insurance", InsuranceMainView.INSURANCEMAIN_VIEW, "Insurance Book"),
	NOTICEOFARRIVAL_VIEW("NoticeArrival", NoticePaymentArrivalView.NOTICEPAYMENTARRIVAL_VIEW, "Notice Arrival"),
	CONTRACT_BL_POOL_VIEW("Contract BL Pool", ContractBLPoolView.CONTRACT_BL_POLL_VIEW, "Contract BL Pool"),
	RETURN_BL_VIEW("OBL Return", ReturnBLView.RETURN_BL_VIEW, "OBL Return Book"),
	RETURNED_BL_VIEW("OBL Returned", ReturnedBLView.RETURNED_BL_VIEW, "OBL Returned Book"),
	//PARAMETER_VIEW("Parameter", ParameterView.PARAMETER_VIEW, "Parameter Book"),
	UNSIGNED_CONTRACT_VIEW("Un-Sign Contract", UnsignedContractView.UNSIGNED_CONTRACT_VIEW, "Un-Sign Contract Book"),
	NEEDING_LC_CONTRACT_VIEW("Contract Needing  the LC", NeedingLCContractView.NEEDING_LC_CONTRACT_VIEW, "Contract Needing the LC Book"),

	NOT_PRE_INSURED_CONTRACT_VIEW("Not Pre-insured Contract", NotPreInsuredContractView.NOT_PRE_INSURED_CONTRACT_VIEW, "Not Pre-insured Contract Book"),

	VESSEL_MOVEMENT_VIEW("Vessel Movement", ResourceVesselMovementView.VESSEL_MOVEMENT_VIEW, "Vessel Movement Book");

	//AMENDCONTRACT_VIEW("Past Contract", PostContractView.POSTCONTRACT_VIEW, "Past Contract Book");//合同补录功能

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

	private PhysicalType(String module, String viewName, String description) {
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
