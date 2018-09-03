package com.bpt.ui.view.physical.Contract;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.ui.component.EntityInit;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.AttachmentBrowseCenter.BrowseCenterView;
import com.bpt.ui.view.physical.Contract.Cost.ContractDetailCostView;
import com.bpt.ui.view.physical.Contract.Event.ContractDetailEventView;
import com.bpt.ui.view.physical.Contract.Insurance.InsuranceView;
import com.bpt.ui.view.physical.Contract.Invoice.ContractInvoiceView;
import com.bpt.ui.view.physical.Contract.LC.ContractDetailLCView;
import com.bpt.ui.view.physical.Contract.LandBilling.ContractDetailLandBillingView;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailMainView;
import com.bpt.ui.view.physical.Contract.Parameter.ContractDetailParameterView;
import com.bpt.ui.view.physical.Contract.Payment.ContractPaymentView;
import com.bpt.ui.view.physical.Contract.PriceCenter.ContractPriceCenterView;
import com.bpt.ui.view.physical.Contract.emaillog.EmailLogView;
import com.bpt.ui.view.physical.Contract.log.ContractLogView;
import com.bpt.ui.view.physical.Contract.loi.LoiView;
import com.bpt.ui.view.physical.Contract.process.ProcessView;
import com.bpt.ui.view.physical.Contract.transfer.BLTransferView;
import com.constant.ItemConstants;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.TabSheet;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ContractDetail.CONTRACT_DETAIL)
public class ContractDetail extends TabSheet implements BaseView, EntityInit {

	public final static String CONTRACT_DETAIL = "contractDetail";

	@Autowired
	private ApplicationContext context;

	private Contract contractItem = new Contract();

	private ContractDetailMainView mainSheet;

	private ContractDetailLCView lcSheet;

	private ContractDetailParameterView parameterSheet;

	private ContractDetailEventView contractDetailEventView;

	private ContractDetailCostView contractCostView;

	private ContractPaymentView contractPaymentView;

	private ContractInvoiceView contractInvoiceView;

	private ContractPriceCenterView contractPriceCenterView;

	private BrowseCenterView browseCenterView;

	// 2017-02-27 BE-69
	private InsuranceView insuranceView;

	private LoiView loiView;

	private ContractDetailLandBillingView contractDetailLandBillingView;

	private BLTransferView transferView;

	private ProcessView processView;

	private ContractLogView logView;

	private EmailLogView emailLogView;

	public ContractDetail() {
	}

	@PostConstruct
	public void init() {
		setSizeFull();
		addStyleName("erp-tabs2");

		processView = context.getBean(ProcessView.class);
		addTab(processView);
		mainSheet = context.getBean(ContractDetailMainView.class);
		addTab(mainSheet);
		contractDetailEventView = context.getBean(ContractDetailEventView.class);
		addTab(contractDetailEventView);
		logView = context.getBean(ContractLogView.class);
		addTab(logView);
		parameterSheet = context.getBean(ContractDetailParameterView.class);
		addTab(parameterSheet);
		contractPriceCenterView = context.getBean(ContractPriceCenterView.class);
		addTab(contractPriceCenterView);
		contractCostView = context.getBean(ContractDetailCostView.class);
		addTab(contractCostView);
		contractInvoiceView = context.getBean(ContractInvoiceView.class);
		addTab(contractInvoiceView);
		contractPaymentView = context.getBean(ContractPaymentView.class);
		addTab(contractPaymentView);
		lcSheet = context.getBean(ContractDetailLCView.class);
		addTab(lcSheet);
		browseCenterView = context.getBean(BrowseCenterView.class);
		addTab(browseCenterView);
		insuranceView = context.getBean(InsuranceView.class);
		addTab(insuranceView);
		loiView = context.getBean(LoiView.class);
		addTab(loiView);
		contractDetailLandBillingView = context.getBean(ContractDetailLandBillingView.class);
		addTab(contractDetailLandBillingView);
		transferView = context.getBean(BLTransferView.class);
		addTab(transferView);
		emailLogView = context.getBean(EmailLogView.class);
		addTab(emailLogView);

		this.addSelectedTabChangeListener(new TabSheet.SelectedTabChangeListener() {
			public void selectedTabChange(SelectedTabChangeEvent event) {

				TabSheet tabsheet = event.getTabSheet();
				String caption = tabsheet.getSelectedTab().getCaption();
				if (caption.equals("Process")) {
					processView.initData(contractItem);
				}
				if (caption.equals("Main")) {
					mainSheet.initDate(contractItem);
				}
				if (caption.equals("Parameter")) {
					parameterSheet.initDate(contractItem, true);
				}
				if (caption.equals("LC")) {
					lcSheet.initDate(contractItem);
				}
				if (caption.equals("Contract Cost")) {
					contractCostView.initDate(contractItem,true);
				}
				if (caption.equals("Contract Event")) {
					contractDetailEventView.initDate(contractItem);
				}
				if (caption.equals("Payment")) {
					contractPaymentView.initDate(contractItem);
				}
				if (caption.equals("Invoice")) {
					contractInvoiceView.initDate(contractItem);
				}
				if (caption.equals("Price Center")) {
					contractPriceCenterView.initDate(contractItem, true);
				}
				if (caption.equals("Attachment Center")) {
					browseCenterView.initDate(contractItem);
				}
				if (caption.equals("Insurance")) {
					insuranceView.initDate(contractItem);
				}
				if (caption.equals("LOI")) {
					loiView.initData(contractItem);
				}
				if (caption.equals("B/L")) {
					contractDetailLandBillingView.initDate(contractItem);
				}
				if (caption.equals("B/L Transfer")) {
					transferView.initData(contractItem);
				}
				if (caption.equals("Log")) {
					logView.initData(contractItem);
				}
				if (caption.contains("Email Log")) {
					emailLogView.initData(contractItem);
				}
			}
		});

	}

