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
	
    private Label CommodityLabel;
    private Label CounterpartyLabel;
    private Label ChargeTimeLabel ;
    private Label AmountLabel;
    private Label CurrencyLabel;
    private Label detailLabel;

	public BrowseContractCostWindow(){
		super(); // Set window caption			
		center();
       initUI();
       
	}
	
  private void initUI(){
	    //主布局panel
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);
        //垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("80%");
		mainLayout.addComponent(gridLayout);
		
		Label Commodity = new Label("Cost Type");
		gridLayout.addComponent(Commodity, 0, 0);
		CommodityLabel=new Label();
		gridLayout.addComponent(CommodityLabel, 1, 0);

		Label Counterparty = new Label("Counterparty");
		gridLayout.addComponent(Counterparty, 0, 1);
		CounterpartyLabel = new Label();
		gridLayout.addComponent(CounterpartyLabel, 1, 1);

		Label ChargeTime = new Label("Charge Time");
		gridLayout.addComponent(ChargeTime, 0, 2);
		ChargeTimeLabel = new Label();
		gridLayout.addComponent(ChargeTimeLabel, 1, 2);

		Label Amount = new Label("Amount"); 
		gridLayout.addComponent(Amount, 0, 3);
		AmountLabel = new Label(); 
		gridLayout.addComponent(AmountLabel, 1, 3);
		
		Label Currency = new Label("Currency"); 
		gridLayout.addComponent(Currency, 0, 4);
		CurrencyLabel = new Label(); 
		gridLayout.addComponent(CurrencyLabel, 1, 4);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 5);
		detailLabel = new Label();
		gridLayout.addComponent(detailLabel, 1, 5);		
  }
  
      public void initBrowseData(ContractCost contractCost){
    	  DecimalFormat df = new DecimalFormat("##,###.00"); 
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

      }
}
