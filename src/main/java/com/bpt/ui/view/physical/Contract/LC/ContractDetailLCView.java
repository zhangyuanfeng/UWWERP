package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.util.List;

import org.apache.poi.ss.formula.functions.Column;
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
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.physical.Contract.Payment.AddContractPaymentWindow;
import com.bpt.util.StringUtils;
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
public class ContractDetailLCView extends CustomComponent implements LCRefresh {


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
	
	private ERPPanel panel;
	
	public ContractDetailLCView(@Autowired ApplicationContext context) {
		this.context = context;
		contract = new Contract();
		setSizeFull();
		setCaption("LC");

		

		contractService = context.getBean(ContractService.class);
		
		lcService = context.getBean(LCService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		contractPaymentService = context.getBean(ContractPaymentService.class);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);
		
		//自定义容器
		panel = new ERPPanel();
		panel.setHeader("Contract Reference:");
		mainLayout.addComponent(panel);
		
		//按钮
		Button newLC = new Button("New L/C");
		newLC.addStyleName("erp-btn erp-primary");
		newLC.addClickListener(e -> {
			addLCWindow = new AddLCWindow(context, ContractDetailLCView.this);
			addLCWindow.initDate(contract);
			addLCWindow.setWidth("1200");
			UI.getCurrent().addWindow(addLCWindow);
		});
		panel.addHeaderComponents(newLC);
		
		//表格
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		panel.addBodyContent(table);
		
		container = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		table.setContainerDataSource(container);
		
		table.setColumnHeader("lcReference","L/C Reference");
		table.setColumnHeader("lcShortDesc","L/C Short Desc.");
		table.setColumnHeader("lcDate","L/C Date");
		table.setColumnHeader("imported","Import/Export");
		table.setColumnHeader("status","Status");
		table.setColumnHeader("issuingBank","Issuing Bank");
		table.setColumnHeader("lcAmount","L/C Amount");
//		table.setColumnHeader("allocatedValue","Ctr Allocated Value");
//		table.setColumnHeader("balValue","Balance to Utilise");
		table.setColumnHeader("currency","L/C Currency");
		table.setColumnHeader("type","L/C Type");
//		table.setColumnHeader("effectiveDate","Effective Date");
		table.setColumnHeader("expiryDate","Expiry Date");
		table.setColumnHeader("allocatedCurrValue","Allocation to Curr Contract");
		table.setColumnHeader("action","Action");
		
		table.addGeneratedColumn("lcReference", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Button reference = new Button(elementData.getLcReference());
		    	if (StringUtils.isTrimEmpty(elementData.getLcReference()))
		    		reference.setCaption(elementData.getId().toString());
		    	reference.setStyleName("link");
		    	reference.addClickListener(e->{
					addLCWindow = new AddLCWindow(context, ContractDetailLCView.this);
					addLCWindow.initEditLCData(elementData, contract);
					addLCWindow.setWidth("1200");
					UI.getCurrent().addWindow(addLCWindow);
		    	});
		    		
	    		return reference;
		    	
		    }
		});
		
		table.addGeneratedColumn("status", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
	    		return new Label(elementData.getStatus().getName());
		    	
		    }
		});
		

		table.addGeneratedColumn("lcAmount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(elementData.getLcAmount());
	    		return new Label(sMoney);
		    	
		    }
		});
		
		table.addGeneratedColumn("issuingBank", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getIssueBank()!= null){
		    		return new Label(elementData.getIssueBank().getCompanyCode());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
/*		table.addGeneratedColumn("allocatedValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId; 		
		    	Double currValue = lcResourceService.findTotalAmountByLC(elementData);
		    	if(currValue!= null){
		    		DecimalFormat format = new DecimalFormat("#.00");
		    		String sMoney = format.format(currValue);
		    		return new Label(sMoney);
		    	}else{
		    		return new Label();
		    	}
		    	
		    	
		    }
		});
*/		
/*		table.addGeneratedColumn("balValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Double bal = elementData.getLcAmount();
				Double used = lcResourceService.findTotalAmountByLC(elementData);
				if(used !=null)
						bal = bal - used;
				DecimalFormat format = new DecimalFormat("#.00");
				String sMoney = format.format(bal);
	    		return new Label(sMoney);
		    	
		    }
		});
*/				
		table.addGeneratedColumn("currency", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getLcCurrency()!= null){
		    		return new Label(elementData.getLcCurrency().getName());
		    	}else{
		    		return new Label();
		    	}

		    	
		    }
		});
		
		table.addGeneratedColumn("type", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	if(elementData.getLcType()!= null){
		    		return new Label(elementData.getLcType().getName());
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
		table.addGeneratedColumn("allocatedCurrValue", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	Letterofcredit elementData = (Letterofcredit) itemId;
		    	Double currValue = lcResourceService.findTotalAmountByLCAndContract(elementData, contract);
		    	if(currValue!= null){
		    		DecimalFormat format = new DecimalFormat("#.00");
		    		String sMoney = format.format(lcResourceService.findTotalAmountByLCAndContract(elementData, contract));
		    		return new Label(sMoney);
		    	}else{
		    		return new Label();
		    	}
		    	
		    }
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				Letterofcredit elementData = (Letterofcredit) itemId;
				HorizontalLayout horLayout=new HorizontalLayout();				
				Button BrowseBtn=new Button("Browse");
				BrowseBtn.addStyleName("link");
				BrowseBtn.addClickListener(e->{
					BrowseLCWindow browseLCWindow =new BrowseLCWindow(context);	
					browseLCWindow.initBrowseData(elementData);
					browseLCWindow.setWidth("1200px");
					UI.getCurrent().addWindow(browseLCWindow);
				});
				horLayout.addComponents(BrowseBtn);
				return horLayout;
			}
		});
		
//		table.setVisibleColumns("lcReference","lcShortDesc","lcDate", "imported","status","issuingBank","lcAmount","allocatedValue","balValue","currency","type","effectiveDate","expiryDate","allocatedCurrValue","action");
		table.setVisibleColumns("lcReference","lcShortDesc","lcDate", "imported","status","issuingBank","lcAmount","currency","type","expiryDate","allocatedCurrValue","action");
		table.setWidth("100%");
		table.setPageLength(14);
		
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

	public AddLCWindow getAddLCWindow() {
		return addLCWindow;
	}

	public void setAddLCWindow(AddLCWindow addLCWindow) {
		this.addLCWindow = addLCWindow;
	}

	@Override
	public void refresh(Contract contract) {
		initDate(contract);
	}


}
