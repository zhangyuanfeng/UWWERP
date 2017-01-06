package com.bpt.ui.view.physical.Contract.MainDetail;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponent;
import com.bpt.repository.PriceComponentRepository;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PriceComponentService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Cost.AddContractCostWindow;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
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
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class EditCounterpartyResourceWindow extends Window  {
	public final static String ADD_TradePrice_VIEW = "addTradePrice";
	
	private ContractresourceService contractresourceService;
	
	private ItemService itemService;
	
	private Label Commodity;
	
	private Label Barnd;;
	
	private Table table ;
	
	private BeanItemContainer<Contractresource> container;
	
	private ApplicationContext context;

	public EditCounterpartyResourceWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption			
		center();
		
		this.context = context;
		contractresourceService = context.getBean(ContractresourceService.class);
		itemService =  context.getBean(ItemService.class);

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		Commodity = new Label("Commodity:");
		mainLayout.addComponent(Commodity);
		Barnd = new Label("Brand:");
		mainLayout.addComponent(Barnd);
		
		table = new Table();
		
		container = new BeanItemContainer<Contractresource>(Contractresource.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("resourceRef","Resource #");
		table.setColumnHeader("counterParty","Counter Party");
		table.setColumnHeader("loadPeriod","Loading Period");
		table.setColumnHeader("unloadDate","Latest Unload Date");
		table.setColumnHeader("quantity","Qty");
		table.setColumnHeader("balQty","Bal Qty");
		table.setColumnHeader("action","Action");
		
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
		
		table.addGeneratedColumn("loadPeriod", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	Date startload = elementData.getContract().getLoadStartDate();
		    	Date endLoad = elementData.getContract().getLoadEndDate();
		    	return new Label(sdf.format(startload)+" - "+sdf.format(endLoad));
		    }
		});
		
		table.addGeneratedColumn("unloadDate", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	Date startunload = elementData.getContract().getLatestUnloadDate();
		    	return new Label(sdf.format(startunload));
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Contractresource elementData = (Contractresource) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Select");
				
				editButton.addClickListener(e -> {
					ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
					view.getMainSheet().getAddShipPartyWindow().getCounterpartyResourceValue().setValue(elementData.getResourceRef());
					view.getMainSheet().getAddShipPartyWindow().getCounterpartyBal().setValue("Balance: "+elementData.getBalQty());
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
		Role.setId(1);
		container.addAll(contractresourceService.findCounterPartyResource(Role, commodity));
		Commodity.setValue("Commodity: "+commodity.getGroupId().getName());
		Barnd.setValue("Brand: "+commodity.getName());
	}
}

