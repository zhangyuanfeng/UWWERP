package com.bpt.ui.view.physical.Contract.confirmpayment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SelectInvoiceWindow extends Window {

	private ComboBox CounterpartyValue;
	private TextField invoiceRefValue;
	private TextField noticeDebetRefValue;
	private TextField resourceRefValue;
	private Button search;
	private Table table;
	private Button submit;
	private Label receiveAmountValue;

	private List<ContractInvoice> contractInvoiceList;
	private List<ContractPaymentDetail> selectPaymentDetailList;
	private List<ContractPaymentDetail> paymentDetailList;

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;

	private InvoiceSelect invoiceSelect;

	public SelectInvoiceWindow(InvoiceSelect invoiceSelect) {
		this.invoiceSelect = invoiceSelect;

	}

	@PostConstruct
	public void init() {
		paymentDetailList = new Vector();
		initUI();
		initEvent();
	}


	private VerticalLayout buildSearch() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);

		GridLayout gridLayout = new GridLayout(4, 3);
		gridLayout.setWidth("800px");
		gridLayout.setSpacing(true);
		mainLayout.addComponent(gridLayout);

		Label Counterparty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(Counterparty, 0, 0);
		gridLayout.setComponentAlignment(Counterparty, Alignment.MIDDLE_CENTER);

		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(CounterpartyValue, 1, 0);

		Label invoiceRef = new Label(StringConstants.Invoice_Ref);
		gridLayout.addComponent(invoiceRef, 2, 0);
		gridLayout.setComponentAlignment(invoiceRef, Alignment.MIDDLE_CENTER);

		invoiceRefValue = new TextField();
		gridLayout.addComponent(invoiceRefValue, 3, 0);

		Label noticeDebetRef = new Label(StringConstants.NOTICE_DEBET_REF);
		gridLayout.addComponent(noticeDebetRef, 0, 1);
		gridLayout.setComponentAlignment(noticeDebetRef, Alignment.MIDDLE_CENTER);

		noticeDebetRefValue = new TextField();
		gridLayout.addComponent(noticeDebetRefValue, 1, 1);

		Label resourceRef = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		gridLayout.addComponent(resourceRef, 2, 1);
		gridLayout.setComponentAlignment(resourceRef, Alignment.MIDDLE_CENTER);

		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 3, 1);
		
		Label receiveAmount = new Label(StringConstants.RECEIVEAMOUNT);
		gridLayout.addComponent(receiveAmount, 0, 2);
		gridLayout.setComponentAlignment(receiveAmount, Alignment.MIDDLE_CENTER);

		receiveAmountValue = new Label();
		gridLayout.addComponent(receiveAmountValue, 1, 2);
		gridLayout.setComponentAlignment(receiveAmountValue, Alignment.MIDDLE_CENTER);

		search = new Button(StringConstants.Search);
		search.setWidth("300px");
		search.addStyleName("erp-btn erp-primary");

		mainLayout.addComponent(search);
		mainLayout.setComponentAlignment(search, Alignment.MIDDLE_CENTER);

		return mainLayout;
	}

	public void initUI() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout searchLayout = buildSearch();
		mainLayout.addComponent(searchLayout);

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", StringConstants.Id);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("invoiceRef", Label.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("paymentRole", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id","invoiceRef", "invoiceType", "counterParty", "invoiceDetail","paymentRole", "amount", "balAmount",
				"currency");
		table.setPageLength(5);
		mainLayout.addComponent(table);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
		setCaption(StringConstants.Select_Invoice);
		setWidth("800px");
	}

	public void initEvent() {
		// 搜索按钮
		search.addClickListener(e -> {
			contractInvoiceList.clear();
			table.removeAllItems();
			if (CounterpartyValue.getValue() == null && StringUtils.isTrimEmpty(invoiceRefValue.getValue())
					&& StringUtils.isTrimEmpty(noticeDebetRefValue.getValue()) && resourceRefValue.isEmpty()) {
				NotificationUtil.error("Please enter a query condition.");
				return;
			}
			
			Company tmp = new Company();
			if (CounterpartyValue.getValue() != null) {
				tmp = (Company) CounterpartyValue.getValue();
			}

			// 根据公司找到该公司下有效的发票(不包括Draft,Request,Rejected,Cancel这四种状态的发票)
			contractInvoiceList = contractInvoiceDetailService
					.findByCompanyAndInvoiceAndNoticeDebetAndResourceAndNotStatus(tmp.getId(),
							invoiceRefValue.getValue().trim(), noticeDebetRefValue.getValue().trim(), resourceRefValue.getValue().trim());

			// 向Tableh中添加发票数据
			initData();
		});

		// 提交按钮
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			paymentDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				// 判断combox是否选中,且处于可用状态，是则新建发票详细，用来存放发票信息(即屏蔽掉已选过的发票)
				if (select.getValue() == true && select.isEnabled()) {
					ContractPaymentDetail PaymentDetail = new ContractPaymentDetail();

					Label id = (Label) (item.getItemProperty("id").getValue());
					// 由Table中显示的发票Id找到发票
					ContractInvoice contractInvoice = contractInvoiceService
							.findById(new Integer(id.getValue()).intValue());
					// 暂时记录balAmount
					Label balAmount = (Label) (item.getItemProperty("balAmount").getValue());
					contractInvoice.setAmount(new BigDecimal(balAmount.getValue()));

					PaymentDetail.setContractInvoice(contractInvoice);
					PaymentDetail.setCurrency(contractInvoice.getCurrency().getId());
					paymentDetailList.add(PaymentDetail);
				}
			}
			// 将得到的发票详细的集合返回上一界面，添加到table中
			invoiceSelect.initEditPaymentData(paymentDetailList);
			close();
		});
	}

	public void initData() {
		int j = 1;
		table.removeAllItems();

		if (ObjectUtils.isEmpty(contractInvoiceList)) {
			return;
		}
		// 遍历由公司查询出的发票
		for (ContractInvoice contractInvoice : contractInvoiceList) {
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			// 遍历由上一界面传过来的付款详细
			for (ContractPaymentDetail selectinvoice : selectPaymentDetailList) {
				// 如果查询出的发票Id与"由上一界面传过来的付款详细"的发票Id相等,combox不可用,处于选中状态(即判断该发票是否已添加过)
				if (selectinvoice.getContractInvoice().getId().equals(contractInvoice.getId())) {
					// 勾选CheckBox
					select.setValue(true);
					// CheckBox不可用
					select.setEnabled(false);
				}
			}

			Label invoiceRef = new Label(contractInvoice.getInvoiceRef());
			Label invoiceType = new Label(contractInvoice.getInvoiceType() == null ? null : contractInvoice.getInvoiceType().getName());
			
			Label invoiceDetail = new Label(contractInvoice.getDetail());
			Label counterParty = new Label(contractInvoice.getCounterpartyId().getCompanyName());
			Label paymentRole = new Label(contractInvoice.getPaymentRole().getName());
			Label amount = new Label(NumberUtils.bigDecimalToString(contractInvoice.getAmount()));
			BigDecimal payment = contractPaymentDetailService.findTotalAmountByContractInvoice(contractInvoice);
			BigDecimal bal = contractInvoice.getAmount();
			if (payment != null) {
				bal = bal.subtract(payment);
			}
			
			if(bal.compareTo(new BigDecimal(0))<=0){
				continue;
			}
			
			Label balAmount = new Label(NumberUtils.bigDecimalToString(bal));
			Label currency = new Label(contractInvoice.getCurrency().getName());
			Label id = new Label(contractInvoice.getId().toString());

			Object[] linesTypical = new Object[10];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = invoiceRef;
			linesTypical[3] = invoiceType;
			linesTypical[4] = counterParty;
			linesTypical[5] = invoiceDetail;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		// table.setPageLength(table.getItemIds().size());
	}
	
	public void initData(List<ContractPaymentDetail> selectPaymentDetailList, Company company ,String paymentRef, String PayAmount) {

		contractInvoiceList = new ArrayList<ContractInvoice>();
		this.selectPaymentDetailList = selectPaymentDetailList;
		CounterpartyValue.setValue(company);
		invoiceRefValue.setValue(paymentRef);
		receiveAmountValue.setValue(PayAmount);
	}

}
