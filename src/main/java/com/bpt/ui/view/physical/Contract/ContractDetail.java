package com.bpt.ui.view.physical.Contract;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.AttachmentBrowseCenter.BrowseCenterView;
import com.bpt.ui.view.physical.Contract.Cost.ContractCostEventView;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.bpt.ui.view.physical.Contract.Insurance.InsuranceView;
import com.bpt.ui.view.physical.Contract.Invoice.ContractInvoiceView;
import com.bpt.ui.view.physical.Contract.LC.ContractDetailLCView;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailMainView;
import com.bpt.ui.view.physical.Contract.Parameter.ContractDetailParameterView;
import com.bpt.ui.view.physical.Contract.Payment.ContractPaymentView;
import com.bpt.ui.view.physical.Contract.PriceCenter.ContractPriceCenterView;
import com.bpt.ui.view.physical.Contract.loi.LoiView;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractDetail.CONTRACT_DETAIL)
public class ContractDetail extends TabSheet implements BaseView {

	public final static String CONTRACT_DETAIL = "contractDetail";

	// private Contract contract;

	private ContractDetailMainView mainSheet;

	private ContractDetailLCView lcSheet;

	private ContractDetailParameterView parameterSheet;

	private ContractDetailEventView contractDetailEventView;

	private ContractCostEventView contractCostView;

	private ContractPaymentView contractPaymentView;

	private ContractInvoiceView contractInvoiceView;

	private ContractPriceCenterView contractPriceCenterView;

	private BrowseCenterView browseCenterView;

	// 2017-02-27 BE-69
	private InsuranceView insuranceView;

	private LoiView loiView;

	public ContractDetail(@Autowired ApplicationContext context) {
		setSizeFull();
		// setCaption("Contract Book");
		addStyleName("erp-tabs2");

		mainSheet = context.getBean(ContractDetailMainView.class);
		addTab(mainSheet);
		contractDetailEventView = context.getBean(ContractDetailEventView.class);
		addTab(contractDetailEventView);
		parameterSheet = context.getBean(ContractDetailParameterView.class);
		addTab(parameterSheet);
		contractPriceCenterView = context.getBean(ContractPriceCenterView.class);
		addTab(contractPriceCenterView);
		contractCostView = context.getBean(ContractCostEventView.class);
		addTab(contractCostView);
		contractPaymentView = context.getBean(ContractPaymentView.class);
		addTab(contractPaymentView);
		contractInvoiceView = context.getBean(ContractInvoiceView.class);
		addTab(contractInvoiceView);
		lcSheet = context.getBean(ContractDetailLCView.class);
		addTab(lcSheet);
		browseCenterView = context.getBean(BrowseCenterView.class);
		addTab(browseCenterView);
		insuranceView = context.getBean(InsuranceView.class);
		addTab(insuranceView);
		loiView = context.getBean(LoiView.class);
		addTab(loiView);
	}

	public void initData(Contract contract) {
		// this.contract = contract;
		mainSheet.initDate(contract);
		this.setSelectedTab(mainSheet);
		this.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {
				// initData(contract) ;
				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if (caption.equals("Main")) {
					mainSheet.initDate(contract);
				}
				if (caption.equals("LC")) {
					lcSheet.initDate(contract);
				}
				if (caption.equals("Parameter")) {
					parameterSheet.initDate(contract);
				}
				if (caption.equals("Contract Cost")) {
					contractCostView.initDate(contract);
				}
				if (caption.equals("Contract Event")) {
					contractDetailEventView.initDate(contract);
				}
				if (caption.equals("Payment")) {
					contractPaymentView.initDate(contract);
				}
				if (caption.equals("Invoice")) {
					contractInvoiceView.initDate(contract);
				}
				if (caption.equals("Price Center")) {
					contractPriceCenterView.initDate(contract);
				}
				if (caption.equals("Attachment Center")) {
					browseCenterView.initDate(contract);
				}
				if (caption.equals("Insurance")) {
					insuranceView.initDate(contract);
				}
				if (caption.equals("LOI")) {
					loiView.initData(contract);
				}
			}
		});

		lcSheet.initDate(contract);
	}

	public void refresh() {
		ContractDetailRefresh districtRefresh = (ContractDetailRefresh) getSelectedTab();
		districtRefresh.refresh();
	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	public ContractDetailMainView getMainSheet() {
		return mainSheet;
	}

	public void setMainSheet(ContractDetailMainView mainSheet) {
		this.mainSheet = mainSheet;
	}

	public ContractDetailLCView getLcSheet() {
		return lcSheet;
	}

	public void setLcSheet(ContractDetailLCView lcSheet) {
		this.lcSheet = lcSheet;
	}

	public ContractDetailEventView getContractDetailEventView() {
		return contractDetailEventView;
	}

	public void setContractDetailEventView(ContractDetailEventView contractDetailEventView) {
		this.contractDetailEventView = contractDetailEventView;
	}

	public LoiView getLoiView() {
		return loiView;
	}

	public void setLoiView(LoiView loiView) {
		this.loiView = loiView;
	}

	public ContractCostEventView getContractCostView() {
		return contractCostView;
	}

	public void setContractCostView(ContractCostEventView contractCostView) {
		this.contractCostView = contractCostView;
	}

	public ContractPaymentView getContractPaymentView() {
		return contractPaymentView;
	}

	public void setContractPaymentView(ContractPaymentView contractPaymentView) {
		this.contractPaymentView = contractPaymentView;
	}

	public ContractInvoiceView getContractInvoiceView() {
		return contractInvoiceView;
	}

	public void setContractInvoiceView(ContractInvoiceView contractInvoiceView) {
		this.contractInvoiceView = contractInvoiceView;
	}

	public ContractPriceCenterView getContractPriceCenterView() {
		return contractPriceCenterView;
	}

	public void setContractPriceCenterView(ContractPriceCenterView contractPriceCenterView) {
		this.contractPriceCenterView = contractPriceCenterView;
	}

	@Override
	public String getPathName() {
		return "Contract details ";
	}

	@Override
	public FontAwesome getPathIcon() {
		return null;
	}

	@Override
	public String getViewName() {
		return CONTRACT_DETAIL;
	}

	@Override
	public String getParentViewName() {
		return ContractView.CONTRACT_VIEW;
	}

	public InsuranceView getInsuranceView() {
		return insuranceView;
	}

	public void setInsuranceView(InsuranceView insuranceView) {
		this.insuranceView = insuranceView;
	}
}
