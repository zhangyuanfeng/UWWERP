package com.bpt.ui.view.physical.Contract.LC;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.View;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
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
public class AddLCResourceWindow extends Window {
	
	private Button submit;
	
	private ContractService contractService;
	
	private ContractresourceService contractResourceService;
	
	private LCResourceService lcResourceService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private int tableIds;
	
	private List<Contractresource> ResourceList;
	
	private Letterofcredit lc;
	
	// 2017-02-21 BE-49
	private ComboBox contractComboBox;
	private Set<Integer> existSet;
	
	public AddLCResourceWindow(@Autowired ApplicationContext context, Contract contract)  {  
		super(); // Set window caption			
		center();
		
		contractService = context.getBean(ContractService.class);
		
		contractResourceService = context.getBean(ContractresourceService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);	
		
		Label contractRef = new Label("Contract Ref　");
		contractComboBox = new ComboBox();
		BeanItemContainer<Contract> contractContainer = new BeanItemContainer<Contract>(Contract.class);
		List<Contract> list = contractService.findAll();
		contractContainer.addAll(list);
		contractComboBox.setContainerDataSource(contractContainer);
		contractComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractComboBox.setItemCaptionPropertyId("contractId");
		contractComboBox.setValue(contract);
		
		if (contract == null || contract.getId() == 0) {
			contractComboBox.setReadOnly(false);
		} else {
			contractComboBox.setReadOnly(true);
		}
		
		Label space1 = new Label("");
		space1.setWidth("20px");
		
		Label resourceRef = new Label("Resource Ref　");
		TextField resourceRefValue = new TextField();
		Button search = new Button("Search");
		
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
				Notification.show("Please enter a query condition.");
				return ;
			}
			
			if(contractComboBox.getValue() == null) {
				Notification.show("Please select a Contract.");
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
		table.setColumnHeader("select","Select");	
		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("band","Commodity");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("balquantity","Balance Quantity");
		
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
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			AddLCDetailWindow window = null;
			
			View currentView = UI.getCurrent().getNavigator().getCurrentView();
			if (currentView instanceof LCView) {
				LCView view = (LCView) currentView;
				
				window = view.getAddLCWindow().getAddLCDetailWindow();
			} else if (currentView instanceof ContractDetail) {
				ContractDetail view = (ContractDetail) currentView;
				
				window = view.getLcSheet().getAddLCWindow().getAddLCDetailWindow();
			}
			
			if (window != null) {
				for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
					int iid = (Integer) ids.next();
					com.vaadin.data.Item item = table.getItem(iid);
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
			if (!ObjectUtils.isEmpty(existSet) && existSet.contains(resourceDetail.getId())) {
				select.setValue(true);
				select.setEnabled(false);
			}
			
			Label contractRef = new Label(resourceDetail.getContract().getContractId());
			Label resourceRef = new Label(resourceDetail.getResourceRef());
			Label brand = new Label(resourceDetail.getCommodity().getName());
			Label quantity = new Label(resourceDetail.getQuantity().toString());
			Item staus = new Item();
			staus.setId(ItemConstants.ITEM_BANK);
			Double bal = resourceDetail.getQuantity();
			Double used ;
			if(lc==null){
				used = lcResourceService.findTotalAmountByLCAndResource(staus, resourceDetail);
			}else{
				used = lcResourceService.findTotalAmountByLCAndResourceAndLC(staus, resourceDetail, lc);
			}
			if(used !=null)
					bal = bal - used;
			Label balquantity = new Label(bal.toString());
			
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
