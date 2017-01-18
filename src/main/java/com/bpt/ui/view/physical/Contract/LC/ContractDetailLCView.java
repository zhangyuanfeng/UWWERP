package com.bpt.ui.view.physical.Contract.LC;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.ui.view.physical.Contract.Payment.AddContractPaymentWindow;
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
public class ContractDetailLCView extends CustomComponent {


	private ApplicationContext context;

	private Contract contract;
	
	private ContractService contractService;
	
	private LCService lcService;
	
	private ContractPaymentService contractPaymentService;
	
	private LCResourceService lcResourceService;
	
	private Label ContractReference;
	
	private Table table ;
	
	private BeanItemContainer<Letterofcredit> container;
	
	private AddLCWindow addLCWindow;
	
	public ContractDetailLCView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setCaption("LC");
		
		Panel panel = new Panel();
		
		contractService = context.getBean(ContractService.class);
		
		lcService = context.getBean(LCService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		contractPaymentService = context.getBean(ContractPaymentService.class);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		ContractReference = new Label("Contract Reference:");
		mainLayout.addComponent(ContractReference);
		
		HorizontalLayout ActionLayout = new HorizontalLayout();
		
		Button newLC = new Button("New L/C");
		
		newLC.addClickListener(e -> {
			addLCWindow = new AddLCWindow(context);
			addLCWindow.initNewEvent(contract);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});
		
		ActionLayout.addComponent(newLC);
		ActionLayout.setComponentAlignment(newLC, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(ActionLayout);
		
		table = new Table();
		
		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("lcReference","L/C Reference");
		table.setColumnHeader("lcShortDesc","L/C Short Desc.");
		table.setColumnHeader("lcDate","L/C Date");
		table.setColumnHeader("imported","Import/Export");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("issuingBank","Issuing Bank");
		table.setColumnHeader("lcAmount","L/C Amount");
		table.setColumnHeader("allocatedValue","Ctr Allocated Value");
		table.setColumnHeader("balValue","Balance to Utilise");
		table.setColumnHeader("currency","L/C Currency");
		table.setColumnHeader("type","L/C Type");
		table.setColumnHeader("effectiveDate","Effective Date");
		table.setColumnHeader("expiryDate","Expiry Date");
		table.setColumnHeader("allocatedCurrValue","Allocation to Curr Contract");
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getStatus().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("issuingBank", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getIssueBank().getCompanyCode());
		    	
		    }
		});
		
		table.addGeneratedColumn("allocatedValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(lcResourceService.findTotalAmountByLC(elementData).toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("balValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Double bal = elementData.getLcAmount() - lcResourceService.findTotalAmountByLC(elementData);
	    		return new Label(bal.toString());
		    	
		    }
		});
				
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getLcCurrency().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("type", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getLcType().getName());
		    	
		    }
		});
		
		table.addGeneratedColumn("allocatedCurrValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(lcResourceService.findTotalAmountByLCAndContract(elementData, contract).toString());
		    	
		    }
		});
		
		table.setVisibleColumns("lcReference","lcShortDesc","lcDate", "imported","status","issuingBank","lcAmount","allocatedValue","balValue","currency","type","effectiveDate","expiryDate","allocatedCurrValue");
		table.setWidth("100%");
		mainLayout.addComponent(table);
		mainLayout.setExpandRatio(table, 1.0f);
		
		panel.setSizeFull();
		panel.setContent(mainLayout);
		
		setCompositionRoot(panel);
	}

	public void initDate(Contract contract){
		this.contract = contract;
		container.removeAllItems();
		container.addAll(lcResourceService.findLCByContract(contract));
		
		
	}
	
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}


}
