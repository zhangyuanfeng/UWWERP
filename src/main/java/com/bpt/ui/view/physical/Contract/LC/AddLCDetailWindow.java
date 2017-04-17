package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourceComponentService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.calculate.ExpressionCalculateService;
import com.constant.ItemConstants;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.event.FieldEvents.TextChangeListener;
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
	
	private ContractresourcePriceService contractresourcePriceService;
	private ExpressionCalculateService expressionCalculateService;
	private PriceComponentService priceComponentService;
	private ResourceComponentService resourceComponentService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private int tableIds;
	
	private List<LcResourceMapping> LCDetailList;
	
	private Letterofcredit lc; 
	
	// 2017-02-21 BE-49
	private Contract contract;
	
	private AddLCWindow window ;
	
	public AddLCDetailWindow(@Autowired ApplicationContext context,AddLCWindow window )  {  
		super(); // Set window caption			
		center();
		
		this.window = window;
		contractResourceService = context.getBean(ContractresourceService.class);
		lcResourceService = context.getBean(LCResourceService.class);
		
		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);
		expressionCalculateService = context.getBean(ExpressionCalculateService.class);
		priceComponentService = context.getBean(PriceComponentService.class);
		resourceComponentService = context.getBean(ResourceComponentService.class);
		
		LCDetailList = new Vector();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		Button add = new Button("Add New Resource");
		add.addStyleName("erp-btn erp-primary");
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
			
			AddLCResourceWindow addLCResourceWindow = new AddLCResourceWindow(context, contract,this);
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
		submit.addStyleName("erp-btn erp-primary");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			LCDetailList.clear();
			
			int count = 0;
			String contract = "";
			
			if(table.getItemIds().size()<1){
				NotificationUtil.error("Please select a resource at least");
				submit.setEnabled(true);
				return;
			}
						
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
							      if(tmp.getValue().equals("")){
							    	 NotificationUtil.error("quantity can  not be null!"); 
							    	 return;
							        }
							quantity = d;
							break;
						case "negative":
							if(tmp.getValue().equals("")){
								NotificationUtil.error("Negative of quantity can  not be null!"); 
						    	 return;
							}
							negative = d;
							break;
						case "positive":
							 if(tmp.getValue().equals("")){
						    	 NotificationUtil.error("Positive of quantity can not be null!"); 
						    	 return;
						        }
							positive = d;
							break;
						default:
							break;
						}
					}
				}
				
				TextField price = (TextField) (item.getItemProperty("price").getValue());
				
				TextField ppCalculation = (TextField) (item.getItemProperty("ppCalculation").getValue());
				
				if(ppCalculation.getValue().equals("")){
					NotificationUtil.error("Provisional Price Calculation can not be null");
					return;
				}

		    	//DateField latestShipmentDate = (DateField) (item.getItemProperty("latestShipmentDate").getValue());
					        
				LcResourceMapping LCDetail = new LcResourceMapping();
				LCDetail.setAmount(new Double(price.getValue()));
				LCDetail.setQunatity(quantity);
				LCDetail.setPositiveTolerance(positive);
				LCDetail.setNegativeTolerance(negative);
				LCDetail.setResource(contractResourceService.findByResourceRef(resourceRef.getValue()));
				LCDetail.setProvisionalPriceCalculation(ppCalculation.getValue());
				//LCDetail.setLatestShipmentDate(latestShipmentDate.getValue());
				
				//LCDetail.setLatestShipmentDate(LCDetail.getResource().getLatestShipmentDate());
				LCDetailList.add(LCDetail);
				count ++;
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
		table.setColumnHeader("dryPrice","Dry Metric Ton Price");
		table.setColumnHeader("totalamount","Total Amount");
//		table.setColumnHeader("latestShipmentDate","Latest Shipment Date");
		table.setColumnHeader("action","Action");
		
		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resourceRef",Label.class, null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class, null);
		table.addContainerProperty("allquantity",HorizontalLayout.class, null);
		table.addContainerProperty("price",TextField.class, null);
		table.addContainerProperty("ppCalculation",TextField.class, null);
		table.addContainerProperty("dryPrice",TextField.class, null);
		table.addContainerProperty("totalamount",Label.class, null);
