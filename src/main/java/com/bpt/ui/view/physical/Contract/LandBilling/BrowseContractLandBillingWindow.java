package com.bpt.ui.view.physical.Contract.LandBilling;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import com.bpt.entity.Ladingbill;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseContractLandBillingWindow extends Window {
	
	private Label blRefLabel;
    private Label weightLabel;
    private Label issueDateLabel;
    private Label loadingPortLabel;
    private Label dischargePortLabel;

	public BrowseContractLandBillingWindow(){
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
		GridLayout gridLayout = new GridLayout(2, 6);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setSpacing(true);
		mainLayout.addComponent(gridLayout);
		
		Label blRef = new Label("LandBilling Ref.");
		blRef.addStyleName("erp-form-label");
		blRefLabel=new Label();
		blRefLabel.addStyleName("erp-form-control");
		
		Label weight = new Label("Weight");
		weight.addStyleName("erp-form-label");
		weightLabel=new Label();
		weightLabel.addStyleName("erp-form-control");

		Label issueDate = new Label("Issue Date");
		issueDate.addStyleName("erp-form-label");
		issueDateLabel = new Label();
		issueDateLabel.addStyleName("erp-form-control");

		Label loadingPort = new Label("Loading Port");
		loadingPortLabel = new Label();
		loadingPort.addStyleName("erp-form-label");
		loadingPortLabel.addStyleName("erp-form-control");

		Label dischargePort = new Label("Discharge Port"); 
		dischargePortLabel = new Label(); 
		dischargePort.addStyleName("erp-form-label");
		dischargePortLabel.addStyleName("erp-form-control");
		
		gridLayout.addComponent(blRef, 0, 0);
		gridLayout.addComponent(blRefLabel, 1, 0);
		gridLayout.addComponent(weight, 0, 1);
		gridLayout.addComponent(weightLabel, 1, 1);
		gridLayout.addComponent(issueDate, 0, 2);
		gridLayout.addComponent(issueDateLabel, 1, 2);
		gridLayout.addComponent(loadingPort, 0, 3);
		gridLayout.addComponent(loadingPortLabel, 1, 3);
		gridLayout.addComponent(dischargePort, 0, 4);
		gridLayout.addComponent(dischargePortLabel, 1, 4);
  	}
  
      public void initBrowseData(Ladingbill ladingbill){
    	  SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    	  DecimalFormat df = new DecimalFormat("##,###,###.00");
    	  
    	  blRefLabel.setValue(ladingbill.getBlRef());
    	  if(ladingbill.getWeight() != null)
    		  weightLabel.setValue(df.format(ladingbill.getWeight()));
    	  if(ladingbill.getIssueDate() != null)
    		  issueDateLabel.setValue(sdf.format(ladingbill.getIssueDate()));
    	  if(ladingbill.getLoadingPort() != null)
    		  loadingPortLabel.setValue(ladingbill.getLoadingPort().getName());
    	  if(ladingbill.getDischargePort() != null)
    		  dischargePortLabel.setValue(ladingbill.getDischargePort().getName());
      }
}
