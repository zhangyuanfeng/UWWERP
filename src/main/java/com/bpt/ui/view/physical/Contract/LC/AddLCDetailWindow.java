package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Component;
import com.vaadin.ui.DateField;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddLCDetailWindow extends Window {
	
	private Button submit;
	
	private ContractresourceService contractResourceService;
	
	private LCResourceService lcResourceService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private int tableIds;
	
	private List<LcResourceMapping> LCDetailList;
	
	private Letterofcredit lc; 
	
	// 2017-02-21 BE-49
	private Contract contract;
	
	public AddLCDetailWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		contractResourceService = context.getBean(ContractresourceService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		LCDetailList = new Vector();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		Button add = new Button("Add New Resource");
		
		add.addClickListener(e ->{
			Set<Integer> existSet = new HashSet<Integer>();
		
			int count = 0;
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
				Contractresource resource = contractResourceService.findByResourceRef(resourceRef.getValue());
				existSet.add(resource.getId());
				
				if ((contract == null || contract.getId() == null) && count == 0) {
					contract = resource.getContract();
				}
				
				count ++;
			}
			
			AddLCResourceWindow addLCResourceWindow = new AddLCResourceWindow(context, contract);
			addLCResourceWindow.setData(lc, existSet);
			addLCResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(addLCResourceWindow);
		});
		
		mainLayout.addComponent(add);
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);	
		table.setWidth("100%");
		
		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			LCDetailList.clear();
			
			int count = 0;
			String contract = "";
			
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				
				Label contractRef = (Label) (item.getItemProperty("contractRef").getValue());
				if (count == 0) {
					contract = contractRef.getValue();
				} else {
					String tmp = contractRef.getValue();
					
					if (!StringUtils.equals(contract, tmp)) {
						count += 1;
						Notification.show("Please select the same Contract, error in line "+count+".");
						return;
					}
				}
				
				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
				
				HorizontalLayout quantityLayout = (HorizontalLayout) (item.getItemProperty("allquantity").getValue());
				
				Double quantity = 0D;
				Double negative = 0D;
				Double positive = 0D;
				
				Iterator<Component> iterator = quantityLayout.getComponentIterator();
				while (iterator.hasNext()) {
					Component component = iterator.next();
					if (component instanceof TextField) {
						TextField tmp = (TextField) component;
						
						Double d = StringUtils.isEmpty(tmp.getValue()) ? 0D : new Double(tmp.getValue());
						
						switch (component.getId()) {
						case "quantity":
							quantity = d;
							break;
						case "negative":
							negative = d;
							break;
						case "positive":
							positive = d;
							break;
						default:
							break;
						}
					}
				}
				
				TextField price = (TextField) (item.getItemProperty("price").getValue());
				
				TextField ppCalculation = (TextField) (item.getItemProperty("ppCalculation").getValue());
				
				DateField latestShipmentDate = (DateField) (item.getItemProperty("latestShipmentDate").getValue());
					        
				LcResourceMapping LCDetail = new LcResourceMapping();
				LCDetail.setAmount(new Double(price.getValue()));
				LCDetail.setQunatity(quantity);
				LCDetail.setPositiveTolerance(positive);
				LCDetail.setNegativeTolerance(negative);
				LCDetail.setResource(contractResourceService.findByResourceRef(resourceRef.getValue()));
				LCDetail.setProvisionalPriceCalculation(ppCalculation.getValue());
				LCDetail.setLatestShipmentDate(latestShipmentDate.getValue());
				
				LCDetailList.add(LCDetail);
				count ++;
			}
			
			AddLCWindow window = null;
			
			View currentView = UI.getCurrent().getNavigator().getCurrentView();
			if (currentView instanceof LCView) {
				LCView view = (LCView) currentView;
				
				window = view.getAddLCWindow();
			} else if (currentView instanceof ContractDetail) {
				ContractDetail view = (ContractDetail) currentView;
				
				window = view.getLcSheet().getAddLCWindow();
			}
			
			if (window != null) {
				window.setLcResourceMappingList(LCDetailList);
				window.refreshEditData();
			}
			
			close();
		});
	
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}


	public void initData(List<LcResourceMapping> LCDetailList){
	
		tableIds = 1;
			
		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("balquantity","Balance Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Provisional Price");
		table.setColumnHeader("ppCalculation","Provisional Price Calculation");
		table.setColumnHeader("totalamount","Total Amount");
		table.setColumnHeader("latestShipmentDate","Latest Shipment Date");
		table.setColumnHeader("action","Action");
		
		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resourceRef",Label.class, null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class, null);
		table.addContainerProperty("allquantity",HorizontalLayout.class, null);
		table.addContainerProperty("price",TextField.class, null);
		table.addContainerProperty("ppCalculation",TextField.class, null);
		table.addContainerProperty("totalamount",Label.class, null);
		table.addContainerProperty("latestShipmentDate",DateField.class, null);
		table.addContainerProperty("action", Button.class, null);
		
		table.setVisibleColumns("contractRef","resourceRef","quantity","balquantity", "allquantity","price","ppCalculation","totalamount","latestShipmentDate","action");
		
		for(LcResourceMapping LCDetail:LCDetailList){
			Label contractRef = new Label(LCDetail.getResource().getContract().getContractId());
			Label resourceRef = new Label(LCDetail.getResource().getResourceRef());
			DecimalFormat format = new DecimalFormat("#.00");
			Label quantity = new Label(format.format(LCDetail.getResource().getQuantity()));
			Item staus = new Item();
			staus.setId(ItemConstants.ITEM_BANK);
			Double bal = LCDetail.getResource().getQuantity();
			Double used ;
			if(lc!=null){
				used = lcResourceService.findTotalAmountByLCAndResourceAndLC(staus, LCDetail.getResource(), lc);
			}else{
				used = lcResourceService.findTotalAmountByLCAndResource(staus, LCDetail.getResource());
			}
			if(used !=null)
					bal = bal - used;
			Label balquantity = new Label(format.format(bal));
			
			HorizontalLayout quantityLayout = new HorizontalLayout();
			
			TextField allquantity = new TextField();
			quantityLayout.addComponent(allquantity);
			allquantity.setId("quantity");
			allquantity.setValue(LCDetail.getQunatity().toString());
			allquantity.setRequired(true);
			allquantity.setRequiredError("Quantity can not be null.");
			allquantity.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity must be a decimal up to two places precision"));
			
			Label plus = new Label("+");
			quantityLayout.addComponent(plus);
			quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);
			
			TextField positive = new TextField();
			quantityLayout.addComponent(positive);
			positive.setId("positive");
			positive.setValue(LCDetail.getPositiveTolerance() == null ? "0" : LCDetail.getPositiveTolerance().toString());
			positive.setWidth("50px");
			positive.setRequired(true);
			positive.setRequiredError("Quantity Positive Tolerance can not be null.");
			positive.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity Positive Tolerance must be a decimal up to two places precision"));
			
			Label symbol = new Label("% / -");
			quantityLayout.addComponent(symbol);
			quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);
			
			TextField negative = new TextField();
			quantityLayout.addComponent(negative);
			negative.setId("negative");
			negative.setValue(LCDetail.getNegativeTolerance() == null ? "0" : LCDetail.getNegativeTolerance().toString());
			negative.setWidth("50px");
			negative.setRequired(true);
			negative.setRequiredError("Quantity Negative Tolerance can not be null.");
			negative.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity Negative Tolerance must be a decimal up to two places precision"));
			
			Label percent = new Label("%");
			quantityLayout.addComponent(percent);
			quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);
			
			TextField price = new TextField();
			price.setValue(LCDetail.getAmount().toString());
			price.setRequired(true);
			price.setRequiredError("Unit Price can not be null.");
			price.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Unit Price must be a decimal up to two places precision"));
			
			Double totalAmount = LCDetail.getAmount()*LCDetail.getQunatity();
			Label totalamount = new Label(format.format(totalAmount));
			
			TextField ppCalculation = new TextField();
			ppCalculation.setRequired(true);
			ppCalculation.setRequiredError("Provisional Price Calculation can not be null.");
			ppCalculation.addValidator(new StringLengthValidator("Provisional Price Calculation must be 1-250 characters.", 1, 250, false));
			if (LCDetail.getProvisionalPriceCalculation() != null)
				ppCalculation.setValue(LCDetail.getProvisionalPriceCalculation());
			
			DateField latestShipmentDate = new DateField();
			latestShipmentDate.setRequired(true);
			latestShipmentDate.setRequiredError("Latest Shipment Date can not be null.");
			latestShipmentDate.setDateFormat("yyyy-MM-dd");
			latestShipmentDate.setValue(LCDetail.getLatestShipmentDate());
			
			Button remove = new Button("Remove");
			
			price.addValueChangeListener(e -> {
				if(price!=null && allquantity !=null ){
					if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
						Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
			    		String sMoney = format.format(newtotalAmount);
						totalamount.setValue(sMoney);
					}
				}
		        try {
		        	price.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            price.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
						
			allquantity.addValueChangeListener(e -> {
				if(price!=null && allquantity !=null ){
					if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
						Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
			    		String sMoney = format.format(newtotalAmount);
						totalamount.setValue(sMoney);
					}
				}		       
				try {
					allquantity.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            allquantity.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			positive.addValueChangeListener(e -> {
				try {
					positive.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            positive.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			negative.addValueChangeListener(e -> {
				try {
					negative.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            negative.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			ppCalculation.addValueChangeListener(e -> {
				try {
					ppCalculation.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            ppCalculation.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			latestShipmentDate.addValueChangeListener(e -> {
				try {
					latestShipmentDate.validate();
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            latestShipmentDate.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			remove.addClickListener(
					new RowDeleteListener(new Integer(tableIds)));
			
			
			Object[] linesTypical = new Object[10] ;
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = quantity;
			linesTypical[3] = balquantity;
			linesTypical[4] = quantityLayout;
			linesTypical[5] = price;
			linesTypical[6] = ppCalculation;
			linesTypical[7] = totalamount;
			linesTypical[8] = latestShipmentDate;
			linesTypical[9] = remove;
			
    		table.addItem(linesTypical , new Integer(tableIds));
    		tableIds++;
		}
		table.setPageLength(table.getItemIds().size());
	}


	public void addOneRow(String resourceRef){
		Contractresource contractResource = contractResourceService.findByResourceRef(resourceRef);
		Label LCresourceRef = new Label(resourceRef);
		Label LCcontractRef = new Label(contractResource.getContract().getContractId());
		DecimalFormat format = new DecimalFormat("#.00");
		Label quantity = new Label(format.format(contractResource.getQuantity()));
		Item staus = new Item();
		staus.setId(ItemConstants.ITEM_BANK);
		
		Double bal = contractResource.getQuantity();
		Double used ;
		if(lc!=null){
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(staus, contractResource, lc);
		}else{
			used = lcResourceService.findTotalAmountByLCAndResource(staus, contractResource);
		}
		if(used !=null)
				bal = bal - used;
		Label balquantity = new Label(format.format(bal));
		
		HorizontalLayout quantityLayout = new HorizontalLayout();
		
		TextField allquantity = new TextField();
		quantityLayout.addComponent(allquantity);
		allquantity.setId("quantity");
		allquantity.setRequired(true);
		allquantity.setRequiredError("Quantity can not be null.");
		allquantity.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity must be a decimal up to two places precision"));
		
		Label plus = new Label("+");
		quantityLayout.addComponent(plus);
		quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);
		
		TextField positive = new TextField();
		quantityLayout.addComponent(positive);
		positive.setId("positive");
		positive.setWidth("50px");
		positive.setRequired(true);
		positive.setRequiredError("Quantity Positive Tolerance can not be null.");
		positive.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity Positive Tolerance must be a decimal up to two places precision"));
		
		Label symbol = new Label("% / -");
		quantityLayout.addComponent(symbol);
		quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);
		
		TextField negative = new TextField();
		quantityLayout.addComponent(negative);
		negative.setId("negative");
		negative.setWidth("50px");
		negative.setRequired(true);
		negative.setRequiredError("Quantity Negative Tolerance can not be null.");
		negative.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Quantity Negative Tolerance must be a decimal up to two places precision"));
		
		Label percent = new Label("%");
		quantityLayout.addComponent(percent);
		quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);
		
		TextField price = new TextField();
		price.setRequired(true);
		price.setRequiredError("Unit Price can not be null.");
		price.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Unit Price must be a decimal up to two places precision"));
		
		Label totalamount = new Label();
		
		TextField ppCalculation = new TextField();
		ppCalculation.setRequired(true);
		ppCalculation.setRequiredError("Provisional Price Calculation can not be null.");
		ppCalculation.addValidator(new StringLengthValidator("Provisional Price Calculation must be 1-250 characters.", 1, 250, false));
		
		DateField latestShipmentDate = new DateField();
		latestShipmentDate.setRequired(true);
		latestShipmentDate.setRequiredError("Latest Shipment Date can not be null.");
		latestShipmentDate.setDateFormat("yyyy-MM-dd");
		
		Button remove = new Button("Remove");
		
		price.addValueChangeListener(e -> {
			if(price!=null && allquantity !=null ){
				if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
					Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
		    		String sMoney = format.format(newtotalAmount);
					totalamount.setValue(sMoney);
				}
			}
			
	        try {
	        	price.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            allquantity.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
					
		allquantity.addValueChangeListener(e -> {
			if(price!=null && allquantity !=null ){
				if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
					Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
		    		String sMoney = format.format(newtotalAmount);
					totalamount.setValue(sMoney);
				}
			}
			try {
				allquantity.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            allquantity.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
		
		positive.addValueChangeListener(e -> {
			try {
				positive.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            positive.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
		
		negative.addValueChangeListener(e -> {
			try {
				negative.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            negative.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
		
		ppCalculation.addValueChangeListener(e -> {
			try {
				ppCalculation.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            ppCalculation.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
		
		latestShipmentDate.addValueChangeListener(e -> {
			try {
				latestShipmentDate.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	            Notification.show(e2.getMessage());
	            latestShipmentDate.setValidationVisible(true);
	            submit.setEnabled(false);
	        }
		});
		
		remove.addClickListener(
				new RowDeleteListener(new Integer(tableIds)));
		
		Object[] linesTypical = new Object[10] ;
		linesTypical[0] = LCcontractRef;
		linesTypical[1] = LCresourceRef;
		linesTypical[2] = quantity;
		linesTypical[3] = balquantity;
		linesTypical[4] = quantityLayout;
		linesTypical[5] = price;
		linesTypical[6] = ppCalculation;
		linesTypical[7] = totalamount;
		linesTypical[8] = latestShipmentDate;
		linesTypical[9] = remove;
		
		table.addItem(linesTypical , new Integer(tableIds));
		tableIds++;
		
		table.setPageLength(table.getItemIds().size());
		
		if (contract == null) {
			contract = contractResource.getContract();
		}
	}

	public List<LcResourceMapping> getLCDetailList() {
		return LCDetailList;
	}


	public void setLCDetailList(List<LcResourceMapping> lCDetailList) {
		LCDetailList = lCDetailList;
	}


	public Table getTable() {
		return table;
	}


	public void setTable(Table table) {
		this.table = table;
	}


	public int getTableIds() {
		return tableIds;
	}


	public void setTableIds(int tableIds) {
		this.tableIds = tableIds;
	}
	
	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

    	public RowDeleteListener(Object rowId) {
    		this.rowId = rowId;
    	}    

    	public void buttonClick(ClickEvent event) {
    		table.removeItem(rowId);
    	}
	}

	public Letterofcredit getLc() {
		return lc;
	}


	public void setLc(Letterofcredit lc, Contract contract) {
		this.lc = lc;
		this.contract = contract;
	}
	
	
}

