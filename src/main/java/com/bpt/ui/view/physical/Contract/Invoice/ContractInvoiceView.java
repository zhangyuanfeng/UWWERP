package com.bpt.ui.view.physical.Contract.Invoice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.service.ContractInvoiceService;
import com.bpt.ui.component.ERPPanel;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractInvoiceView extends CustomComponent  implements View, InvoiceRefresh{


	private Contract contract;
	
	private Table table ;
	
	private ContractInvoiceService contractInvoiceService;
	
	private BeanItemContainer<ContractInvoice> container;
	
	private Label ContractReference;
	
	private AddContractInvoiceWindow addContractInvoiceWindow;

	private ERPPanel panel;
	
	public ContractInvoiceView(@Autowired ApplicationContext context) {
		contract = new Contract();
		setCaption("Invoice");
			
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		
		
		//主框架
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);
		
		//自定义容器
		panel = new ERPPanel();
		panel.setHeader("Contract Reference:");
		mainLayout.addComponent(panel);
		
		//表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);
		
		//按钮
		Button addContract = new Button("New Invoice");
		addContract.addStyleName("erp-btn erp-primary");
		addContract.addClickListener(e -> {
			addContractInvoiceWindow = new AddContractInvoiceWindow(context, ContractInvoiceView.this);
			addContractInvoiceWindow.initNewEvent(contract);
			addContractInvoiceWindow.setContract(contract);
			addContractInvoiceWindow.setWidth("1500");
			UI.getCurrent().addWindow(addContractInvoiceWindow);
		});
		panel.addHeaderComponents(addContract);
		
		//
		container = new BeanItemContainer<ContractInvoice>(ContractInvoice.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("invoiceRef","Invoice Ref");
		table.setColumnHeader("invoiceType","Invoice Type");
		table.setColumnHeader("counterParty","Counterparty");
		table.setColumnHeader("amount","Amount");
		table.setColumnHeader("currency","Currency");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("createDate","Invoice Date");
		table.setColumnHeader("detail","Detail");
		table.setColumnHeader("Action","Action");
		
		table.addGeneratedColumn("invoiceType", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractInvoice elementData = (ContractInvoice) itemId;
		    	if(elementData.getInvoiceType()!=null){
		    		return new Label(elementData.getInvoiceType().getName());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
	
		table.addGeneratedColumn("counterParty", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractInvoice elementData = (ContractInvoice) itemId;
			    	if(elementData.getCounterpartyId()!=null){
			    		return new Label(elementData.getCounterpartyId().getCompanyName());
			    	}else{
			    		return new Label();
			    	}
			    	
		    }
		});
	
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractInvoice elementData = (ContractInvoice) itemId;
		    	if(elementData.getCurrency()!=null){
		    		return new Label(elementData.getCurrency().getName());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractInvoice elementData = (ContractInvoice) itemId;
		    	if(elementData.getInvoiceStatusId()!=null)
		    		return new Label(elementData.getInvoiceStatusId().getName());
		    	else 
		    		return new Label();
		    	
		    }
		});

		
		table.addGeneratedColumn("Action", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	ContractInvoice elementData = (ContractInvoice) itemId;
		    	HorizontalLayout operationLayout = new HorizontalLayout();
				if(elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_DRAFT){
					Button editButton = new Button("Edit");
					editButton.addClickListener(e -> {
						addContractInvoiceWindow = new AddContractInvoiceWindow(context, ContractInvoiceView.this);
						addContractInvoiceWindow.initEditData(elementData);
						addContractInvoiceWindow.setContract(null);
						addContractInvoiceWindow.setWidth("1500");
						UI.getCurrent().addWindow(addContractInvoiceWindow);
					});
					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);
				}
				
				Button editButton = new Button("Browse");
				editButton.addClickListener(e -> {
					ViewContractInvoiceWindow viewContractInvoiceWindow = new ViewContractInvoiceWindow(context, ContractInvoiceView.this);
					viewContractInvoiceWindow.initEditData(elementData);
					viewContractInvoiceWindow.setWidth("1500");
					UI.getCurrent().addWindow(viewContractInvoiceWindow);
				});
				
				if(elementData.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_APPROVED){
					Button completeButton = new Button("Complete");
					completeButton.addClickListener(e -> {
						CompleteInvoiceWindow viewContractInvoiceWindow = new CompleteInvoiceWindow(context, ContractInvoiceView.this);
						viewContractInvoiceWindow.initEditData(elementData);
						viewContractInvoiceWindow.setWidth("1500");
						UI.getCurrent().addWindow(viewContractInvoiceWindow);
					});
					
					editButton.addStyleName("link erp-txt-blue");
					operationLayout.addComponents(completeButton);
				}
				
				
				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);
				return operationLayout;
		    }
		});
		
		table.setVisibleColumns("invoiceRef","invoiceType","counterParty", "amount","currency","status","createDate","detail","Action");
		table.setWidth("100%");
		
	}


	public void initDate(Contract contract){
		this.contract = contract;
		panel.setHeader("Contract Reference: "+contract.getContractId());
		container.removeAllItems();
		container.addAll(contractInvoiceService.findByContract(contract));
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


	public AddContractInvoiceWindow getAddContractInvoiceWindow() {
		return addContractInvoiceWindow;
	}


	public void setAddContractInvoiceWindow(AddContractInvoiceWindow addContractInvoiceWindow) {
		this.addContractInvoiceWindow = addContractInvoiceWindow;
	}


	@Override
	public void refresh() {
		// TODO Auto-generated method stub
		initDate(contract);
	}


	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}





}