//		table.addContainerProperty("latestShipmentDate",DateField.class, null);
		table.addContainerProperty("action", Button.class, null);
		
//		table.setVisibleColumns("contractRef","resourceRef","quantity","balquantity", "allquantity","price","ppCalculation","totalamount","latestShipmentDate","action");
		table.setVisibleColumns("contractRef","resourceRef","quantity","balquantity", "allquantity","price","ppCalculation","dryPrice","totalamount","action");
		
		for(LcResourceMapping LCDetail:LCDetailList){
			Label contractRef = new Label(LCDetail.getResource().getContract().getContractId());
			Label resourceRef = new Label(LCDetail.getResource().getResourceRef());
			DecimalFormat format = new DecimalFormat("0.00");
			Label quantity = new Label(format.format(LCDetail.getResource().getQuantity()));
			Item stausBank = new Item();
			stausBank.setId(ItemConstants.ITEM_LC_BANK_REJECT);
			Item stausCancel = new Item();
			stausBank.setId(ItemConstants.ITEM_LC_BANK_Cancel);
			
			List<Item> status = new Vector();
			status.add(stausBank);
			status.add(stausCancel);
			Double bal = LCDetail.getResource().getQuantity() == null ? 0D : LCDetail.getResource().getQuantity();
			Double used ;
			if(lc!=null){
				used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, LCDetail.getResource(), lc);
			}else{
				used = lcResourceService.findTotalAmountByLCAndResource(status, LCDetail.getResource());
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
			allquantity.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity must be a decimal up to two places precision"));
			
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
			positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "Quantity Positive Tolerance must be a decimal up to two places precision"));
			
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
			negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity Negative Tolerance must be a decimal up to two places precision"));
			
			Label percent = new Label("%");
			quantityLayout.addComponent(percent);
			quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);
			
			TextField price = new TextField();
			price.setValue(LCDetail.getAmount().toString());
			price.setRequired(true);
			price.setRequiredError("Provisional Price can not be null.");
			price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$", "Provisional Price must be a decimal up to four places precision"));
			
			BigDecimal priceValue = new BigDecimal(0);
			if (LCDetail.getAmount() != null)
				priceValue = new BigDecimal(LCDetail.getAmount());
			
			PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
    		ResourceComponent unitComponent = 
    				resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(LCDetail.getResource(), "Contract Value", unitIndex);
    		
    		BigDecimal moisture = new BigDecimal(0);
    		if (unitComponent != null && unitComponent.getValue() != null)
    			moisture = new BigDecimal(unitComponent.getValue());
    		
    		moisture = new BigDecimal(100).subtract(moisture);
    		BigDecimal dryPriceValue = priceValue.multiply(new BigDecimal(100)).divide(moisture, 4, BigDecimal.ROUND_HALF_UP);
    		
    		TextField dryPrice = new TextField();
    		dryPrice.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$", "Provisional Price must be a decimal up to four places precision"));
    		dryPrice.setValue(format.format(dryPriceValue));
			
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
			
			TextField flag = new TextField();
			//先判断输入是否合法，再运算
			price.addValueChangeListener(e -> {
		        try {
		        	String value = price.getValue();
					String newstr = price.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						price.setValue(newstr);
						return;
					}
		        	
		        	price.validate();
		        	submit.setEnabled(true);
		        	
		        	if(!StringUtils.isTrimEmpty(price.getValue())){
		        		
		        		BigDecimal priceTmp = new BigDecimal(price.getValue());
		        		
		        		if (flag.isReadOnly()) {
		        			flag.setReadOnly(false);
		        		} else {
		        			flag.setReadOnly(true);
		        			
		        			BigDecimal moistureTmp = new BigDecimal(0);
			        		if (unitComponent != null && unitComponent.getValue() != null)
			        			moistureTmp = new BigDecimal(unitComponent.getValue());
			        		
			        		moistureTmp = new BigDecimal(100).subtract(moistureTmp);
			        		BigDecimal dryPriceTmp = priceTmp.multiply(new BigDecimal(100)).divide(moistureTmp, 4, BigDecimal.ROUND_HALF_UP);
			        		
			    			dryPrice.setValue(format.format(dryPriceTmp));
		        		}
		    			
		    			if (!StringUtils.isTrimEmpty(allquantity.getValue())) {
		    				Double newtotalAmount = priceTmp.multiply(new BigDecimal(allquantity.getValue())).doubleValue();
							totalamount.setValue(format.format(newtotalAmount));
						}
					}
		        	
		        } catch (InvalidValueException e2) {
		        	NotificationUtil.error(e2.getMessage());
		        	price.setValidationVisible(true);
		            submit.setEnabled(false);
		            return;
		        }
			});
			
			dryPrice.addValueChangeListener(e -> {
		        try {
		        	String value = dryPrice.getValue();
					String newstr = dryPrice.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						dryPrice.setValue(newstr);
						return;
					}
					
		        	dryPrice.validate();
		        	submit.setEnabled(true);
		        	
		        	if(!StringUtils.isTrimEmpty(dryPrice.getValue())){
		        		
		        		if (flag.isReadOnly()) {
		        			flag.setReadOnly(false);
		        		} else {
		        			flag.setReadOnly(true);
		        			
		        			BigDecimal dryPriceTmp = new BigDecimal(dryPrice.getValue());
			    			
			    			BigDecimal moistureTmp = new BigDecimal(0);
			        		if (unitComponent != null && unitComponent.getValue() != null)
			        			moistureTmp = new BigDecimal(unitComponent.getValue());
			        		
			        		moistureTmp = new BigDecimal(100).subtract(moistureTmp);
			        		BigDecimal priceTmp = dryPriceTmp.multiply(moistureTmp).divide(new BigDecimal(100), 4, BigDecimal.ROUND_HALF_UP);
			        		
			        		price.setValue(format.format(priceTmp));
		        		}
					}
		        	
		        } catch (InvalidValueException e2) {
		        	NotificationUtil.error(e2.getMessage());
		        	dryPrice.setValidationVisible(true);
		            submit.setEnabled(false);
		            return;
		        }
			});
						
			allquantity.addValueChangeListener(e -> {
				try {
					String value = allquantity.getValue();
					String newstr = allquantity.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						allquantity.setValue(newstr);
						return;
					}
					allquantity.validate();
					
					if (allquantity.getValue() != null 
							&& new BigDecimal(allquantity.getValue()).compareTo(new BigDecimal(balquantity.getValue())) > 0) {
						Notification.show("Quantity can not exceed Bal. Quantity.");
						submit.setEnabled(false);
						return;
					}
					
					if(price!=null && allquantity !=null ){
						if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
							Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
				    		String sMoney = format.format(newtotalAmount);
							totalamount.setValue(sMoney);
						}
					}	
					
		        	submit.setEnabled(true);
		        	
		        } catch (InvalidValueException e2) {
		            Notification.show(e2.getMessage());
		            allquantity.setValidationVisible(true);
		            submit.setEnabled(false);
		        }
			});
			
			positive.addValueChangeListener(e -> {
				try {
					String value = positive.getValue();
					String newstr = positive.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						positive.setValue(newstr);
						return;
					}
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
					String value = negative.getValue();
					String newstr = negative.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						negative.setValue(newstr);
						return;
					}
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
			linesTypical[7] = dryPrice;
			linesTypical[8] = totalamount;
//			linesTypical[8] = latestShipmentDate;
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
		DecimalFormat format = new DecimalFormat("0.00");
		Label quantity = new Label(format.format(contractResource.getQuantity()));
		Item stausBank = new Item();
		stausBank.setId(ItemConstants.ITEM_LC_BANK_REJECT);
		Item stausCancel = new Item();
		stausBank.setId(ItemConstants.ITEM_LC_BANK_Cancel);
		
		List<Item> status = new Vector();
		status.add(stausBank);
		status.add(stausCancel);
		Double bal = contractResource.getQuantity();
		Double used ;
		if(lc!=null){
			used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, contractResource, lc);
		}else{
			used = lcResourceService.findTotalAmountByLCAndResource(status, contractResource);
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
		allquantity.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity must be a decimal up to two places precision"));
		
		allquantity.setValue(format.format(bal));
		
		Label plus = new Label("+");
		quantityLayout.addComponent(plus);
		quantityLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);
		
		TextField positive = new TextField();
		quantityLayout.addComponent(positive);
		positive.setId("positive");
		positive.setWidth("50px");
		positive.setRequired(true);
		positive.setRequiredError("Quantity Positive Tolerance can not be null.");
		positive.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity Positive Tolerance must be a decimal up to two places precision"));
		
		Label symbol = new Label("% / -");
		quantityLayout.addComponent(symbol);
		quantityLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);
		
		TextField negative = new TextField();
		quantityLayout.addComponent(negative);
		negative.setId("negative");
		negative.setWidth("50px");
		negative.setRequired(true);
		negative.setRequiredError("Quantity Negative Tolerance can not be null.");
		negative.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Quantity Negative Tolerance must be a decimal up to two places precision"));
		
		Label percent = new Label("%");
		quantityLayout.addComponent(percent);
		quantityLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);
		
		TextField price = new TextField();
		price.setRequired(true);
		price.setRequiredError("Personal Price can not be null.");
		price.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$", "Personal Price must be a decimal up to four places precision"));
		
		BigDecimal priceValue = new BigDecimal(countPrice(contractResource));
		price.setValue(countPrice(contractResource));
		
		PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
		ResourceComponent unitComponent = 
				resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(contractResource, "Contract Value", unitIndex);
		
		BigDecimal moisture = new BigDecimal(0);
		if (unitComponent != null && unitComponent.getValue() != null)
			moisture = new BigDecimal(unitComponent.getValue());
		
		moisture = new BigDecimal(100).subtract(moisture);
		BigDecimal dryPriceValue = priceValue.multiply(new BigDecimal(100)).divide(moisture, 4, BigDecimal.ROUND_HALF_UP);
		
		TextField dryPrice = new TextField();
		dryPrice.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$", "Personal Price must be a decimal up to four places precision"));
		dryPrice.setValue(format.format(dryPriceValue.doubleValue()));
		
		BigDecimal totalamountValue = priceValue.multiply(new BigDecimal(bal));
		Label totalamount = new Label(format.format(totalamountValue.doubleValue()));
		
		TextField ppCalculation = new TextField();
		ppCalculation.setRequired(true);
		ppCalculation.setRequiredError("Provisional Price Calculation can not be null.");
		ppCalculation.addValidator(new StringLengthValidator("Provisional Price Calculation must be 1-250 characters.", 1, 250, false));
		
		DateField latestShipmentDate = new DateField();
		latestShipmentDate.setRequired(true);
		latestShipmentDate.setRequiredError("Latest Shipment Date can not be null.");
		latestShipmentDate.setDateFormat("yyyy-MM-dd");
		
		Button remove = new Button("Remove");
		
		TextField flag = new TextField();
		//先判断输入是否合法，再运算
		price.addValueChangeListener(e -> {
	        try {
	        	price.validate();
	        	submit.setEnabled(true);
	        	
	        	if(!StringUtils.isTrimEmpty(price.getValue())){
	        		
	        		BigDecimal priceTmp = new BigDecimal(price.getValue());
	        		
	        		if (flag.isReadOnly()) {
	        			flag.setReadOnly(false);
	        		} else {
	        			flag.setReadOnly(true);
	        			
	        			BigDecimal moistureTmp = new BigDecimal(0);
		        		if (unitComponent != null && unitComponent.getValue() != null)
		        			moistureTmp = new BigDecimal(unitComponent.getValue());
		        		
		        		moistureTmp = new BigDecimal(100).subtract(moistureTmp);
		        		BigDecimal dryPriceTmp = priceTmp.multiply(new BigDecimal(100)).divide(moistureTmp, 4, BigDecimal.ROUND_HALF_UP);
		        		
		    			dryPrice.setValue(format.format(dryPriceTmp));
	        		}
	    			
	    			if (!StringUtils.isTrimEmpty(allquantity.getValue())) {
	    				Double newtotalAmount = priceTmp.multiply(new BigDecimal(allquantity.getValue())).doubleValue();
						totalamount.setValue(format.format(newtotalAmount));
					}
				}
	        	
	        } catch (InvalidValueException e2) {
	        	NotificationUtil.error(e2.getMessage());
	        	price.setValidationVisible(true);
	            submit.setEnabled(false);
	            return;
	        }
		});
		
		dryPrice.addValueChangeListener(e -> {
	        try {
	        	dryPrice.validate();
	        	submit.setEnabled(true);
	        	
	        	if(!StringUtils.isTrimEmpty(dryPrice.getValue())){
	        		
	        		if (flag.isReadOnly()) {
	        			flag.setReadOnly(false);
	        		} else {
	        			flag.setReadOnly(true);
	        			
	        			BigDecimal dryPriceTmp = new BigDecimal(dryPrice.getValue());
		    			
		    			BigDecimal moistureTmp = new BigDecimal(0);
		        		if (unitComponent != null && unitComponent.getValue() != null)
		        			moistureTmp = new BigDecimal(unitComponent.getValue());
		        		
		        		moistureTmp = new BigDecimal(100).subtract(moistureTmp);
		        		BigDecimal priceTmp = dryPriceTmp.multiply(moistureTmp).divide(new BigDecimal(100), 4, BigDecimal.ROUND_HALF_UP);
		        		
		        		price.setValue(format.format(priceTmp));
	        		}
				}
	        	
	        } catch (InvalidValueException e2) {
	        	NotificationUtil.error(e2.getMessage());
	        	dryPrice.setValidationVisible(true);
	            submit.setEnabled(false);
	            return;
	        }
		});
					
		//先判断输入是否合法，再运算
		allquantity.addValueChangeListener(e -> {
			try {
				allquantity.validate();
	        	submit.setEnabled(true);
	        	
	        } catch (InvalidValueException e2) {
	        	NotificationUtil.error(e2.getMessage());
	            allquantity.setValidationVisible(true);
	            submit.setEnabled(false);
	            return;
	        }
			
			if (allquantity.getValue() != null 
					&& new BigDecimal(allquantity.getValue()).compareTo(new BigDecimal(balquantity.getValue())) > 0) {
				Notification.show("Quantity can not exceed Bal. Quantity.");
				submit.setEnabled(false);
				return;
			}
			
			if(price!=null && allquantity !=null ){
				//确保另一个值为合法的，再进行运算
				if((!price.getValue().matches("^\\d{1,10}(.\\d{0,4})?$"))&&(!price.getValue().matches("[\\d]+"))){
					NotificationUtil.error("Personal Price must be a decimal up to four places precision");
					return;
				}
					
				if(!price.getValue().isEmpty()&&!allquantity.getValue().isEmpty()){
					Double newtotalAmount = new Double(price.getValue()) * new Double(allquantity.getValue());
		    		String sMoney = format.format(newtotalAmount);
					totalamount.setValue(sMoney);
				}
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
		linesTypical[7] = dryPrice;
		linesTypical[8] = totalamount;
//		linesTypical[8] = latestShipmentDate;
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
	
	private String countPrice(Contractresource resourceItem) {
		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		List<ContractResourcePrice> provisionaltypicalValueList = contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType);
		
		if (ObjectUtils.isEmpty(provisionaltypicalValueList))
	    	return "0.00";
		
		BigDecimal totalValue = new BigDecimal(0);
	    BigDecimal priceValue = new BigDecimal(0);
	    BigDecimal WMTamount = new BigDecimal(0);
	    BigDecimal DMTamount = new BigDecimal(0);
	    
	    PriceIndex priceIndex = priceComponentService.findByComponentCode("WMT");	
	    ResourceComponent resourceComponent = null;
	    if (priceIndex != null)
	    	resourceComponent = 
    		resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, "Contract Value", priceIndex);
	    
	    if(resourceComponent != null && resourceComponent.getValue() != null){
	    	WMTamount = new BigDecimal(resourceComponent.getValue());
    		PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
    		ResourceComponent unitComponent = 
    				resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(resourceItem, "Contract Value", unitIndex);
    		if(unitComponent !=null && unitComponent.getValue() != null){
    			BigDecimal moisture = new BigDecimal(100).subtract(new BigDecimal(unitComponent.getValue()));
    			DMTamount = moisture.multiply(WMTamount).divide(new BigDecimal(100), 3, BigDecimal.ROUND_HALF_UP);
    		}
	    }
		
		for (ContractResourcePrice crPrice : provisionaltypicalValueList) {
			String componentName = StringUtils.ObjectToString(crPrice.getComponentName());
			String uomType = crPrice.getUomType() == null ? "" : crPrice.getUomType().getName();
			Integer precision = crPrice.getPrecision() == null ? 0 : crPrice.getPrecision();
			
			Double unitValue =  
		    		expressionCalculateService.getPrice(crPrice, "Contract Value");
		    
		    BigDecimal price = new BigDecimal(0);
		    if (unitValue != null)
		    	price = new BigDecimal(unitValue).setScale(precision, BigDecimal.ROUND_HALF_UP);
			 
		    BigDecimal amount = new BigDecimal(0);
		    BigDecimal totalamount = new BigDecimal(0);
		    BigDecimal unit = new BigDecimal(1);
		    
			if(StringUtils.equals(uomType, "Total")){
				amount = new BigDecimal(1);
			}else{
				//Get Amount
			    	if(uomType.startsWith("WMT")){
			    		//Freight 重量始终取装港或合同值
			    		if(componentName.contains("Freight") && resourceComponent != null){
			    			if (resourceComponent.getBl() != null && resourceComponent.getBl().getWeight() != null)
			    				amount = new BigDecimal(resourceComponent.getBl().getWeight());
			    			else if (resourceComponent.getValue() != null)
			    				amount = WMTamount;		
			    		} else {
			    			if (resourceComponent != null && resourceComponent.getValue() != null)
			    				amount = WMTamount;
			    		}
			    	}else{
			    		amount = DMTamount;
			    	}

			    //DMTU or WMTU
			    if(uomType.length() == 4){
			    	PriceIndex unitIndex = priceComponentService.findByComponentCode("Fe");
			    	ResourceComponent unitComponent = null;
			    	if (unitIndex != null)
			    		unitComponent = 
	    				resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(crPrice.getContractResource(), "Contract Value", unitIndex);
		    		
		    		if(unitComponent != null && unitComponent.getValue() != null){
		    			unit = new BigDecimal(unitComponent.getValue());
		    		}
			    }
			}
			
			totalamount = price.multiply(amount).multiply(unit).setScale(precision, BigDecimal.ROUND_HALF_UP);
			totalValue = totalValue.add(totalamount);
		}
		
		if(resourceItem.getUint().getId() == ItemConstants.ITEM_DMT){
			if (DMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(DMTamount, 5, BigDecimal.ROUND_HALF_UP);
		}else{
			if (WMTamount.compareTo(new BigDecimal(0)) > 0)
				priceValue = totalValue.divide(WMTamount, 5, BigDecimal.ROUND_HALF_UP);
		}
		
		DecimalFormat decimalFormat = new DecimalFormat("#########0.00000");
		
		return decimalFormat.format(priceValue.doubleValue());
	}
}

