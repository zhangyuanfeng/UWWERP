package com.bpt.ui.view.physical.Contract.Event.disportDeclaration;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLDDMapping;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLResourceMappingService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectBLDDMappingWindow extends Window {

	private Button submit;
	private Table table;
	private Map<Integer, Ladingbill> ladingbillMap;
	private Map<Integer, BigDecimal> existsMap;
	
	private Map<Integer, BigDecimal> assignedQtyBill = new HashMap<Integer, BigDecimal>();
	
	private Contractresource resource;
	private AfterBLDDMappingSelect after;
	
	@Autowired
	private BLResourceMappingService blResourceMappingService;
	
	public SelectBLDDMappingWindow(Contractresource resource, List<BLDDMapping> blDDMappingList, Map<Integer, BigDecimal> assignedQtyBill, AfterBLDDMappingSelect after) {
		this.resource = resource;
		this.assignedQtyBill = assignedQtyBill;
		this.after = after;
		
		existsMap = new HashMap<>();
		if (!ObjectUtils.isEmpty(blDDMappingList)) {
			for (BLDDMapping tmp : blDDMappingList) {
				if (tmp.getBl() == null) {
					continue;
				}
				existsMap.put(tmp.getBl().getId(), tmp.getAmount());
			}
		}
	}
	
	@PostConstruct
	private void init() {
		initUI();
		initEvent();
	}

	private void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("750px");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		Table table = buildTable();
		mainLayout.addComponent(table);

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);

		setCaption(StringConstants.Select_Bill);
		center();
		setModal(true);
		setContent(mainLayout);
	}

	@SuppressWarnings("rawtypes")
	private void initEvent() {
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {
				List<BLDDMapping> blDDMappings = new ArrayList<>();
				
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();
					
				    com.vaadin.v7.data.Item item = table.getItem(iid);
				    
				    CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				    Label blId = (Label) (item.getItemProperty("blId").getValue());
				    Label balance = (Label) (item.getItemProperty("balance").getValue());
				    Label blRef = (Label) (item.getItemProperty("blRef").getValue());
				    TextField amount = (TextField) (item.getItemProperty("amount").getValue());
				    
				    if (select.getValue() && !StringUtils.isTrimEmpty(amount.getValue())
				    		&& new BigDecimal(amount.getValue()).compareTo(new BigDecimal(0)) > 0) {
				    	
				    	BLDDMapping tmp = new BLDDMapping();
				    	
				    	Integer id = new Integer(blId.getValue());
						
				    	Ladingbill ladingbill = ladingbillMap.get(id.intValue());
						tmp.setBl(ladingbill);
						tmp.setAmount(new BigDecimal(amount.getValue()));
						
						// 验证分配Qty
						if (!check(amount, blRef.getValue(), balance.getValue().replaceAll(",", "")))
							return ;
						
						blDDMappings.add(tmp);
						
						// 统计分配Qty
						if (assignedQtyBill.containsKey(id)) {
							BigDecimal qty = assignedQtyBill.get(id);
							qty = qty.add(new BigDecimal(amount.getValue()));
							
							assignedQtyBill.put(id, qty);
						} else {
							assignedQtyBill.put(id, new BigDecimal(amount.getValue()));
						}
				    }
				}
				
				after.afterSelected(blDDMappings, assignedQtyBill);
			} catch (Exception se) {
				NotificationUtil.error("Something is wrong!");
				submit.setEnabled(true);
//				se.printStackTrace();
			}
			
			close();
		});
	}
	
	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		table.setColumnHeader("select", "");
		table.setColumnHeader("blId", StringConstants.Bill_ID);
		table.setColumnHeader("blRef", StringConstants.Bill_Ref);
		table.setColumnHeader("weight", StringConstants.Bill_Qty);
		table.setColumnHeader("balance", StringConstants.Bal_Amount);
		table.setColumnHeader("amount", StringConstants.Qty);
		table.setPageLength(3);
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("blId", Label.class, null);
		table.addContainerProperty("blRef", Label.class, null);
		table.addContainerProperty("weight", Label.class, null);
		table.addContainerProperty("balance", Label.class, null);
		table.addContainerProperty("amount", TextField.class, null);
		
		table.setVisibleColumns("select", "blId", "blRef", "weight", "balance", "amount");
		
		List<Ladingbill> ladingbillList = blResourceMappingService.findBLByResource(resource);
		
		if (ObjectUtils.isEmpty(ladingbillList)) {
			return table;
		}
		
		int j = 1;
		
		table.removeAllItems();
		ladingbillMap = new HashMap<>();
		DecimalFormat df = new DecimalFormat("###,###,##0.000"); 
		
		for (Ladingbill tmp : ladingbillList) {
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			if (existsMap.containsKey(tmp.getId())) {
				select.setValue(true);
			}

			Label blId = new Label(tmp.getId().toString());
			
			Label blRef = new Label(tmp.getBlRef());
			
			BigDecimal BillQty = tmp.getWeight() == null ? new BigDecimal("0") : tmp.getWeight();
			Label weight = new Label(df.format(BillQty));
			if (tmp.getWeight() == null || tmp.getWeight().compareTo(new BigDecimal("0")) == 0) {
				select.setEnabled(false);
			}
			
			BigDecimal AssignedQty = new BigDecimal(0);
			if (assignedQtyBill.containsKey(tmp.getId())) {
				AssignedQty = assignedQtyBill.get(tmp.getId());
			}
			BigDecimal BalanceQty = BillQty;
			if (AssignedQty.compareTo(new BigDecimal(0)) > 0) {
				BalanceQty = BillQty.subtract(AssignedQty);
			}
			Label balance = new Label(df.format(BalanceQty));
			if (BalanceQty.compareTo(new BigDecimal("0")) == 0) {
				select.setEnabled(false);
			}
			
			TextField amount = new TextField();
			if (existsMap.containsKey(tmp.getId())) {
				amount.setValue(existsMap.get(tmp.getId()).toString());
			}
			amount.setRequiredError("Qty can not be null.");
			amount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "Qty must be a decimal up to two places precision"));
			
			select.addValueChangeListener(e -> {
				if(select.getValue()) {
					amount.setRequired(true);
				} else {
					amount.setRequired(false);
				}
			});
			
			amount.addValueChangeListener(e -> {
				check(amount, tmp.getBlRef(), balance.getValue().replaceAll(",", ""));
			});
			
			Object[] linesTypical = new Object[6];
			linesTypical[0] = select;
			linesTypical[1] = blId;
			linesTypical[2] = blRef;
			linesTypical[3] = weight;
			linesTypical[4] = balance;
			linesTypical[5] = amount;
			
			table.addItem(linesTypical, new Integer(j));
			j++;
			
			ladingbillMap.put(tmp.getId(), tmp);
		}
		
		if (table.getItemIds().size() > 7) {
			table.setPageLength(7);
		} else {
			table.setPageLength(table.getItemIds().size());
		}
	
		return table;
	}
	
	private boolean check(TextField amount, String blRef, String balance) {
		try {
        	amount.validate();
        	
        	if(amount.getValue() != null){
				String Qty = amount.getValue();
				
				if (new BigDecimal(Qty).compareTo(new BigDecimal(0)) <= 0) {
					NotificationUtil.error("Qty is greater than 0.");
					 amount.setValidationVisible(true);
					submit.setEnabled(false);
					return false;
				} else {
					if (new BigDecimal(Qty).compareTo(new BigDecimal(balance)) > 0) {
						NotificationUtil.error(blRef + " Bill excess allocation. Qty can not be greater than Balance Qty.");
						 amount.setValidationVisible(true);
						submit.setEnabled(false);
						return false;
					}
				}
			} 
        	
        	submit.setEnabled(true);
        	
        } catch (InvalidValueException e2) {
        	NotificationUtil.error(e2.getMessage());
            amount.setValidationVisible(true);
            submit.setEnabled(false);
            
            return false;
        }
		
		return true;
	}
}
