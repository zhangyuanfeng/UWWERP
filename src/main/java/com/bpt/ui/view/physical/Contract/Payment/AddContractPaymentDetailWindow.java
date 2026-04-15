package com.bpt.ui.view.physical.Contract.Payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceSearchService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.Contract.Payment.search.InvoiceSearchFiled;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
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
	private ContractInvoiceSearchService contractInvoiceSearchService;
	@Autowired
	private CompanyService companyService;

//	private ApplicationContext context;

	private Label ResourceRef;

	private Table table;

	private Contract contract;

	private ErpComboBox CounterpartyValue;

	private TextField contractRefValue;
	
	private TextField resourceRefValue;
	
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
		serachLayout.setWidth("100%");
		mainLayout.addComponent(serachLayout);
		
		/**
		 *  根据ComboBox的值改变 搜索同一个CounterParty的待付款
		 */
		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		CounterpartyValue = new ErpComboBox();
		List<Company> CounterpartyValueList = 
				companyService.findActiveExcludeCompanyTypeId(ItemConstants.ITEM_CHINESE_COMPANY);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		
		Label invoiceRef = new Label(StringConstants.Invoice_Ref);
		invoiceRefValue = new TextField();
		
		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		contractRefValue = new TextField();
		
		Label resourceRef = new Label(StringConstants.RESOURCE_REF);
		resourceRefValue = new TextField();
		
		Button search = new Button(StringConstants.Search);
		search.addStyleName("erp-btn erp-primary");
		
		GridLayout gridLayout = new GridLayout(4, 2);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		
		gridLayout.addComponent(Counterparty, 0, 0);
		gridLayout.addComponent(CounterpartyValue, 1, 0);
		gridLayout.addComponent(invoiceRef, 2, 0);
		gridLayout.addComponent(invoiceRefValue, 3, 0);
		gridLayout.addComponent(contractRef, 0, 1);
		gridLayout.addComponent(contractRefValue, 1, 1);
		gridLayout.addComponent(resourceRef, 2, 1);
		gridLayout.addComponent(resourceRefValue, 3, 1);
		
		serachLayout.addComponent(gridLayout);
		serachLayout.setExpandRatio(gridLayout, 4 * 1.0f);
		serachLayout.addComponent(search);
		serachLayout.setExpandRatio(gridLayout, 1.0f);
		serachLayout.setComponentAlignment(search, Alignment.MIDDLE_CENTER);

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
					&& StringUtils.isTrimEmpty(invoiceRefValue.getValue())
					&& StringUtils.isTrimEmpty(resourceRefValue.getValue())) {
				NotificationUtil.show("Please enter a query condition.");
				return ;
			}
			
