package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddLCResourceWindow extends Window {
	
	private Button submit;
	
	private ContractService contractService;
	
	private ContractresourceService contractResourceService;
	
	private LCResourceService lcResourceService;
	
	private ItemService itemService;
	
	private ApplicationContext context;
	
	private Table table;
	
	private int tableIds;
	
	private List<Contractresource> ResourceList;
	
	private Letterofcredit lc;
	
	@Autowired
	private CommodityService commodityService;
	
	// 2017-02-21 BE-49
	private ComboBox contractComboBox;
	private Set<Integer> existSet;
	
	private AddLCDetailWindow addLCDetailWindow;
	
	public AddLCResourceWindow(@Autowired ApplicationContext context, Contract contract,AddLCDetailWindow addLCDetailWindow)  {  
		super(); // Set window caption			
		center();
		this.addLCDetailWindow = addLCDetailWindow;
		contractService = context.getBean(ContractService.class);
		
		contractResourceService = context.getBean(ContractresourceService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		itemService = context.getBean(ItemService.class);
		
		commodityService = context.getBean(CommodityService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);	
		
		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		contractComboBox = new ComboBox();
		BeanItemContainer<Contract> contractContainer = new BeanItemContainer<Contract>(Contract.class);
		List<Contract> list = contractService.findAll();
		contractContainer.addAll(list);
		contractComboBox.setContainerDataSource(contractContainer);
		contractComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractComboBox.setItemCaptionPropertyId("contractId");
		contractComboBox.setValue(contract);
		
//		if (contract == null || contract.getId() == 0) {
//			contractComboBox.setReadOnly(false);
//		} else {
//			contractComboBox.setReadOnly(true);
//		}
		
		Label space1 = new Label("");
		space1.setWidth("20px");
		
		Label resourceRef = new Label(StringConstants.RESOURCE_REF);
		TextField resourceRefValue = new TextField();
		Button search = new Button("Search");
		search.addStyleName("erp-btn erp-primary");
		Label space2 = new Label("");
		space2.setWidth("20px");
		
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(contractComboBox);
		serachLayout.addComponent(space1);
		serachLayout.addComponent(resourceRef);
		serachLayout.setComponentAlignment(resourceRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(resourceRefValue);
		serachLayout.addComponent(space2);
		serachLayout.addComponent(search);
		
		search.addClickListener(e->{
			if(contractComboBox.getValue() == null && StringUtils.isTrimEmpty(resourceRefValue.getValue())) {
				NotificationUtil.show("Please enter a query condition.");
				return ;
			}
			
			if(contractComboBox.getValue() == null) {
				NotificationUtil.show("Please select a Contract.");
				return ;
			}
			
			Contract tmp = contract;
			if (contract == null || contract.getId() == null) {
				if (contractComboBox.getValue() != null) {
					tmp = (Contract) contractComboBox.getValue();
				}
			} 
			
			ResourceList = contractResourceService.findByContractAndResourceRef(tmp.getId(), resourceRefValue.getValue());
			
			initData();
		});
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select",StringConstants.Select);	
		table.setColumnHeader("contractRef",StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resourceRef",StringConstants.RESOURCE_REF);
		table.setColumnHeader("band",StringConstants.COMMODITY);
		table.setColumnHeader("quantity",StringConstants.Total_Quantity);
		table.setColumnHeader("balquantity",StringConstants.BAL_Quantity);
		
		table.setPageLength(3);
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("contractRef", Label.class,  null);
		table.addContainerProperty("resourceRef",Label.class,  null);
		table.addContainerProperty("band", Label.class, null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class,  null);
		
		table.setVisibleColumns("select","contractRef","resourceRef","band","quantity","balquantity");
		
		mainLayout.addComponent(table);	
		// 提交
		submit = new Button("Add");
		submit.addStyleName("erp-btn erp-primary");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			AddLCDetailWindow window = addLCDetailWindow;
			
			if (window != null) {
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();
					com.vaadin.v7.data.Item item = table.getItem(iid);
					CheckBox checkbox = (CheckBox) (item.getItemProperty("select").getValue());
					if(checkbox.getValue() && checkbox.isEnabled()){
						Label LCresourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
						window.addOneRow(LCresourceRef.getValue());
					}
				}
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


	public void initData(){
		table.removeAllItems();
		tableIds = 1;
		for(Contractresource resourceDetail:ResourceList){
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			if (!ObjectUtils.isEmpty(existSet) && existSet.contains(resourceDetail.getId())) {
				select.setValue(true);
				select.setEnabled(false);
			}
			
			Label contractRef = new Label(resourceDetail.getContract().getContractId());
			Label resourceRef = new Label(resourceDetail.getResourceRef());
			Label brand = new Label();
			Commodity commodity = commodityService.findById(resourceDetail.getCommodityId());
			if (commodity != null)
				brand.setValue(commodity.getName());
			Label quantity = new Label("0.0");
			if (resourceDetail.getQuantity() != null)
				quantity.setValue(FormatUtil.formatBigDecimal(resourceDetail.getQuantity()));
			Item stausBank = itemService.findById(ItemConstants.ITEM_LC_BANK_REJECT);
			Item stausCancel = itemService.findById(ItemConstants.ITEM_LC_BANK_Cancel);
			
			List<Item> status = new Vector();
			status.add(stausBank);
			status.add(stausCancel);
			BigDecimal bal = resourceDetail.getQuantity().compareTo(new BigDecimal("0")) == 0 ? new BigDecimal("0") : resourceDetail.getQuantity();
			BigDecimal used ;
			if(lc==null){
				used = lcResourceService.findTotalAmountByLCAndResource(status, resourceDetail);
			}else{
				used = lcResourceService.findTotalAmountByLCAndResourceAndLC(status, resourceDetail, lc);
			}
			if(used !=null)
					bal = bal.subtract(used);
			Label balquantity = new Label(FormatUtil.formatBigDecimal(bal));
			
			if (bal.compareTo(new BigDecimal("0")) <= 0)
				select.setEnabled(false);
			
			Object[] linesTypical = new Object[6] ;
			linesTypical[0] = select;
			linesTypical[1] = contractRef;
			linesTypical[2] = resourceRef;
			linesTypical[3] = brand;
			linesTypical[4] = quantity;
			linesTypical[5] = balquantity;

    		table.addItem(linesTypical , new Integer(tableIds));
    		tableIds++;
		}
	}


	public Letterofcredit getLc() {
		return lc;
	}


	public void setData(Letterofcredit lc, Set<Integer> existSet) {
		this.lc = lc;
		this.existSet = existSet;
	}
}
