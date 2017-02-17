package com.bpt.ui.view.physical.Contract.Cost;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractCostService;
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
public class ContractCostEventView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;
	
	private Table table ;
	
	private ContractService contractService;
	
	private ContractCostService contractCostService;
	
	private BeanItemContainer<ContractCost> container;
	
	private Label ContractReference;
	

	public ContractCostEventView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("Contract Cost");
		
		contractCostService = context.getBean(ContractCostService.class);
		
		Panel panel = new Panel();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		mainLayout.addStyleName("erp-box-block erp-p-15");
		
		ContractReference = new Label("Contract Reference:");
		mainLayout.addComponent(ContractReference);
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		
		Button addContract = new Button("New Cost");
		addContract.addStyleName("erp-btn erp-primary erp-mt-10");
		addContract.addClickListener(e -> {
			AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context);
			addContractEventWindow.initNewEvent(contract);
			addContractEventWindow.setWidth("500");
			UI.getCurrent().addWindow(addContractEventWindow);
		});
		
		container = new BeanItemContainer<ContractCost>(ContractCost.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("contractResource","Cost Center");
		table.setColumnHeader("costType","Cost Type");
		table.setColumnHeader("counterparty","Counterparty");
		table.setColumnHeader("date","Charge Time");
		table.setColumnHeader("amount","Amount");
		table.setColumnHeader("currency","Currency");
		table.setColumnHeader("detail","Detail");
		table.setColumnHeader("Action","Action");
		
		table.addGeneratedColumn("contractResource", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractCost elementData = (ContractCost) itemId;
		    	if(elementData.getContractresource()!=null){
		    		return new Label(elementData.getContractresource().getResourceRef());
		    	}else{
		    		return new Label(elementData.getContract().getContractId());
		    	}
		    	
		    }
		});
		
		table.addGeneratedColumn("costType", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractCost elementData = (ContractCost) itemId;
	    		return new Label(elementData.getCostType().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("counterparty", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractCost elementData = (ContractCost) itemId;
	    		return new Label(elementData.getCompany().getCompanyCode());
		    	
		    }
		});
		
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractCost elementData = (ContractCost) itemId;
		    		return new Label(elementData.getCurrency().getName());
		    	
		    }
		});
		
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractCost elementData = (ContractCost) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				
				editButton.addClickListener(e -> {
					AddContractCostWindow addContractEventWindow = new AddContractCostWindow(context);
					addContractEventWindow.initEditData(elementData);
					addContractEventWindow.setWidth("500");
					UI.getCurrent().addWindow(addContractEventWindow);
				});				
				editButton.setStyleName("link");
				
				Button BrowseBtn=new Button("Browse");
				BrowseBtn.setStyleName("link");
				BrowseBtn.addClickListener(e->{
					BrowseContractCostWindow browseContractCostWindow =new BrowseContractCostWindow();
					browseContractCostWindow.initBrowseData(elementData);
					browseContractCostWindow.setWidth("500px");
					UI.getCurrent().addWindow(browseContractCostWindow);
				});
				operationLayout.addComponents(editButton,BrowseBtn);
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("contractResource","costType","counterparty","date", "amount","currency","detail","Action");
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
		container.addAll(contractCostService.findByContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


}
