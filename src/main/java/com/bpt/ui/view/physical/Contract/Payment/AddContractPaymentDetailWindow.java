package com.bpt.ui.view.physical.Contract.Payment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Place;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.service.PlaceService;
import com.bpt.service.PriceComponentService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ShipService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.vaadin.data.Property;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.event.ItemClickEvent;
import com.vaadin.event.ItemClickEvent.ItemClickListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class AddContractPaymentDetailWindow extends Window {
	
	private Button submit;
	
	private ContractPaymentService contractPaymentService;
	
	private ContractPaymentDetailService contractPaymentDetailService;
	
	private ContractCostService contractCostService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private Contract contract;
	
	private ContractPayment contractPayment;
	
	private BeanItemContainer<ContractPaymentDetail> contractCostContainer;
	
	private List<ContractPaymentDetail> PaymentDetailList;
	
	public AddContractPaymentDetailWindow(@Autowired ApplicationContext context)  {  
		super(); // Set window caption			
		center();
		
		contractPaymentService = context.getBean(ContractPaymentService.class);
		
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		
		contractCostService = context.getBean(ContractCostService.class);
		
		PaymentDetailList = new Vector();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		table = new Table();
		mainLayout.addComponent(table);	
		// 提交
		submit = new Button("Submit");
		submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			PaymentDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
				Label contractCostid = (Label) (item.getItemProperty("id").getValue());
				ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
				if(select.getValue() == true){
					ContractPaymentDetail PaymentDetail = new ContractPaymentDetail();
					PaymentDetail.setAmount(new Double(payAmount.getValue()));
					PaymentDetail.setContractCost(contractCost);
					PaymentDetail.setCurrency(contractCost.getCurrency());
					PaymentDetailList.add(PaymentDetail);
				}
			}
			
			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
			//view.getContractPaymentView().getAddContractPaymentWindow().getContractCostContainer().removeAllItems();
			//view.getContractPaymentView().getAddContractPaymentWindow().getContractCostContainer().addAll(PaymentDetailList);
			view.getContractPaymentView().getAddContractPaymentWindow().setPaymentDetailList(PaymentDetailList);
			view.getContractPaymentView().getAddContractPaymentWindow().initEditPaymentData();
			close();
		});
	
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}


	public void initData(Contract contract,List<ContractPaymentDetail> ContractPaymentDetailList){
		List<ContractCost> contractCostList = contractCostService.findByContract(contract);
		int j = 1;
			
		table.setColumnHeader("select"," ");
		table.setColumnHeader("id","id");
		table.setColumnHeader("costType","Cost Type");
		table.setColumnHeader("counterParty","Counter Party");
		table.setColumnHeader("costDetail","Cost Detail");
		table.setColumnHeader("amount","Total Amount");
		table.setColumnHeader("balAmount","Bal. Amount");
		table.setColumnHeader("payAmount","Pay Amount");
		table.setColumnHeader("currency","Currency");
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("costType", Label.class,  null);
		table.addContainerProperty("counterParty",Label.class,  null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class,  null);
		table.addContainerProperty("amount",Label.class, null);
		table.addContainerProperty("payAmount",TextField.class,    null);
		table.addContainerProperty("currency",Label.class, null);
		table.addContainerProperty("id", Label.class, null);
		
		table.setVisibleColumns("select","id","costType","counterParty", "costDetail","amount","balAmount","payAmount","currency");
		
		for(ContractCost contractCost:contractCostList){
			CheckBox select = new CheckBox();
			Label costType = new Label(contractCost.getCostType().getName());
			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label(contractCost.getCompany().getCompanyCode());
			Label amount = new Label(contractCost.getAmount().toString());
			Double bal = contractCost.getAmount() - contractCost.getPayedAmount() - contractCost.getRequestedAmount();
			Label balAmount = new Label(bal.toString());
			Label currency = new Label(contractCost.getCurrency().getName());
			Label id = new Label(contractCost.getId().toString());
			TextField payAmount = new TextField();
			
			if(bal <= 0){
				select.setEnabled(false);
				payAmount.setEnabled(false);
			}
			
			for(ContractPaymentDetail ContractPaymentDetail:ContractPaymentDetailList){
				if(ContractPaymentDetail.getContractCost().getId() == contractCost.getId()){
					select.setValue(true);
					payAmount.setValue(ContractPaymentDetail.getAmount().toString());
				}
			}
			
			Object[] linesTypical = new Object[9] ;
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = costType;
			linesTypical[3] = costDetail;
			linesTypical[4] = counterParty;
			linesTypical[5] = amount;
			linesTypical[6] = balAmount;
			linesTypical[7] = payAmount;
			linesTypical[8] = currency;
    		table.addItem(linesTypical , new Integer(j));
    		j++;
		}
		System.out.println(j);
		System.out.println(table.getItemIds().size());
		table.setPageLength(table.getItemIds().size());
	}
	

    //提交后关闭
	public void commitAfter() {
		close();	
		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
		view.getContractCostView().initDate(contract);
	}
		
}
