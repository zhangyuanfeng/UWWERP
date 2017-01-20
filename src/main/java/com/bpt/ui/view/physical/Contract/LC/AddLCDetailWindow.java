package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Place;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PlaceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ShipService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Property;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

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
			AddLCResourceWindow addLCResourceWindow = new AddLCResourceWindow(context);
			addLCResourceWindow.setLc(lc);
			addLCResourceWindow.setWidth("1000");
			UI.getCurrent().addWindow(addLCResourceWindow);
		});
		
		mainLayout.addComponent(add);
		
		table = new Table();
		mainLayout.addComponent(table);	
		// 提交
		submit = new Button("Submit");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			LCDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				Label resourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
				TextField allquantity = (TextField) (item.getItemProperty("allquantity").getValue());
				TextField price = (TextField) (item.getItemProperty("price").getValue());
					        
				LcResourceMapping LCDetail = new LcResourceMapping();
				LCDetail.setAmount(new Double(price.getValue()));
				LCDetail.setQunatity(new Double(allquantity.getValue()));
				LCDetail.setResource(contractResourceService.findByResourceRef(resourceRef.getValue()));
				LCDetailList.add(LCDetail);
			}
			
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			view.getLcSheet().getAddLCWindow().setLcResourceMappingList(LCDetailList);
			view.getLcSheet().getAddLCWindow().refreshEditData();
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
		table.setColumnHeader("price","Unit Price");
		table.setColumnHeader("totalamount","Total Amount");
		table.setColumnHeader("action","Action");
		
		table.addContainerProperty("contractRef", Label.class,  null);
		table.addContainerProperty("resourceRef",Label.class,  null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class,  null);
		table.addContainerProperty("allquantity",TextField.class, null);
		table.addContainerProperty("price",TextField.class,    null);
		table.addContainerProperty("totalamount",Label.class, null);
		table.addContainerProperty("action", Button.class, null);
		
		table.setVisibleColumns("contractRef","resourceRef","quantity","balquantity", "allquantity","price","totalamount","action");
		
		for(LcResourceMapping LCDetail:LCDetailList){
			Label contractRef = new Label(LCDetail.getResource().getContract().getContractId());
			Label resourceRef = new Label(LCDetail.getResource().getResourceRef());
			DecimalFormat format = new DecimalFormat("#.00");
			Label quantity = new Label(format.format(LCDetail.getResource().getQuantity()));
			Item staus = new Item();
			staus.setId(34);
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
			TextField allquantity = new TextField();
			allquantity.setValue(LCDetail.getQunatity().toString());
			allquantity.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Libility must be a decimal up to two places precision"));
			TextField price = new TextField();
			price.setValue(LCDetail.getAmount().toString());
			price.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Libility must be a decimal up to two places precision"));
			Double totalAmount = LCDetail.getAmount()*LCDetail.getQunatity();
			Label totalamount = new Label(format.format(totalAmount));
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
			
			
			remove.addClickListener(
					new RowDeleteListener(new Integer(tableIds)));
			
			
			Object[] linesTypical = new Object[8] ;
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = quantity;
			linesTypical[3] = balquantity;
			linesTypical[4] = allquantity;
			linesTypical[5] = price;
			linesTypical[6] = totalamount;
			linesTypical[7] = remove;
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
		staus.setId(34);
		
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
		TextField allquantity = new TextField();
		allquantity.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Libility must be a decimal up to two places precision"));
		TextField price = new TextField();
		price.addValidator(new RegexpValidator("[1-9][0-9]*(\\.[0-9]{1,2}){0,1}", "Libility must be a decimal up to two places precision"));
		Label totalamount = new Label();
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
		
		
		remove.addClickListener(
				new RowDeleteListener(new Integer(tableIds)));
		
		Object[] linesTypical = new Object[8] ;
		linesTypical[0] = LCcontractRef;
		linesTypical[1] = LCresourceRef;
		linesTypical[2] = quantity;
		linesTypical[3] = balquantity;
		linesTypical[4] = allquantity;
		linesTypical[5] = price;
		linesTypical[6] = totalamount;
		linesTypical[7] = remove;
		
		table.addItem(linesTypical , new Integer(tableIds));
		tableIds++;
		
		table.setPageLength(table.getItemIds().size());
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


	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}
	
	
}

