package com.bpt.ui.view.physical.Contract.Cost;

import java.text.DecimalFormat;

import com.bpt.entity.ContractCost;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseContractCostWindow extends Window {
	
	 private Label CostCenterLabel;
    private Label CommodityLabel;
    private Label CounterpartyLabel;
    private Label ChargeTimeLabel ;
    private Label AmountLabel;
    private Label CurrencyLabel;
    private Label detailLabel;
    private Label paymentTermLabel;

	public BrowseContractCostWindow(){
		super(); // Set window caption			
		center();
       initUI();
       
	}
	
  private void initUI(){
	    //主布局panel
		//Panel panel = new Panel();
	
		setModal(true);
        //垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		//panel.setContent(mainLayout);
		setContent(mainLayout);
		
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 8);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("600px");
		gridLayout.setSpacing(false);
		gridLayout.setWidth("80%");
		mainLayout.addComponent(gridLayout);
		
		Label CostCenter = new Label("Cost Center");
		CostCenter.addStyleName("erp-control-label");
		gridLayout.addComponent(CostCenter, 0, 0);
		CostCenterLabel=new Label();
		CostCenterLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CostCenterLabel, 1, 0);
		
		Label Commodity = new Label("Cost Type");
		gridLayout.addComponent(Commodity, 0, 1);
		Commodity.addStyleName("erp-control-label");
		CommodityLabel=new Label();
		CommodityLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CommodityLabel, 1, 1);

		Label Counterparty = new Label("Counterparty");
		gridLayout.addComponent(Counterparty, 0, 2);
		Counterparty.addStyleName("erp-control-label");
		CounterpartyLabel = new Label();
		CounterpartyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyLabel, 1, 2);

		Label ChargeTime = new Label("Charge Time");
		gridLayout.addComponent(ChargeTime, 0, 3);
		ChargeTimeLabel = new Label();
		ChargeTime.addStyleName("erp-control-label");
		ChargeTimeLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(ChargeTimeLabel, 1, 3);

		Label Amount = new Label("Amount"); 
		gridLayout.addComponent(Amount, 0, 4);
		AmountLabel = new Label(); 
		Amount.addStyleName("erp-control-label");
		AmountLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountLabel, 1, 4);
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 0, 5);
		CurrencyLabel = new Label(); 
		Currency.addStyleName("erp-control-label");
		CurrencyLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(CurrencyLabel, 1, 5);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 6);
		detailLabel = new Label();
		detail.addStyleName("erp-control-label");
		detailLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(detailLabel, 1, 6);	
		
		Label paymentTerm=new Label("Payment Term");
		gridLayout.addComponent(paymentTerm, 0, 7);
		paymentTermLabel=new Label();
		paymentTerm.addStyleName("erp-control-label");
		paymentTermLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentTermLabel, 1, 7);	
		
  }
  
      public void initBrowseData(ContractCost contractCost){
    	  DecimalFormat df = new DecimalFormat("##,###.00"); 
    	  if(contractCost.getContractresource()!=null)
    		  CostCenterLabel.setValue(contractCost.getContractresource().getResourceRef());
    	  else if (contractCost.getContract()!=null)
    		  CostCenterLabel.setValue(contractCost.getContract().getContractId());
    	  if(contractCost.getCostType()!=null)
    	  CommodityLabel.setValue(contractCost.getCostType().getName());
    	  if(contractCost.getCompany()!=null)
    	  CounterpartyLabel.setValue(contractCost.getCompany().getCompanyName());
    	  if(contractCost.getDate()!=null)
    	  ChargeTimeLabel.setValue(contractCost.getDate().toString());
    	  if(contractCost.getAmount()!=null)
    	  AmountLabel.setValue(df.format(contractCost.getAmount()));
    	  if(contractCost.getCurrency()!=null)
    	  CurrencyLabel.setValue(contractCost.getCurrency().getName());
    	  if(contractCost.getDetail()!=null)
    	  detailLabel.setValue(contractCost.getDetail());
          if(contractCost.getPaymentTerm()!=null)
          paymentTermLabel.setValue(contractCost.getPaymentTerm().getName());
      }
}
