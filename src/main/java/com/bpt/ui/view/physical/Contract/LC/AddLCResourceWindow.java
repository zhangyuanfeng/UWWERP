package com.bpt.ui.view.physical.Contract.LC;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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
	
	public AddLCResourceWindow(@Autowired ApplicationContext context)  {  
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
		
		Label contractRef = new Label("Contract Ref / Resource Ref ");
		contractRef.setWidth("200px");
		TextField contractRefValue = new TextField();
		Button search = new Button("Search");
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(contractRefValue);
		serachLayout.addComponent(search);
		
		search.addClickListener(e->{
			if (StringUtils.isTrimEmpty(contractRefValue.getValue())) {
				ResourceList = new ArrayList<Contractresource>();
			} else {
				ResourceList = contractResourceService.queryByCondition(KeyDecodeUtil.decode(contractRefValue.getValue()));
//				ResourceList = contractResourceService.findByContract(contractService.findByContractId(contractRefValue.getValue()));
			}
			initData();
		});
		
		table = new Table();
		
		tableIds = 1;
		
		table.setColumnHeader("select","Select");	
		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("band","Commodity");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("balquantity","Balance Quantity");
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("contractRef", Label.class,  null);
		table.addContainerProperty("resourceRef",Label.class,  null);
		table.addContainerProperty("band", Label.class, null);
		table.addContainerProperty("quantity", Label.class, null);
		table.addContainerProperty("balquantity", Label.class,  null);
		
		table.setVisibleColumns("select","contractRef","resourceRef","band","quantity","balquantity");
		
		table.setPageLength(table.getItemIds().size());
		
		mainLayout.addComponent(table);	
		// 提交
		submit = new Button("Add");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				CheckBox checkbox = (CheckBox) (item.getItemProperty("select").getValue());
				if(checkbox.getValue()){
					Label LCresourceRef = (Label) (item.getItemProperty("resourceRef").getValue());
					view.getLcSheet().getAddLCWindow().getAddLCDetailWindow().addOneRow(LCresourceRef.getValue());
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
		table.setPageLength(table.getItemIds().size());
	}


	public Letterofcredit getLc() {
		return lc;
	}


	public void setLc(Letterofcredit lc) {
		this.lc = lc;
	}
		
	
}