/*			if(CounterpartyValue.getValue() == null) {
				Notification.show("Please select a Counterparty.");
				return ;
			}
*/			
			if (CounterpartyValue.getValue() != null)
			contractInvoiceList.clear();
			
			InvoiceSearchFiled searchFiled = new InvoiceSearchFiled();
			
			if (CounterpartyValue.getValue() != null)
				searchFiled.setCounterparty((Company) CounterpartyValue.getValue());
			
			if (!StringUtils.isTrimEmpty(contractRefValue.getValue()))
				searchFiled.setConractRef(contractRefValue.getValue());
			
			if (!StringUtils.isTrimEmpty(invoiceRefValue.getValue()))
				searchFiled.setInvoiceRef(invoiceRefValue.getValue());
			
			if (!StringUtils.isTrimEmpty(resourceRefValue.getValue()))
				searchFiled.setResourceRef(resourceRefValue.getValue());
			
			contractInvoiceList = contractInvoiceSearchService.findByInvoiceSearchFiled(searchFiled);

			initData();
		});

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("paymentDueDate", StringConstants.PAYMENT_DUE_DATE);
		
		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("paymentDueDate", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id", "invoiceType", "counterParty", "invoiceDetail", "amount", "balAmount",
				"currency", "paymentDueDate");
		
		table.setWidth("100%");
		
		table.setPageLength(10);

		mainLayout.addComponent(table);
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			PaymentDetailList.clear();
			
			Set<String> currencySet = new HashSet<>();
			for (Iterator<?> ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				if (select.getValue() == true && select.isEnabled()) {
					ContractPaymentDetail PaymentDetail = new ContractPaymentDetail();
					
					Label id = (Label) (item.getItemProperty("id").getValue());
					
					ContractInvoice contractInvoice = contractInvoiceService.findById(new Integer(id.getValue()).intValue());
					
					// 暂时记录balAmount
					Label balAmount = (Label) (item.getItemProperty("balAmount").getValue());
					contractInvoice.setBalAmount(new BigDecimal(balAmount.getValue()));
					
					PaymentDetail.setContractInvoice(contractInvoice);
					
					if (contractInvoice.getCurrency() == null) {
						NotificationUtil.show("Please select the same currency.");
						submit.setEnabled(true);
						return;
					} else {
						String currency = contractInvoice.getCurrency().getName();
						
						if (currencySet.size() == 0) {
							if (contractPayment.getCurrency() != null 
									&& !contractPayment.getCurrency().getName().equals(currency)) {
								NotificationUtil.show("The selected currency("+ currency +") is different from the currency("+ contractPayment.getCurrency().getName() +") of the Payment.");
								submit.setEnabled(true);
								return;
							}
							currencySet.add(currency);
						} else {
							if (!currencySet.contains(currency)) {
								NotificationUtil.show("Please select the same currency("+ (String) currencySet.toArray()[0] +").");
								submit.setEnabled(true);
								return;
							}
						}
					}
					
					PaymentDetail.setCurrency(contractInvoice.getCurrency().getId());
					PaymentDetail.setPaymentDueDate(contractInvoice.getPaymentDueDate());
					
					PaymentDetailList.add(PaymentDetail);
				}
			}

			parymentSelect.initEditPaymentData(PaymentDetailList);
			close();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		
		setCaption(StringConstants.Select_Invoice);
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
		
		DecimalFormat decimalFormat = new DecimalFormat("0.00");
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		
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
			Label counterParty = new Label(contractInvoice.getCounterpartyId() == null ? "" : contractInvoice.getCounterpartyId().getCompanyName());
			BigDecimal amountValue = contractInvoice.getAmount() == null ? new BigDecimal("0") : contractInvoice.getAmount();
			Label amount = new Label(decimalFormat.format(amountValue));
			
			BigDecimal payment = contractPaymentDetailService.findTotalAmountByContractInvoice(contractInvoice);
			BigDecimal bal = amountValue;
			if (payment != null) {
				bal = bal.subtract(payment);
				if(bal.compareTo(new BigDecimal("0"))<=0){
					continue;
				}
			}
			Label balAmount = new Label(decimalFormat.format(bal));
			
			Label currency = new Label(contractInvoice.getCurrency() == null ? "" : contractInvoice.getCurrency().getName());
			
			Label paymentDueDate = new Label(contractInvoice.getPaymentDueDate() == null ? "" : format.format(contractInvoice.getPaymentDueDate()));
			
			Label id = new Label(contractInvoice.getId().toString());

			Object[] linesTypical = new Object[9];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = invoiceType;
			linesTypical[4] = invoiceDetail;
			linesTypical[3] = counterParty;
			linesTypical[5] = amount;
			linesTypical[6] = balAmount;
			linesTypical[7] = currency;
			linesTypical[8] = paymentDueDate;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
//		table.setPageLength(table.getItemIds().size());
	}

	public void initData(Contract contract, List<ContractPaymentDetail> selectPaymentDetailList, Company company, Item currency) {
		contractPayment = new ContractPayment();

		contractPayment.setCounterparty(company);
		contractPayment.setCurrency(currency);
		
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
