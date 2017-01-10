package com.bpt.ui.view.physical.Contract.Payment;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentService;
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
public class ContractPaymentView extends CustomComponent {


	private GridLayout grid;
	private ApplicationContext context;
	private TextField searchText;
	
	private Contract contract;
	
	private Table table ;
	
	private ContractService contractService;
	
	private ContractPaymentService contractPaymentService;
	
	private BeanItemContainer<ContractPayment> container;
	
	private Label ContractReference;
	
	private AddContractPaymentWindow addContractPaymentWindow;

	public ContractPaymentView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("Payment");
		
		contractPaymentService = context.getBean(ContractPaymentService.class);
		
		Panel panel = new Panel();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		ContractReference = new Label("Contract Reference:");
		mainLayout.addComponent(ContractReference);
		
		table = new Table();
		
		Button addContract = new Button("New Payment");
		
		addContract.addClickListener(e -> {
			addContractPaymentWindow = new AddContractPaymentWindow(context);
			addContractPaymentWindow.initNewEvent(contract);
			addContractPaymentWindow.setWidth("1200");
			UI.getCurrent().addWindow(addContractPaymentWindow);
		});
		
		container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("paymentRef","Payment Ref");
		table.setColumnHeader("counterParty","Counterparty");
		table.setColumnHeader("paymentTerm","Payment Term");
		table.setColumnHeader("amount","Amount");
		table.setColumnHeader("currency","Currency");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("estPaymentDate","Est. Payment Date");
		table.setColumnHeader("paymentDate","Payment Date");
		table.setColumnHeader("requestPaymentDate","Request Date");
		table.setColumnHeader("requestBy","Request By");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("detail","Detail");
		table.setColumnHeader("Action","Action");
		
		
		table.addGeneratedColumn("counterParty", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getCounterparty().getCompanyName());
		    	
		    }
		});
		
		table.addGeneratedColumn("paymentTerm", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getPaymentTerm().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getPaymentStatus().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getCurrency().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("requestBy", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getRequester().getFirstname() + elementData.getRequester().getLastname());
		    	
		    }
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
	    		return new Label(elementData.getPaymentStatus().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractPayment elementData = (ContractPayment) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				Button editButton = new Button("Edit");
				editButton.addClickListener(e -> {
					addContractPaymentWindow = new AddContractPaymentWindow(context);
					addContractPaymentWindow.initEditData(elementData);
					addContractPaymentWindow.setWidth("1200");
					UI.getCurrent().addWindow(addContractPaymentWindow);
				});
				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("paymentRef","counterParty","paymentTerm", "amount","currency","estPaymentDate","paymentDate","requestPaymentDate","requestBy","status","detail","Action");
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
		container.addAll(contractPaymentService.findByContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


	public AddContractPaymentWindow getAddContractPaymentWindow() {
		return addContractPaymentWindow;
	}


	public void setAddContractPaymentWindow(AddContractPaymentWindow addContractPaymentWindow) {
		this.addContractPaymentWindow = addContractPaymentWindow;
	}


}