	private void setTabVisible(boolean isVisible) {
		// getTab(contractDetailEventView).setVisible(isVisible);
		//getTab(contractPriceCenterView).setVisible(isVisible);
		getTab(contractCostView).setVisible(isVisible);
		getTab(contractPaymentView).setVisible(isVisible);
		getTab(contractInvoiceView).setVisible(isVisible);
		// getTab(lcSheet).setVisible(isVisible);
		getTab(browseCenterView).setVisible(isVisible);
		getTab(insuranceView).setVisible(isVisible);
		getTab(loiView).setVisible(isVisible);
		getTab(contractDetailLandBillingView).setVisible(isVisible);

	}

	private void setTabVisible(Contract contract) {
		getTab(transferView).setVisible(contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER);
		getTab(loiView).setVisible(contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER);
	}

	public void initData(Contract contract) {
		contractItem = contract;
		mainSheet.initDate(contract);
		this.setSelectedTab(mainSheet);

//		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractDraft
//				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractPosted
//				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractRejected) {
//			setTabVisible(false);
//		} else {
//			setTabVisible(true);
//		}
		setTabVisible(contract);
		getTab(processView).setVisible(false);
	}

	public void refresh() {
		ContractTabRefresh districtRefresh = (ContractTabRefresh) getSelectedTab();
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

	public BLTransferView getTransferView() {
		return transferView;
	}

	public void setTransferView(BLTransferView transferView) {
		this.transferView = transferView;
	}

	public ContractDetailCostView getContractCostView() {
		return contractCostView;
	}

	public void setContractCostView(ContractDetailCostView contractCostView) {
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

	public ProcessView getProcessView() {
		return processView;
	}

	public void setProcessView(ProcessView processView) {
		this.processView = processView;
	}

	public ContractLogView getLogView() {
		return logView;
	}

	public void setLogView(ContractLogView logView) {
		this.logView = logView;
	}

	public EmailLogView getEmailLogView() {
		return emailLogView;
	}

	public void setEmailLogView(EmailLogView emailLogView) {
		this.emailLogView = emailLogView;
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

	public ContractDetailParameterView getParameterSheet() {
		return parameterSheet;
	}

	public void setParameterSheet(ContractDetailParameterView parameterSheet) {
		this.parameterSheet = parameterSheet;
	}

	public ContractDetailLandBillingView getContractDetailLandBillingView() {
		return contractDetailLandBillingView;
	}

	public void setContractDetailLandBillingView(ContractDetailLandBillingView contractDetailLandBillingView) {
		this.contractDetailLandBillingView = contractDetailLandBillingView;
	}

	@Override
	public void initData(Object object) {
		initData((Contract) object);

	}

}
