package com.bpt.ui.view.physical.intention.detail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class EditIntentionCounterpartyResourceWindow extends Window{
	public final static String ADD_TradePrice_VIEW = "addTradePrice";
	
	private ContractresourceService contractresourceService;
	
	private ContractStatusService contractStatusService;
	
	private BLResourceMappingService blResourceMappingService;
	
	private Label Commodity;
	
	private Label Barnd;;
	
	private Table table ;
	
	private BeanItemContainer<Contractresource> container;
	
	
	private TextField textField;

	public EditIntentionCounterpartyResourceWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption			
		center();
		
		contractresourceService = context.getBean(ContractresourceService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		
		
		List<ContractStatus> activeStatusList = new ArrayList<>();
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("1"));
		activeStatusList.addAll(contractStatusService.findByActiveResourceFlag("2"));

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		Commodity = new Label(StringConstants.COMMODITY);
		mainLayout.addComponent(Commodity);
		Barnd = new Label("Brand:");
		mainLayout.addComponent(Barnd);
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		container = new BeanItemContainer<Contractresource>(Contractresource.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("resourceRef",StringConstants.RESOURCE_REF);
		table.setColumnHeader("counterParty",StringConstants.OFFER_COUNTERY_PARTY);
		table.setColumnHeader("loadPeriod",StringConstants.Laycan_Period);
		table.setColumnHeader("unloadDate",StringConstants.Latest_Arrival_Date);
		table.setColumnHeader("quantity",StringConstants.Qty);
		table.setColumnHeader("balQty",StringConstants.BAL_Qty);
		table.setColumnHeader("action",StringConstants.ACTION);
		
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd"); 
		
		table.addGeneratedColumn("counterParty", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	if(elementData.getContract().getCounterpartyId() !=null){
		    		return new Label(elementData.getContract().getCounterpartyId().getCompanyCode());
		    	}else return new Label();
		    }
		});
		
		table.addGeneratedColumn("balQty", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				Contractresource elementData = (Contractresource) itemId;
				BigDecimal importBLQty =  blResourceMappingService.getLoadTotalQty(elementData);
				if(importBLQty==null||importBLQty.compareTo(new BigDecimal("0"))<=0){
					importBLQty = elementData.getQuantity();
				}
				
				List<Contractresource> exportresoucreList =  contractresourceService.findByCounterpartyActiveResourceId(elementData.getId(),activeStatusList);
				
				BigDecimal exportTotalQty =  new BigDecimal("0");
				for(Contractresource exportItem:exportresoucreList){
					BigDecimal exportQty =  blResourceMappingService.getLoadTotalQty(exportItem);
					if(exportQty==null||exportQty.compareTo(new BigDecimal("0"))<=0){
						exportTotalQty = exportTotalQty.add(exportItem.getQuantity());
					}else{
						exportTotalQty = exportTotalQty.add(exportQty);
					}	
				}
				
				return new Label(importBLQty.subtract(exportTotalQty).toString());

			}
		});
		
		table.addGeneratedColumn("loadPeriod", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	Date startload = elementData.getLaycanStartDate();
		    	Date endLoad = elementData.getLaycanEndDate();
		    	if(startload!=null&&endLoad!=null)
		    		return new Label(sdf.format(startload)+" - "+sdf.format(endLoad));
		    	else
		    		return new Label();
		    }
		});
		
		table.addGeneratedColumn("unloadDate", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	Date startunload = elementData.getLatestArrivalPeriodDate();
		    	if(startunload!=null)
		    		return new Label(sdf.format(startunload));
		    	else return new Label();
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button(StringConstants.Select);
				
				editButton.addClickListener(e -> {					
					getTextField(textField).setValue(elementData.getResourceRef());
					close();
				});
				
				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				return operationLayout;
		    }
		});
		
		table.setPageLength(table.getItemIds().size());
		table.setVisibleColumns("resourceRef","counterParty", "loadPeriod","unloadDate","quantity","balQty","action");
		
		mainLayout.addComponent(table);
		
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}
	
	public void inint(Commodity commodity){
		Item Role = new Item();
		Role.setId(ItemConstants.ITEM_BUYER);
		container.addAll(contractresourceService.findActiveCounterPartyResource(Role, commodity,getCurrentUser()));
		Commodity.setValue("Commodity: "+commodity.getGroup().getName());
		Barnd.setValue("Brand: "+commodity.getName());
	}
	
	public TextField getTextField(TextField textField){
		return textField;		
	}
	
	public void  setTextField(TextField textField){
		this.textField=textField;		
	}
	
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}

