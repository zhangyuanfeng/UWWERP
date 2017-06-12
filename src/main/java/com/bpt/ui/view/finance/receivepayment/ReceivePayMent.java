package com.bpt.ui.view.finance.receivepayment;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.finance.FinanceView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = ReceivePayMent.RECEIVEPAYMENT_VIEW)
public class ReceivePayMent extends CustomComponent implements BaseView{

	public final static String RECEIVEPAYMENT_VIEW = "receivePayMentView";
	private BeanItemContainer<ContractPayment> container;
	private Table table;
	private ApplicationContext context;
	private ContractPaymentService contractPaymentService;
	private ContractService contractService;
	private Button addBtn;
	
	
	public ReceivePayMent(@Autowired ApplicationContext context){
		this.context=context;
		contractPaymentService=context.getBean(ContractPaymentService.class);
		contractService=context.getBean(ContractService.class);
		initUI();
		initData();
		initEvent();
	}
	
	public void initUI(){
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		
		HorizontalLayout btnLayout=new HorizontalLayout();
		btnLayout.setWidth("100%");
		addBtn=new Button(StringConstants.Add_Payment);
		addBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(addBtn);
		btnLayout.setComponentAlignment(addBtn, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(btnLayout);
		
		// 表格数据布局
		VerticalLayout contentLayout = new VerticalLayout();
		contentLayout.setSpacing(true);
		contentLayout.setSizeFull();
		mainLayout.addComponent(contentLayout);
		mainLayout.setExpandRatio(contentLayout, 1f);

		// 数据表
		Table table = buildTable();
		table.setSizeFull();
		contentLayout.addComponent(table);
		contentLayout.setExpandRatio(table, 1.0f);
       	
		setCompositionRoot(mainLayout);
		setSizeFull();

	}
	
	public Table buildTable(){
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
    	container = new BeanItemContainer<ContractPayment>(ContractPayment.class);
		table.setContainerDataSource(container);

		table.setColumnHeader("paymentRef", StringConstants.Payment_Ref);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("paymentTerm", StringConstants.Payment_Terms);
		table.setColumnHeader("amount", StringConstants.AMOUNT);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("paymentStatus", StringConstants.STATUS);
		table.setColumnHeader("payRole", StringConstants.Payment_Role);
		table.setColumnHeader("bank", StringConstants.Bank);
		table.setColumnHeader("bankAccount", StringConstants.USER_ACCOUNT);
		table.setColumnHeader("contractId", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("mode", StringConstants.Mode);
		table.setColumnHeader("paymentDate", StringConstants.Payment_Date);
		table.setColumnHeader("createTime", StringConstants.Create_Time);
		table.setColumnHeader("createBy", StringConstants.Creat_By);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addGeneratedColumn("paymentRef", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentRef());
			}
		});
		
		table.addGeneratedColumn("paymentStatus", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPaymentStatus().getName());

			}
		});
				
		table.addGeneratedColumn("counterParty", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getCounterparty()==null?null:elementData.getCounterparty().getCompanyName());

			}
		});

		table.addGeneratedColumn("paymentTerm", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if(elementData.getPaymentTerm()!=null)
					return new Label(elementData.getPaymentTerm().getName());
				else
					return new Label();

			}
		});

		table.addGeneratedColumn("payRole", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getPayRole() == null ? null : elementData.getPayRole().getName());

			}
		});
		
		table.addGeneratedColumn("bank", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getBankAccount() == null ? null : elementData.getBankAccount().getBank().getCompanyName());

			}
		});
		
		table.addGeneratedColumn("bankAccount", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				return new Label(elementData.getBankAccount() == null ? null : elementData.getBankAccount().getAccountNo());

			}
		});
		
		table.addGeneratedColumn("contractId", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getContractId() != null){
					Contract contract = contractService.findById(elementData.getContractId());
					return new Label(contract.getContractId());
				}else{
					return new Label();
				}

			}
		});

		table.addGeneratedColumn("currency", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getCurrency() == null)
					return new Label();
				return new Label(elementData.getCurrency().getName());

			}
		});
		
		table.addGeneratedColumn("mode", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentTerm() == null)
					return new Label();
				return new Label(elementData.getPaymentTerm().getName());

			}
		});
		
		table.addGeneratedColumn("paymentDate", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (elementData.getPaymentDate() == null)
					return new Label();
				return new Label(sdf.format(elementData.getPaymentDate()));

			}
		});
		
		table.addGeneratedColumn("mode", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if (elementData.getPaymentTerm() == null)
					return new Label();
				return new Label(elementData.getPaymentTerm().getName());

			}
		});
		
		table.addGeneratedColumn("createTime", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				if (elementData.getCreateTime() == null)
					return new Label();
				return new Label(sdf.format(elementData.getCreateTime()));

			}
		});
	
		
		table.addGeneratedColumn("createBy", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				if(elementData.getCreateBy()!=null)
				return new Label(elementData.getCreateBy().getLastname() + elementData.getCreateBy().getFirstname());
				else
				return new Label();
                   
			}
		});
		
		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractPayment elementData = (ContractPayment) itemId;
				HorizontalLayout horLayout=new HorizontalLayout();
//				Button editBtn=new Button("Edit");		
//				editBtn.addStyleName("link");
//				horLayout.addComponent(editBtn);		
//				editBtn.addClickListener(e->{
//					EditReceivePayMent window = context.getBean(EditReceivePayMent.class);
//					window.initData(elementData);
//					UI.getCurrent().addWindow(window);
//				
//				});	
				
				Button browseBtn=new Button("Browse");
				browseBtn.addStyleName("link");	
				horLayout.addComponent(browseBtn);		
				browseBtn.addClickListener(e->{
					BrowseReceivePayMent window=context.getBean(BrowseReceivePayMent.class);
					window.initData(elementData);
					UI.getCurrent().addWindow(window);
				});				
				return horLayout; 
			}
		});

		table.setVisibleColumns("paymentRef", "counterParty", "paymentTerm", "amount", "currency", "paymentStatus","payRole",
				"bank","bankAccount","contractId", "mode","paymentDate", "createTime", "createBy","action");
		
		return table;
	}

	
	public void initData(){		
		container.removeAllItems();
		Item paymentStatus = new Item();
		paymentStatus.setId(ItemConstants.ITEM_PAYMENT_RECEIEVED);
		container.addAll(contractPaymentService.findByPaymentStatus(paymentStatus));
	}
	
	public void initEvent(){
		addBtn.addClickListener(e->{
			ReceivePayMentWindow receivePayMentWindow=new ReceivePayMentWindow(context);
			receivePayMentWindow.setWidth("1100px");
			UI.getCurrent().addWindow(receivePayMentWindow);
			
		});
	}
	
	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getPathName() {
		return StringConstants.Receive_PayMent;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.FILE_WORD_O;
	}

	@Override
	public String getViewName() {
		return RECEIVEPAYMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return FinanceView.FINANCE_VIEW;
	}
	
	public void refresh(){
		container.removeAllItems();
		Item paymentStatus = new Item();
		paymentStatus.setId(ItemConstants.ITEM_PAYMENT_RECEIEVED);
		container.addAll(contractPaymentService.findByPaymentStatus(paymentStatus));
	}

}
