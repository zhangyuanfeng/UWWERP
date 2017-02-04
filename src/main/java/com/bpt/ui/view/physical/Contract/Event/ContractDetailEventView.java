package com.bpt.ui.view.physical.Contract.Event;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.MainDetail.AddCommodityWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.ContractDetailAddView;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.themes.ValoTheme;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractDetailEventView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;
	
	private Table table ;
	
	private ContractService contractService;
	
	private ContractShipmentEventService contractShipmentEventService;
	
	private BeanItemContainer<ContractShipmentEvent> container;
	
	private Label ContractReference;
	

	public ContractDetailEventView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("Contract Event");
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		Panel panel = new Panel();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		ContractReference = new Label("Contract Reference:");
		mainLayout.addComponent(ContractReference);
		
		table = new Table();
		
		Button addContract = new Button("New Event");
		addContract.addClickListener(e -> {
			AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
			addContractEventWindow.initNewEvent(contract);
			addContractEventWindow.setWidth("500");
			UI.getCurrent().addWindow(addContractEventWindow);
		});
		
		container = new BeanItemContainer<ContractShipmentEvent>(ContractShipmentEvent.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("eventType","Event Type");
		table.setColumnHeader("eventName","Event Name");
		table.setColumnHeader("eventTime","Event Time");
		table.setColumnHeader("locationName","Location");
		table.setColumnHeader("Vessel","Vessel");
		table.setColumnHeader("Detail","Detail");
		table.setColumnHeader("Action","Action");
		
		table.addGeneratedColumn("eventType", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
	    		return new Label(elementData.getEventId().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("Detail", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
	    		return new Label(elementData.getDetail());
		    	
		    }
		});
		
		table.addGeneratedColumn("eventName", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
		    		return new Label(elementData.getEventName());
		    	
		    }
		});
		
		table.addGeneratedColumn("locationName", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
		    	if(elementData.getLocation()!=null)
		    		return new Label(elementData.getLocation().getCity().getName()+","+elementData.getLocation().getCountry().getName());
		    	else return new Label();
		    	
		    }
		});
		
		table.addGeneratedColumn("Vessel", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
		    	if(elementData.getVessel()!=null)
		    		return new Label(elementData.getVessel().getName());
		    	else return new Label();
		    	
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractShipmentEvent elementData = (ContractShipmentEvent) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				
				editButton.addClickListener(e -> {
					AddContractEventWindow addContractEventWindow = new AddContractEventWindow(context);
					addContractEventWindow.initEditData(elementData);
					addContractEventWindow.setWidth("500");
					UI.getCurrent().addWindow(addContractEventWindow);
				});				
				editButton.setStyleName("link");
				
				Button BrowseBtn=new Button("Browse");
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e->{
					BrowseContractEventWindow browseContractEventWindow =new BrowseContractEventWindow();
					browseContractEventWindow.initBrowseData(elementData);
					browseContractEventWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseContractEventWindow);
				});
				operationLayout.addComponents(editButton,BrowseBtn);
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("eventType","eventName", "eventTime","locationName","Vessel","Detail","Action");
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		mainLayout.addComponent(addContract);
		
		
		panel.setSizeFull();
		panel.setContent(mainLayout);
		
		setCompositionRoot(panel);
	}


	public void initDate(Contract contract){
		this.contract = contract;
		
		ContractReference.setValue("Contract Reference: "+contract.getContractId());
		container.removeAllItems();
		container.addAll(contractShipmentEventService.findByContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


}
