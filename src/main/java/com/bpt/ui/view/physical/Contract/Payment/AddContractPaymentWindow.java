package com.bpt.ui.view.physical.Contract.Payment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.UserService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddContractPaymentWindow extends Window implements PaymentSelect {

	private TextField PaymentRefValue;
	private ComboBox CounterpartyValue;
	private ComboBox OperationUserValue;
	private TextField AmountValue;
	private Item currencyItem;
	private TextField CurrencyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox BankValue;
	private ComboBox AccountValue;
	private ComboBox LCValue;
	private Label StatusValue;
	private DateField estimatePaymentDateValue;
	private DateField PaymentDateValue;
	private Label requestDateValue;
	private TextField detailValue;

	private Button submit;

	private ItemService itemService;

	private CompanyService companyService;

	private UserService userService;

	private ContractCostService contractCostService;

	private LCResourceService lcResourceService;

	private ContractPaymentService contractPaymentService;

	private BankAccountService bankAccountService;

	private ContractPaymentDetailService contractPaymentDetailService;

	private ApplicationContext context;

	private Label ResourceRef;

	private Table table;

	private Contract contract;

	private ContractPayment contractPayment;

	private BeanItemContainer<ContractPaymentDetail> contractCostContainer;

	private List<ContractPaymentDetail> PaymentDetailList;

	private int j = 1;
	private PaymentRefresh paymentRefresh;

	public AddContractPaymentWindow(@Autowired ApplicationContext context, PaymentRefresh paymentRefresh) {
		super(); // Set window caption
		center();
		this.paymentRefresh= paymentRefresh;
		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		userService = context.getBean(UserService.class);

		contractCostService = context.getBean(ContractCostService.class);

		contractPaymentService = context.getBean(ContractPaymentService.class);

		bankAccountService = context.getBean(BankAccountService.class);

		lcResourceService = context.getBean(LCResourceService.class);

		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Button save = new Button("Save");
		submit = new Button("Submit");

		Label PaymentRef = new Label("Payment Ref");
		gridLayout.addComponent(PaymentRef, 0, 0);

		PaymentRefValue = new TextField();
		PaymentRefValue.setRequired(true);
		PaymentRefValue.setRequiredError("Payment Ref can not be null");
		PaymentRefValue
				.addValidator(new StringLengthValidator("The Payment Ref must be 1-50 characters.", 1, 50, false));
		PaymentRefValue.setImmediate(true);
		gridLayout.addComponent(PaymentRefValue, 1, 0);

		PaymentRefValue.addValueChangeListener(e1 -> {
			try {
				PaymentRefValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				PaymentRefValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(true);
			}
		});

		Label CounterParty = new Label("Counter Party");
		gridLayout.addComponent(CounterParty, 2, 0);

		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label Requestor = new Label("Requestor");
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new ComboBox();
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		gridLayout.addComponent(OperationUserValue, 5, 0);

		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Amount is a Double and has 1-3 decimal places."));
		AmountValue.setEnabled(false);
		gridLayout.addComponent(AmountValue, 1, 1);

		AmountValue.addValueChangeListener(e1 -> {
			try {
				AmountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException e2) {
				Notification.show(e2.getMessage());
				AmountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(true);
			}
		});

		Label Currency = new Label("Currency");
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new TextField();
		CurrencyValue.setEnabled(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label PaymentTerms = new Label("Payment Terms");
		PaymentTermsValue = new ComboBox();
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(PaymentTerms, 4, 1);
		gridLayout.addComponent(PaymentTermsValue, 5, 1);

		Label Bank = new Label("Bank:");
		gridLayout.addComponent(Bank, 0, 2);
		BankValue = new ComboBox();
		gridLayout.addComponent(BankValue, 1, 2);

		CounterpartyValue.addValueChangeListener(e -> {
			List<Company> BankValueList = bankAccountService.findCompanyBank((Company) CounterpartyValue.getValue());
			BeanItemContainer<Company> BankValueContainer = new BeanItemContainer<Company>(Company.class);
			BankValueContainer.addAll(BankValueList);
			BankValue.setContainerDataSource(BankValueContainer);
			BankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			BankValue.setItemCaptionPropertyId("companyCode");
		});

		Label Account = new Label("Account:");
		gridLayout.addComponent(Account, 2, 2);
		AccountValue = new ComboBox();
		gridLayout.addComponent(AccountValue, 3, 2);

		BankValue.addValueChangeListener(e -> {
			List<BankAccount> AccountValueList = bankAccountService
					.findByCompanyAndBank((Company) CounterpartyValue.getValue(), (Company) BankValue.getValue());
			BeanItemContainer<BankAccount> AccountValueContainer = new BeanItemContainer<BankAccount>(
					BankAccount.class);
			AccountValueContainer.addAll(AccountValueList);
			AccountValue.setContainerDataSource(AccountValueContainer);
			AccountValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			AccountValue.setItemCaptionPropertyId("accountNo");
		});

		Label Status = new Label("Status:");
		gridLayout.addComponent(Status, 4, 2);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5, 2);

		Label estimatePaymentDate = new Label("Est Payment Date:");
		estimatePaymentDateValue = new DateField();
		estimatePaymentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(estimatePaymentDate, 0, 3);
		gridLayout.addComponent(estimatePaymentDateValue, 1, 3);

		Label PaymentDate = new Label("Payment Date:");
		PaymentDateValue = new DateField();
		PaymentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(PaymentDate, 2, 3);
		gridLayout.addComponent(PaymentDateValue, 3, 3);

		Label RequestDate = new Label("Request Date:");
		requestDateValue = new Label();
		gridLayout.addComponent(RequestDate, 4, 3);
		gridLayout.addComponent(requestDateValue, 5, 3);

		Label LCNo = new Label("L/C No:");
		LCValue = new ComboBox();
		gridLayout.addComponent(LCNo, 0, 4);
		gridLayout.addComponent(LCValue, 1, 4);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 2, 4);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-500 characters.", 0, 500, true));
		gridLayout.addComponent(detailValue, 3, 4, 5, 4);

		Label costDetail = new Label("Cost Detail:");
		gridLayout.addComponent(costDetail, 0, 5);

		Button edit = new Button("Add Cost");
		gridLayout.addComponent(edit, 3, 5);

		edit.addClickListener(e -> {
			AddContractPaymentDetailWindow addContractPaymentDetailWindow = new AddContractPaymentDetailWindow(context,
					this);
			Company company = null;
			if(table.size()>0){
				String companyCode = table.getItem(1).getItemProperty("counterParty").toString();
				company = companyService.findByCode(companyCode);
			}
			addContractPaymentDetailWindow.initData(contract, PaymentDetailList,company);
			addContractPaymentDetailWindow.setWidth("1200");
			UI.getCurrent().addWindow(addContractPaymentDetailWindow);
		});

		mainLayout.addComponents(gridLayout);

		table = new Table();

		table.setColumnHeader("contractRef", "Contract Id");
		table.setColumnHeader("resrouceRef", "Resource Ref");
		table.setColumnHeader("costId", "Cost Id");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterParty", "Counter Party");
		table.setColumnHeader("costDetail", "Cost Detail");
		table.setColumnHeader("amount", "Total Amount");
		table.setColumnHeader("balAmount", "Bal. Amount");
		table.setColumnHeader("payAmount", "Pay Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("action", "Action");

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", TextField.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("costId", Label.class, null);
		table.addContainerProperty("action", Button.class, null);
		table.setWidth("90%");
		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"amount", "balAmount", "payAmount", "currency", "action");
		mainLayout.addComponent(table);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();

		save.setWidth("100px");
		save.addClickListener(e -> {
			save.setEnabled(false);

			if (contractPayment == null) {
				contractPayment = new ContractPayment();
				contractPayment.setRequestPaymentDate(new Date());
			}
			
			// 2017-02-14 BE-33
			if (contractPayment.getId() == null) {
				contractPayment.setCreateBy(getCurrentUser());
				contractPayment.setCreateTime(new Date());
			}
			
			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());

			contractPayment.setPaymentRef(PaymentRefValue.getValue());
			contractPayment.setCounterparty((Company) CounterpartyValue.getValue());
			contractPayment.setRequester((User) OperationUserValue.getValue());
			contractPayment.setAmount(new Double(AmountValue.getValue()));
			contractPayment.setCurrency(currencyItem);
			contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());
			contractPayment.setBankAccount((BankAccount) AccountValue.getValue());
			contractPayment.setEstPaymentDate(estimatePaymentDateValue.getValue());
			contractPayment.setPaymentDate(PaymentDateValue.getValue());

			Item paymentStatus = new Item();
			paymentStatus.setId(ItemConstants.ITEM_PAYMENT_DRAFT);
			contractPayment.setPaymentStatus(paymentStatus);

			contractPayment = contractPaymentService.save(contractPayment);

			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
				Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
				ContractCost contractCost = contractCostService
						.findById(new Integer(contractCostid.getValue()).intValue());
				ContractPaymentDetail PaymentDetail = contractPaymentDetailService
						.findByContractCostAndContractPayment(contractCost, contractPayment);
				
				// 2017-02-14 BE-32
				contractCost.setUpdateBy(getCurrentUser());
				contractCost.setUpdateTime(new Date());
				
				if (PaymentDetail != null) {
					Double diff = new Double(payAmount.getValue()) - PaymentDetail.getAmount();
					PaymentDetail.setAmount(new Double(payAmount.getValue()));
					PaymentDetail.setCurrency(contractCost.getCurrency());
					contractCost.setRequestedAmount(contractCost.getRequestedAmount() + diff);
					contractCostService.save(contractCost);
				} else {
					PaymentDetail = new ContractPaymentDetail();
					PaymentDetail.setAmount(new Double(payAmount.getValue()));
					PaymentDetail.setContractCost(contractCost);
					PaymentDetail.setPayment(contractPayment);
					PaymentDetail.setCurrency(contractCost.getCurrency());
					contractCost.setRequestedAmount(contractCost.getRequestedAmount() + PaymentDetail.getAmount());
					contractCostService.save(contractCost);
				}
				contractPaymentDetailService.save(PaymentDetail);

			}

			commitAfter();
		});

		submit.setWidth("100px");

		submit.addClickListener(e -> {

			submit.setEnabled(false);

			if (contractPayment == null) {
				contractPayment = new ContractPayment();
				contractPayment.setRequestPaymentDate(new Date());
			}
			
			// 2017-02-14 BE-33
			if (contractPayment.getId() == null) {
				contractPayment.setCreateBy(getCurrentUser());
				contractPayment.setCreateTime(new Date());
			}
			
			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());

			contractPayment.setPaymentRef(PaymentRefValue.getValue());
			contractPayment.setCounterparty((Company) CounterpartyValue.getValue());
			contractPayment.setRequester((User) OperationUserValue.getValue());
			contractPayment.setAmount(new Double(AmountValue.getValue() == null ? "0" : AmountValue.getValue()));
			contractPayment.setCurrency(currencyItem);
			contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());
			contractPayment.setBankAccount((BankAccount) AccountValue.getValue());
			contractPayment.setEstPaymentDate(estimatePaymentDateValue.getValue());
			contractPayment.setPaymentDate(PaymentDateValue.getValue());

			Item paymentStatus = new Item();
			paymentStatus.setId(ItemConstants.ITEM_PAYMENT_REQUEST);
			contractPayment.setPaymentStatus(paymentStatus);

			contractPayment = contractPaymentService.save(contractPayment);

			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
				Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
				ContractCost contractCost = contractCostService
						.findById(new Integer(contractCostid.getValue()).intValue());
				ContractPaymentDetail PaymentDetail = contractPaymentDetailService
						.findByContractCostAndContractPayment(contractCost, contractPayment);
				
				// 2017-02-14 BE-32
				contractCost.setUpdateBy(getCurrentUser());
				contractCost.setUpdateTime(new Date());
				
				if (PaymentDetail != null) {
					Double diff = new Double(payAmount.getValue()) - PaymentDetail.getAmount();
					PaymentDetail.setAmount(new Double(payAmount.getValue()));
					PaymentDetail.setCurrency(contractCost.getCurrency());
					contractCost.setRequestedAmount(contractCost.getRequestedAmount() + diff);
					contractCostService.save(contractCost);
				} else {
					PaymentDetail = new ContractPaymentDetail();
					PaymentDetail.setAmount(new Double(payAmount.getValue()));
					PaymentDetail.setContractCost(contractCost);
					PaymentDetail.setPayment(contractPayment);
					PaymentDetail.setCurrency(contractCost.getCurrency());
					contractCost.setRequestedAmount(contractCost.getRequestedAmount() + PaymentDetail.getAmount());
					contractCostService.save(contractCost);
				}
				contractPaymentDetailService.save(PaymentDetail);

			}

			commitAfter();
		});

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		mainLayout.addComponent(ActionLayout);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	public void initNewEvent(Contract contract) {
		this.contract = contract;
		contractPayment = new ContractPayment();
		PaymentDetailList = new Vector();
		List<Letterofcredit> LCValueList = lcResourceService.findLCByContract(contract);
		BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(
				Letterofcredit.class);
		LCValueContainer.addAll(LCValueList);
		LCValue.setContainerDataSource(LCValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");
		table.removeAllItems();
		table.setPageLength(table.getItemIds().size());
	}

	public void initEditData(ContractPayment contractPayment) {

		this.contractPayment = contractPayment;
		PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(contractPayment.getAmount().toString());
		table.setPageLength(table.getItemIds().size());
		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency().getName());
			currencyItem = contractPayment.getCurrency();
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		CounterpartyValue.setValue(contractPayment.getCounterparty());
		OperationUserValue.setValue(contractPayment.getRequester());
		PaymentTermsValue.setValue(contractPayment.getPaymentTerm());
		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		if (contractPayment.getBankAccount() != null) {
			AccountValue.setValue(contractPayment.getBankAccount());
			BankValue.setValue(contractPayment.getBankAccount().getBank());
		}
		estimatePaymentDateValue.setValue(contractPayment.getEstPaymentDate());
		PaymentDateValue.setValue(contractPayment.getPaymentDate());
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if(contractPayment.getRequestPaymentDate()!=null)
		requestDateValue.setValue(sdf.format(contractPayment.getRequestPaymentDate()));
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}
		List<Letterofcredit> LCValueList = lcResourceService.findLCByContract(contract);
		BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(
				Letterofcredit.class);
		LCValueContainer.addAll(LCValueList);
		LCValue.setContainerDataSource(LCValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");

		j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			Label contractRef = new Label(paymentDetail.getContractCost().getContract().getContractId());
			Contractresource contractresource = paymentDetail.getContractCost().getContractresource();
			Label resourceRef;
			if (contractresource != null) {
				resourceRef = new Label(paymentDetail.getContractCost().getContractresource().getResourceRef());
			} else {
				resourceRef = new Label(paymentDetail.getContractCost().getContract().getContractId());
			}
			Label costType = new Label(paymentDetail.getContractCost().getCostType().getName());
			Label costDetail = new Label(paymentDetail.getContractCost().getDetail());
			Label counterParty = new Label(paymentDetail.getContractCost().getCompany().getCompanyCode());
			Label amount = new Label(paymentDetail.getContractCost().getAmount().toString());

			Double bal = paymentDetail.getContractCost().getAmount() - paymentDetail.getContractCost().getPayedAmount()
					- paymentDetail.getContractCost().getRequestedAmount();
			Label balAmount = new Label(bal.toString());
			Label currency = new Label(paymentDetail.getContractCost().getCurrency().getName());
			TextField payAmount = new TextField();
			payAmount.setValue(paymentDetail.getAmount().toString());
			payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
					"The Pay Amount Value is a Double and has 1-3 decimal places."));
			payAmount.addValueChangeListener(e -> {
				try {
					payAmount.validate();
					Double totalAmount = 0.0;
					for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
						int iid = (Integer) ids.next();
						com.vaadin.data.Item item = table.getItem(iid);
						TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
						totalAmount += NumberUtils.parseDouble(payAmountSelect.getValue());
					}
					AmountValue.setValue(totalAmount.toString());
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					Notification.show(e2.getMessage());
					payAmount.setValidationVisible(true);
					submit.setEnabled(false);
				}
			});
			Label costId = new Label(paymentDetail.getContractCost().getId().toString());

			Button remove = new Button("Remove");
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Object[] linesTypical = new Object[11];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[5] = costDetail;
			linesTypical[4] = counterParty;
			linesTypical[6] = amount;
			linesTypical[7] = balAmount;
			linesTypical[8] = payAmount;
			linesTypical[9] = currency;
			linesTypical[10] = remove;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

	}

	public void initEditPaymentData() {
		contractCostContainer.removeAllItems();
		// contractCostContainer.addAll(PaymentDetailList);
		Double amount = 0.0;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			CurrencyValue.setValue(paymentDetail.getCurrency().getName());
			currencyItem = paymentDetail.getCurrency();
			amount = amount + paymentDetail.getAmount();
			contractCostContainer.addBean(paymentDetail);
		}
		AmountValue.setValue(amount.toString());
		table.setPageLength(PaymentDetailList.size());
	}

	public void initEditPaymentData(List<ContractPaymentDetail> PaymentDetailList) {
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			Boolean has = false;
			for (ContractPaymentDetail paymentOldDetail : this.PaymentDetailList) {
				if (paymentOldDetail.getContractCost().getId() == paymentDetail.getContractCost().getId()) {
					has = true;
				}
			}
			if (!has) {
				Label contractRef = new Label(paymentDetail.getContractCost().getContract().getContractId());
				Contractresource contractresource = paymentDetail.getContractCost().getContractresource();
				Label resourceRef;
				if (contractresource != null) {
					resourceRef = new Label(paymentDetail.getContractCost().getContractresource().getResourceRef());
				} else {
					resourceRef = new Label(paymentDetail.getContractCost().getContract().getContractId());
				}
				Label costType = new Label(paymentDetail.getContractCost().getCostType().getName());
				Label costDetail = new Label(paymentDetail.getContractCost().getDetail());
				Label counterParty = new Label(paymentDetail.getContractCost().getCompany().getCompanyCode());
				Label amount = new Label(paymentDetail.getContractCost().getAmount().toString());

				Double bal = paymentDetail.getContractCost().getAmount()
						- paymentDetail.getContractCost().getPayedAmount()
						- paymentDetail.getContractCost().getRequestedAmount();
				Label balAmount = new Label(bal.toString());
				Label currency = new Label(paymentDetail.getContractCost().getCurrency().getName());
				TextField payAmount = new TextField();
				payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Pay Amount Value is a Double and has 1-3 decimal places."));
				payAmount.addValueChangeListener(e -> {
					try {
						payAmount.validate();
						Double totalAmount = 0.0;
						for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
							int iid = (Integer) ids.next();
							com.vaadin.data.Item item = table.getItem(iid);
							TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
							totalAmount += NumberUtils.parseDouble(payAmountSelect.getValue());
						}
						AmountValue.setValue(totalAmount.toString());
						submit.setEnabled(true);

					} catch (InvalidValueException e2) {
						Notification.show(e2.getMessage());
						payAmount.setValidationVisible(true);
						submit.setEnabled(false);
					}
				});
				Label costId = new Label(paymentDetail.getContractCost().getId().toString());

				Button remove = new Button("Remove");
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[11];
				linesTypical[0] = contractRef;
				linesTypical[1] = resourceRef;
				linesTypical[2] = costId;
				linesTypical[3] = costType;
				linesTypical[5] = costDetail;
				linesTypical[4] = counterParty;
				linesTypical[6] = amount;
				linesTypical[7] = balAmount;
				linesTypical[8] = payAmount;
				linesTypical[9] = currency;
				linesTypical[10] = remove;
				table.addItem(linesTypical, new Integer(j));
				j++;
			}
		}
		table.setPageLength(table.getItemIds().size());
		this.PaymentDetailList.addAll(PaymentDetailList);
	}

	// 提交后关闭
	public void commitAfter() {
		close();
//		ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
//		view.getContractPaymentView().initDate(contract);
		paymentRefresh.refresh();
	}

	public BeanItemContainer<ContractPaymentDetail> getContractCostContainer() {
		return contractCostContainer;
	}

	public void setContractCostContainer(BeanItemContainer<ContractPaymentDetail> contractCostContainer) {
		this.contractCostContainer = contractCostContainer;
	}

	public List<ContractPaymentDetail> getPaymentDetailList() {
		return PaymentDetailList;
	}

	public void setPaymentDetailList(List<ContractPaymentDetail> paymentDetailList) {
		PaymentDetailList = paymentDetailList;
	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			com.vaadin.data.Item item = table.getItem(rowId);
			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractPaymentDetail PaymentDetail = contractPaymentDetailService
					.findByContractCostAndContractPayment(contractCost, contractPayment);
			
			// 2017-02-14 BE-32
			contractCost.setUpdateBy(getCurrentUser());
			contractCost.setUpdateTime(new Date());
			
			if (PaymentDetail != null) {
				contractCost.setRequestedAmount(contractCost.getRequestedAmount() - PaymentDetail.getAmount());
				contractCostService.save(contractCost);
				contractPaymentDetailService.delete(PaymentDetail);
			}
			table.removeItem(rowId);
			Double totalAmount = 0.0;
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item items = table.getItem(iid);
				TextField payAmountSelect = (TextField) (items.getItemProperty("payAmount").getValue());
				totalAmount += NumberUtils.parseDouble(payAmountSelect.getValue());
			}
			for (ContractPaymentDetail PaymentDetailOld : PaymentDetailList) {
				if (PaymentDetailOld.getContractCost().getId() == new Integer(contractCostid.getValue()).intValue()) {
					PaymentDetailList.remove(PaymentDetailOld);
					break;
				}
			}
			AmountValue.setValue(totalAmount.toString());
			table.setPageLength(table.getItemIds().size());
		}
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }
}
