package com.bpt.ui.view.physical.Contract.Payment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddContractPaymentDetailWindow extends Window {

	private Button submit;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private CompanyService companyService;

//	private ApplicationContext context;

	private Label ResourceRef;

	private Table table;

	private Contract contract;

	private ComboBox CounterpartyValue;

	private TextField contractRefValue;
	
	private TextField invoiceRefValue;

	private ContractPayment contractPayment;

	private BeanItemContainer<ContractPaymentDetail> contractInvoiceContainer;

	private List<ContractPaymentDetail> PaymentDetailList;

	private List<ContractPaymentDetail> selectPaymentDetailList;

	private List<ContractInvoice> contractInvoiceList;
	private PaymentSelect parymentSelect;

	public AddContractPaymentDetailWindow(PaymentSelect parymentSelect) {
		this.parymentSelect = parymentSelect;
	}
	
	@PostConstruct
	private void init() {
		PaymentDetailList = new Vector<>();

		initUI();
	}
	
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);

		/**
		 *  by zcx
		 *  根据ComboBox的值改变 搜索同一个CounterParty的待付款
		 */
		Label Counterparty = new Label("Counterparty　");
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		
		Label space1 = new Label("");
		space1.setWidth("10px");

		Label contractRef = new Label("Contract Ref　");
		contractRefValue = new TextField();
		
		Label space2 = new Label("");
		space2.setWidth("10px");
		
		Label invoiceRef = new Label("Invoice Ref　");
		invoiceRefValue = new TextField();
		
		Label space3 = new Label("");
		space3.setWidth("10px");
		
		Button search = new Button("Search");
		search.addStyleName("erp-btn erp-primary");
		
		serachLayout.addComponent(Counterparty);
		serachLayout.setComponentAlignment(Counterparty, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(CounterpartyValue);
		serachLayout.addComponent(space1);
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(contractRefValue);
		serachLayout.addComponent(space2);
		serachLayout.addComponent(invoiceRef);
		serachLayout.setComponentAlignment(invoiceRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(invoiceRefValue);
		serachLayout.addComponent(space3);
		serachLayout.addComponent(search);
		serachLayout.setComponentAlignment(search, Alignment.MIDDLE_RIGHT);

		// ComboBox的值改变
/*		CounterpartyValue.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				Company tmp = new Company();
				if (CounterpartyValue.getValue() != null) {
					tmp = (Company) CounterpartyValue.getValue();
				}
				
				contractInvoiceList = contractInvoiceDetailService.findByCompanyAndContract(tmp.getId(), contractRefValue.getValue());
				
				initData();
			}
		});
*/
		// 点击搜索按钮
		search.addClickListener(e -> {
			if(CounterpartyValue.getValue() == null 
					&& StringUtils.isTrimEmpty(contractRefValue.getValue())
					&& StringUtils.isTrimEmpty(invoiceRefValue.getValue())) {
				Notification.show("Please enter a query condition.");
				return ;
			}
			
/*			if(CounterpartyValue.getValue() == null) {
				Notification.show("Please select a Counterparty.");
				return ;
			}
*/			
			contractInvoiceList.clear();
			
			Company tmp = new Company();
			if (CounterpartyValue.getValue() != null) {
				tmp = (Company) CounterpartyValue.getValue();
			}
			
			contractInvoiceList = 
					contractInvoiceDetailService.findByCompanyAndContractAndInvoiceAndNotStatus(tmp.getId(), contractRefValue.getValue(), invoiceRefValue.getValue());

			initData();
		});

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", "id");
		table.setColumnHeader("invoiceType", "Invoice Type");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("invoiceDetail", "Invoice Detail");
		table.setColumnHeader("amount", "Total Amount");
		table.setColumnHeader("balAmount", "Bal. Amount");
		table.setColumnHeader("currency", "Currency");
		
		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id", "invoiceType", "counterParty", "invoiceDetail", "amount", "balAmount",
				"currency");

		mainLayout.addComponent(table);
		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			PaymentDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				if (select.getValue() == true && select.isEnabled()) {
					ContractPaymentDetail PaymentDetail = new ContractPaymentDetail();
					
					Label id = (Label) (item.getItemProperty("id").getValue());
					
					ContractInvoice contractInvoice = contractInvoiceService.findById(new Integer(id.getValue()).intValue());
					
					// 暂时记录balAmount
					Label balAmount = (Label) (item.getItemProperty("balAmount").getValue());
					contractInvoice.setAmount(new Double(balAmount.getValue()));
					
					PaymentDetail.setContractInvoice(contractInvoice);
					PaymentDetail.setCurrency(contractInvoice.getCurrency());
					PaymentDetailList.add(PaymentDetail);
				}
			}

			parymentSelect.initEditPaymentData(PaymentDetailList);
			close();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		
		setCaption("Select Invoice");
		center();
		setModal(true);
		setContent(mainLayout);
	}

	public void initData() {
		int j = 1;
		table.removeAllItems();
		
		if (ObjectUtils.isEmpty(contractInvoiceList)) {
			return;
		}
		
		for (ContractInvoice contractInvoice : contractInvoiceList) {
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			for (ContractPaymentDetail selectinvoice : selectPaymentDetailList) {
				if (selectinvoice.getContractInvoice().getId() == contractInvoice.getId()) {
					// 勾选CheckBox
					select.setValue(true);
					// CheckBox不可用
					select.setEnabled(false);
				}
			}

			Label invoiceType = new Label(contractInvoice.getInvoiceType() == null ? "" : contractInvoice.getInvoiceType().getName());
			Label invoiceDetail = new Label(contractInvoice.getDetail());
			Label counterParty = new Label(contractInvoice.getCounterpartyId().getCompanyName());
			Label amount = new Label(contractInvoice.getAmount().toString());
			Double payment = contractPaymentDetailService.findTotalAmountByContractInvoice(contractInvoice);
			Double bal = contractInvoice.getAmount();
			if (payment != null) {
				bal = new BigDecimal(bal).subtract(new BigDecimal(payment)).doubleValue();
			}
			Label balAmount = new Label(bal.toString());
			Label currency = new Label(contractInvoice.getCurrency().getName());
			Label id = new Label(contractInvoice.getId().toString());

			Object[] linesTypical = new Object[8];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = invoiceType;
			linesTypical[4] = invoiceDetail;
			linesTypical[3] = counterParty;
			linesTypical[5] = amount;
			linesTypical[6] = balAmount;
			linesTypical[7] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
//		table.setPageLength(table.getItemIds().size());
	}

	public void initData(Contract contract, List<ContractPaymentDetail> selectPaymentDetailList, Company company) {
//		contractInvoiceList = contractInvoiceService.findByContract(contract);
		contractInvoiceList = new ArrayList<ContractInvoice>();
		this.selectPaymentDetailList = selectPaymentDetailList;
		// 给TextField赋值
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());
/*		CounterpartyValue.setValue(company);
		if(company!=null){
			CounterpartyValue.setEnabled(false);
		}
*/		initData();
	}

	public void initData(List<ContractPaymentDetail> selectPaymentDetailList) {
		contractInvoiceList = new ArrayList<ContractInvoice>();
		this.selectPaymentDetailList = selectPaymentDetailList;
		initData();
	}

}
