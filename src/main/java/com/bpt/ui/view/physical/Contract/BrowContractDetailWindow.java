package com.bpt.ui.view.physical.Contract;

import java.text.SimpleDateFormat;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;


@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowContractDetailWindow extends Window {

	private Label ContractReferenceLabel;
	private Label RoleLabel;
	private Label StatusLabel;
	private Label OfferCounterpartyLabel;
	private Label ContractCounterpartyLabel;
	private Label LCIssuserLabel;
	private Label SettlementCounterpartyLabel;
	private Label RegardsAsCounterpartyLabel;
	private Label BrokerLabel;
	private Label ContractDateLabel;
	private Label OfferConfirmationDateLabel;
	private Label ContractTypeLabel;
	private Label CounterpartyRefLabel;
	private Label DemurrageRateLabel;
	private Label CIQDueDateLabel;
	private Label TraderLabel;
	private Label CostCenterLable;
	private Label OperationUserLabel;
	private Label TurntimeLabel;
	private Label PaymentDueDateLabel;
	private Label PaymentTermsLabel;
	private Label PaymentTermsRemarksLabel;
	private Label StrategyLabel;
	private Label AdditionalRemarksLabel;

	@PostConstruct
	private void initUI() {
		center();
		setModal(true);
		setCaption("Contract Detail");
		setWidth("1200px");
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);
		setContent(mainLayout);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		gridLayout.setWidth("100%");
		
		Label ContractReference = new Label("Contract Reference");
		ContractReference.addStyleName("erp-control-label");	
		ContractReferenceLabel = new Label();
		ContractReferenceLabel.addStyleName("erp-form-control");
		
		Label Role = new Label("Role");
		Role.addStyleName("erp-control-label");	
		RoleLabel = new Label();
		RoleLabel.addStyleName("erp-form-control");
		
		
		Label Status = new Label("Status");
		Status.addStyleName("erp-control-label");	
		StatusLabel = new Label();
		StatusLabel.addStyleName("erp-form-control");
		
		Label OfferCounterparty = new Label("Offer Counterparty");
		OfferCounterparty.addStyleName("erp-control-label");	
		OfferCounterpartyLabel = new Label();
		OfferCounterpartyLabel.addStyleName("erp-form-control");
		
		
		Label ContractCounterparty = new Label("Contract Counterparty");
		ContractCounterparty.addStyleName("erp-control-label");	
		ContractCounterpartyLabel = new Label();
		ContractCounterpartyLabel.addStyleName("erp-form-control");
		
		Label LCIssuser = new Label("LC Issuser");
		LCIssuser.addStyleName("erp-control-label");	
		LCIssuserLabel = new Label();
		LCIssuserLabel.addStyleName("erp-form-control");
		
		Label SettlementCounterparty = new Label("Settlement Counterparty");
		SettlementCounterparty.addStyleName("erp-control-label");	
		SettlementCounterpartyLabel = new Label();
		SettlementCounterpartyLabel.addStyleName("erp-form-control");
		
		Label RegardsAsCounterparty = new Label("Regards As Counterparty");
		RegardsAsCounterparty.addStyleName("erp-control-label");	
		RegardsAsCounterpartyLabel = new Label();
		RegardsAsCounterpartyLabel.addStyleName("erp-form-control");
		
		Label Broker = new Label("Broker");
		Broker.addStyleName("erp-control-label");	
		BrokerLabel = new Label();
		BrokerLabel.addStyleName("erp-form-control");
		
		Label ContractDate = new Label("Contract Date");
		ContractDate.addStyleName("erp-control-label");	
		ContractDateLabel = new Label();
		ContractDateLabel.addStyleName("erp-form-control");
		
		Label OfferConfirmationDate = new Label("Offer Confirmation Date");
		OfferConfirmationDate.addStyleName("erp-control-label");	
		OfferConfirmationDateLabel = new Label();
		OfferConfirmationDateLabel.addStyleName("erp-form-control");
		
		Label ContractType = new Label("Contract Type");
		ContractType.addStyleName("erp-control-label");	
		ContractTypeLabel = new Label();
		ContractTypeLabel.addStyleName("erp-form-control");
		
		Label CounterpartyRef = new Label("Counterparty Ref");
		CounterpartyRef.addStyleName("erp-control-label");	
		CounterpartyRefLabel = new Label();
		CounterpartyRefLabel.addStyleName("erp-form-control");
		
		Label DemurrageRate = new Label("Demurrage Rate");
		DemurrageRate.addStyleName("erp-control-label");	
		DemurrageRateLabel = new Label();
		DemurrageRateLabel.addStyleName("erp-form-control");
		
		Label CIQDueDate = new Label("CIQ Due Date(After Nor)");
		CIQDueDate.addStyleName("erp-control-label");	
		CIQDueDateLabel = new Label();
		CIQDueDateLabel.addStyleName("erp-form-control");
		
		Label Trader = new Label("Trader");
		Trader.addStyleName("erp-control-label");	
		TraderLabel = new Label();
		TraderLabel.addStyleName("erp-form-control");
		
		Label CostCenter = new Label("Cost Center");
		CostCenter.addStyleName("erp-control-label");	
		CostCenterLable = new Label();
		CostCenterLable.addStyleName("erp-form-control");
		
		Label OperationUser = new Label("Operation User");
		OperationUser.addStyleName("erp-control-label");	
		OperationUserLabel = new Label();
		OperationUserLabel.addStyleName("erp-form-control");
		
		Label Turntime = new Label("Turntime");
		Turntime.addStyleName("erp-control-label");	
		TurntimeLabel = new Label();
		TurntimeLabel.addStyleName("erp-form-control");
		
		Label PaymentDueDate = new Label("PaymentDueDate");
		PaymentDueDate.addStyleName("erp-control-label");	
		PaymentDueDateLabel = new Label();
		PaymentDueDateLabel.addStyleName("erp-form-control");
		
		Label PaymentTerms = new Label("Payment Terms");
		PaymentTerms.addStyleName("erp-control-label");	
		PaymentTermsLabel = new Label();
		PaymentTermsLabel.addStyleName("erp-form-control");
		
		Label PaymentTermsRemarks = new Label("Payment Terms Remarks");
		PaymentTermsRemarks.addStyleName("erp-control-label");	
		PaymentTermsRemarksLabel = new Label();
		PaymentTermsRemarksLabel.addStyleName("erp-form-control");
		
		Label Strategy = new Label("Strategy");
		Strategy.addStyleName("erp-control-label");	
		StrategyLabel = new Label();
		StrategyLabel.addStyleName("erp-form-control");
		
		Label AdditionalRemarks = new Label("Additional Remarks");
		AdditionalRemarks.addStyleName("erp-control-label");	
		AdditionalRemarksLabel = new Label();
		AdditionalRemarksLabel.addStyleName("erp-form-control");
		
		gridLayout.addComponent(ContractReference, 0, 0);
		gridLayout.addComponent(ContractReferenceLabel, 1, 0);
		gridLayout.addComponent(Role, 2, 0);
		gridLayout.addComponent(RoleLabel, 3, 0);
		gridLayout.addComponent(Status, 4, 0);
		gridLayout.addComponent(StatusLabel, 5, 0);
		
		gridLayout.addComponent(OfferCounterparty, 0, 1);
		gridLayout.addComponent(OfferCounterpartyLabel, 1, 1);
		gridLayout.addComponent(ContractCounterparty, 2, 1);
		gridLayout.addComponent(ContractCounterpartyLabel, 3, 1);
		gridLayout.addComponent(LCIssuser, 4, 1);
		gridLayout.addComponent(LCIssuserLabel, 5, 1);
		
		gridLayout.addComponent(SettlementCounterparty, 0, 2);
		gridLayout.addComponent(SettlementCounterpartyLabel, 1, 2);
		gridLayout.addComponent(RegardsAsCounterparty, 2, 2);
		gridLayout.addComponent(RegardsAsCounterpartyLabel, 3, 2);
		gridLayout.addComponent(Broker, 4, 2);
		gridLayout.addComponent(BrokerLabel, 5, 2);

		gridLayout.addComponent(ContractDate, 0, 3);
		gridLayout.addComponent(ContractDateLabel, 1, 3);
		gridLayout.addComponent(OfferConfirmationDate, 2, 3);
		gridLayout.addComponent(OfferConfirmationDateLabel, 3, 3);
		gridLayout.addComponent(ContractType, 4, 3);
		gridLayout.addComponent(ContractTypeLabel, 5, 3);
		
		gridLayout.addComponent(CounterpartyRef, 0, 4);
		gridLayout.addComponent(CounterpartyRefLabel, 1, 4);
		gridLayout.addComponent(DemurrageRate, 2, 4);
		gridLayout.addComponent(DemurrageRateLabel, 3, 4);
		gridLayout.addComponent(CIQDueDate, 4, 4);
		gridLayout.addComponent(CIQDueDateLabel, 5, 4);
		
		gridLayout.addComponent(Trader, 0, 5);
		gridLayout.addComponent(TraderLabel, 1, 5);
		gridLayout.addComponent(CostCenter, 2, 5);
		gridLayout.addComponent(CostCenterLable, 3 , 5);
		gridLayout.addComponent(OperationUser, 4 , 5);
		gridLayout.addComponent(OperationUserLabel, 5 , 5);
		
		gridLayout.addComponent(Turntime, 0, 6);
		gridLayout.addComponent(TurntimeLabel, 1, 6);
		gridLayout.addComponent(PaymentDueDate, 2, 6);
		gridLayout.addComponent(PaymentDueDateLabel, 3, 6);
		gridLayout.addComponent(PaymentTerms, 4, 6);
		gridLayout.addComponent(PaymentTermsLabel,5 , 6);
		
		gridLayout.addComponent(PaymentTermsRemarks, 0, 7);
		gridLayout.addComponent(PaymentTermsRemarksLabel, 1,7,5,7);
		
		gridLayout.addComponent(Strategy, 0, 8);
		gridLayout.addComponent(StrategyLabel, 1,8, 5,8);
		
		gridLayout.addComponent(AdditionalRemarks, 0, 9);
		gridLayout.addComponent(AdditionalRemarksLabel, 1,9, 5,9);

		
	}
	
	
	public void initBrowseData(Contract contract){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		ContractReferenceLabel.setValue(contract.getContractId());
		RoleLabel.setValue(contract.getRoleId().getName());
		StatusLabel.setValue(contract.getStatusId().getStatusName());
		ContractCounterpartyLabel.setValue(contract.getCounterpartyId().getCompanyCode());
		
		OfferCounterpartyLabel.setValue(null);
		if(contract.getOfferCounterparty()!=null)
			OfferCounterpartyLabel.setValue(contract.getOfferCounterparty().getCompanyCode());
			
		LCIssuserLabel.setValue(null);
		if(contract.getShipCounterpartyId() != null)
			LCIssuserLabel.setValue(contract.getShipCounterpartyId().getCompanyCode());
		
		SettlementCounterpartyLabel.setValue(null);
		if(contract.getInvoiceCounterpartyId() != null)
			SettlementCounterpartyLabel.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());
		
		RegardsAsCounterpartyLabel.setValue(null);
		if(contract.getRegardCounterpartyId() != null)
			RegardsAsCounterpartyLabel.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());
		
		BrokerLabel.setValue(null);
		if (contract.getBroker() != null)
			BrokerLabel.setValue(contract.getBroker().getCompanyCode());
	
		ContractDateLabel.setValue(null);
		if(contract.getContractDate() != null)
			ContractDateLabel.setValue(sdf.format(contract.getContractDate()));
		
		OfferConfirmationDateLabel.setValue(null);
		if(contract.getOfferConfirmationDate() != null)
			OfferConfirmationDateLabel.setValue(sdf.format(contract.getOfferConfirmationDate()));
		
		ContractTypeLabel.setValue(null);
		if(contract.getContractTypeId() != null)
			ContractTypeLabel.setValue(contract.getContractTypeId().getName());
	
		CounterpartyRefLabel.setValue(null);
		if(contract.getCounterpartyRef()!=null)
			CounterpartyRefLabel.setValue(contract.getCounterpartyRef());
			
		DemurrageRateLabel.setValue(null);
		if (contract.getDemurrageRate() != null)
			DemurrageRateLabel.setValue(contract.getDemurrageRate().toString());
		
		CIQDueDateLabel.setValue(null);
		if (contract.getCiqDueDate() != null)
			CIQDueDateLabel.setValue(contract.getCiqDueDate().toString());
		
		TraderLabel.setValue(null);
		if (contract.getTraderId() != null)
			TraderLabel.setValue(contract.getTraderId().getUserid());

		CostCenterLable.setValue(null);
		if (contract.getCostCenter() != null)
			CostCenterLable.setValue(contract.getCostCenter().getName());
		
		OperationUserLabel.setValue(null);
		if (contract.getOperationUserId() != null)
			OperationUserLabel.setValue(contract.getOperationUserId().getUserid());

		TurntimeLabel.setValue(null);
		if (contract.getTurntime() != null)
			TurntimeLabel.setValue(contract.getTurntime());
		
		PaymentDueDateLabel.setValue(null);
		if (contract.getPaymentDueDate() != null)
			PaymentDueDateLabel.setValue(contract.getPaymentDueDate());

		PaymentTermsLabel.setValue(null);
		if (contract.getPaymentTermId() != null)
			PaymentTermsLabel.setValue(contract.getPaymentTermId().getName());

		PaymentTermsRemarksLabel.setValue(null);
		if (contract.getPaymentTermsRemarks() != null)
			PaymentTermsRemarksLabel.setValue(contract.getPaymentTermsRemarks());

		StrategyLabel.setValue(null);
		if (contract.getStrategy() != null)
			StrategyLabel.setValue(contract.getStrategy());

		AdditionalRemarksLabel.setValue(null);
		if (contract.getAdditionalRemarks() != null)
			AdditionalRemarksLabel.setValue(contract.getAdditionalRemarks());

		
	
	}
	
	
}
