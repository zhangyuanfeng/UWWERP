package com.bpt.ui.view.physical.Contract.Insurance;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import com.bpt.entity.Insurance;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseInsuranceWindow extends Window {
	
	private Label insuranceRefLabel;
	private Label resourceLabel;
	private Label issueDateLabel;
	private Label companyLabel;
	private Label resourceCostLabel;
//		private Label insuranceCostLabel;
	private Label ratioLabel;
	private Label feeLabel;
	private Label paymentDateLabel;
	private Label statusLabel;

	public BrowseInsuranceWindow() {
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
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(2, 9);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("450px");
		mainLayout.addComponent(gridLayout);
		
		Label insuranceRef = new Label(StringConstants.Insurance_Ref); 
		insuranceRef.addStyleName("erp-control-label");
		insuranceRefLabel = new Label();
		insuranceRefLabel.addStyleName("erp-form-control");

		Label resource = new Label(StringConstants.RESOURCE_REF);
		resource.addStyleName("erp-control-label");
		resourceLabel = new Label();
		resourceLabel.addStyleName("erp-form-control");
		
		Label issueDate = new Label(StringConstants.ISSUE_DATE);
		issueDate.addStyleName("erp-control-label");
		issueDateLabel = new Label();
		issueDateLabel.addStyleName("erp-form-control");
		
		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		company.addStyleName("erp-control-label");
		companyLabel = new Label();
		companyLabel.addStyleName("erp-form-control");
		
		Label resourceCost = new Label(StringConstants.Resource_Cost);
		resourceCost.addStyleName("erp-control-label");
		resourceCostLabel = new Label();
		resourceCostLabel.addStyleName("erp-form-control");
		
//		Label insuranceCost = new Label("Insurance Cost");
//		insuranceCostLabel = new ComboBox();

		Label ratio = new Label(StringConstants.Ratio); 
		ratio.addStyleName("erp-control-label");
		
		HorizontalLayout ratioLayout = new HorizontalLayout();
		ratioLayout.addStyleName("erp-form-control");
		ratioLabel = new Label();
		
		ratioLayout.addComponent(ratioLabel);
		Label symbol = new Label("%");
		ratioLayout.addComponent(symbol);
		
		Label fee = new Label(StringConstants.Fee); 
		fee.addStyleName("erp-control-label");
		feeLabel = new Label();
		feeLabel.addStyleName("erp-form-control");
		
		Label paymentDate = new Label(StringConstants.Payment_Date);
		paymentDate.addStyleName("erp-control-label");
		paymentDateLabel = new Label();
		paymentDateLabel.addStyleName("erp-form-control");
		
		Label status = new Label(StringConstants.Insurance_Status);
		status.addStyleName("erp-control-label");
		statusLabel = new Label();
		statusLabel.addStyleName("erp-form-control");
		
		gridLayout.addComponent(insuranceRef, 0, 0);
		gridLayout.addComponent(insuranceRefLabel, 1, 0);
		gridLayout.addComponent(resource, 0, 1);
		gridLayout.addComponent(resourceLabel, 1, 1);
		gridLayout.addComponent(issueDate, 0, 2);
		gridLayout.addComponent(issueDateLabel, 1, 2);	
		gridLayout.addComponent(company, 0, 3);
		gridLayout.addComponent(companyLabel, 1, 3);
		gridLayout.addComponent(resourceCost, 0, 4);
		gridLayout.addComponent(resourceCostLabel, 1, 4);
		gridLayout.addComponent(ratio, 0, 5);
		gridLayout.addComponent(ratioLayout, 1, 5);
		gridLayout.addComponent(fee, 0, 6);
		gridLayout.addComponent(feeLabel, 1, 6);
		gridLayout.addComponent(paymentDate, 0, 7);
		gridLayout.addComponent(paymentDateLabel, 1, 7);
		gridLayout.addComponent(status, 0, 8);
		gridLayout.addComponent(statusLabel, 1, 8);
  }
  
	public void initBrowseData(Insurance insurance) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DecimalFormat df = new DecimalFormat("##,###.00");

		insuranceRefLabel.setValue(insurance.getInsuranceRef());
		if (insurance.getResource() != null)
			resourceLabel.setValue(insurance.getResource().getResourceRef());
		if (insurance.getIssueDate() != null)
			issueDateLabel.setValue(format.format(insurance.getIssueDate()));
		if (insurance.getCompany() != null)
			companyLabel.setValue(insurance.getCompany().getCompanyName());
		if (insurance.getInsuranceCost() != null) {
			ContractCostVo vo = new ContractCostVo(insurance.getInsuranceCost());
			resourceCostLabel.setValue(vo.getDesc());
		}
		// insuranceCostLabel.setValue(insurance.getInsuranceCost());
		ratioLabel.setValue(FormatUtil.formatBigDecimal(insurance.getRatio()));
		feeLabel.setValue(FormatUtil.formatBigDecimal(insurance.getFee()));
		if (insurance.getPaymentDate() != null)
			paymentDateLabel.setValue(format.format(insurance.getPaymentDate()));
		if (insurance.getStatus() != null)
			statusLabel.setValue(insurance.getStatus().getName());
	}
}
