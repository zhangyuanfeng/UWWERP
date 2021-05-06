package com.bpt.ui.view.physical.Contract.confirmpayment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractresourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

//有非法字符
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ConfirmPaymentWindow extends Window implements InvoiceSelect {

	private Label paymentRefValue;
	private Label counterPartyValue;
	private Label amountValue;
	private Label currencyValue;
	private Label bankValue;
	private Label accountValue;
	private Label paymentDateValue;
	private Label contractIdValue;
	private Label resourceValue;
	private Label lcNoValue;
	private Label paymentPartyValue;
	private Table infoTable;
	private Button addinvoiceBtn;
	private Button submitBtn;
	private Button draftBtn;
	private List<ContractPaymentDetail> paymentDetailList;
	private int j = 1;
	private BigDecimal payTotalAmt = new BigDecimal("0");
	private ContractPayment contractPayment;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	public ConfirmPaymentWindow() {

	}

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {

		setWidth("1100px");
		center();
		setCaption(StringConstants.Browse_Receive_Payment);
		setModal(true);
		// 主布局
		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 信息布局
		GridLayout grid = buidGrid();
		mainLayout.addComponent(grid);
		// 添加发票的按钮
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		addinvoiceBtn = new Button(StringConstants.ADD_INVOICE);
		addinvoiceBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(addinvoiceBtn);
		btnLayout.setComponentAlignment(addinvoiceBtn, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(btnLayout);
		// 显示发票详细的table
		Table table = buildTable();
		mainLayout.addComponent(table);

		// 保存草稿
		HorizontalLayout actionLayout = new HorizontalLayout();
		draftBtn = new Button(StringConstants.Save_Draft);
		draftBtn.addStyleName("erp-btn erp-secondy");
		mainLayout.addComponent(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		actionLayout.addComponent(draftBtn);
		actionLayout.setComponentAlignment(draftBtn, Alignment.MIDDLE_CENTER);
		// 提交按钮
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		actionLayout.addComponent(submitBtn);
		actionLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		setContent(panel);
	}

	// 上方信息显示grid创建
	public GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(6, 4);
		editGrid.addStyleName("erp-form-view");
		editGrid.setWidth("100%");

		Label paymentRefLabel = new Label(StringConstants.Payment_Ref);
		paymentRefLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentRefLabel, 0, 0);
		paymentRefValue = new Label();
		paymentRefValue.addStyleName("erp-form-control");
		editGrid.addComponent(paymentRefValue, 1, 0);

		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(counterPartyLabel, 2, 0);
		counterPartyValue = new Label();
		counterPartyValue.addStyleName("erp-form-control");
		editGrid.addComponent(counterPartyValue, 3, 0);

		Label amountLabel = new Label(StringConstants.PAYMENT_AMOUNT);
		amountLabel.addStyleName("erp-control-label");
		editGrid.addComponent(amountLabel, 4, 0);
		amountValue = new Label();
		amountValue.addStyleName("erp-form-control");
		editGrid.addComponent(amountValue, 5, 0);

		Label currencyLabel = new Label(StringConstants.Currency);
		currencyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(currencyLabel, 0, 1);
		currencyValue = new Label();
		currencyValue.addStyleName("erp-form-control");
		editGrid.addComponent(currencyValue, 1, 1);

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-control-label");
		editGrid.addComponent(bankLabel, 2, 1);
		bankValue = new Label();
		bankValue.addStyleName("erp-form-control");
		editGrid.addComponent(bankValue, 3, 1);

		Label accountLabel = new Label(StringConstants.USER_ACCOUNT);
		accountLabel.addStyleName("erp-control-label");
		editGrid.addComponent(accountLabel, 4, 1);
		accountValue = new Label();
		accountValue.addStyleName("erp-form-control");
		editGrid.addComponent(accountValue, 5, 1);

		Label paymentDateLabel = new Label(StringConstants.Payment_Date);
		paymentDateLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentDateLabel, 0, 2);
		paymentDateValue = new Label();
		paymentDateValue.addStyleName("erp-form-control");
		editGrid.addComponent(paymentDateValue, 1, 2);

		Label contractIdLabel = new Label(StringConstants.CONTRACT_REF);
		contractIdLabel.addStyleName("erp-control-label");
		editGrid.addComponent(contractIdLabel, 2, 2);
		contractIdValue = new Label();
		contractIdValue.addStyleName("erp-form-control");
		editGrid.addComponent(contractIdValue, 3, 2);

		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		resourceRefLabel.addStyleName("erp-control-label");
		editGrid.addComponent(resourceRefLabel, 4, 2);
		resourceValue = new Label();
		resourceValue.addStyleName("erp-form-control");
		editGrid.addComponent(resourceValue, 5, 2);

		Label lcNoLabel = new Label(StringConstants.LC_No);
		lcNoLabel.addStyleName("erp-control-label");
		editGrid.addComponent(lcNoLabel, 0, 3);
		lcNoValue = new Label();
		lcNoValue.addStyleName("erp-form-control");
		editGrid.addComponent(lcNoValue, 1, 3, 3, 3);

		Label paymentPartyLabel = new Label(StringConstants.PAYMENT_PARTY);
		paymentPartyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentPartyLabel, 4, 3);
		paymentPartyValue = new Label();
		paymentPartyValue.addStyleName("erp-form-control");
		editGrid.addComponent(paymentPartyValue, 5, 3);

		return editGrid;
	}

	// 显示发票详细的table
	public Table buildTable() {
		infoTable = new Table();
		infoTable.setWidth("100%");
		infoTable.addStyleName("erp-table erp-table-striped");
		infoTable.setColumnHeader("invoiceId", StringConstants.Invoice_ID);
		infoTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		infoTable.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		infoTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		infoTable.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		infoTable.setColumnHeader("invoiceStatus", StringConstants.INVOICE_STATUS);
		infoTable.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		infoTable.setColumnHeader("amount", StringConstants.Total_Amount);
		infoTable.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		infoTable.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		infoTable.setColumnHeader("bankCharge", StringConstants.BANK_CHARGE_CONFIRM);
		infoTable.setColumnHeader("currency", StringConstants.Currency);
		infoTable.setColumnHeader("action", StringConstants.ACTION);

		infoTable.addContainerProperty("invoiceId", Label.class, null);
		infoTable.addContainerProperty("invoiceRef", Label.class, null);
		infoTable.addContainerProperty("invoiceType", Label.class, null);
		infoTable.addContainerProperty("counterParty", Label.class, null);
		infoTable.addContainerProperty("invoiceDetail", Label.class, null);
		infoTable.addContainerProperty("invoiceStatus", Label.class, null);
		infoTable.addContainerProperty("paymentRole", Label.class, null);
		infoTable.addContainerProperty("balAmount", Label.class, null);
		infoTable.addContainerProperty("amount", Label.class, null);
		infoTable.addContainerProperty("payAmount", TextField.class, null);
		infoTable.addContainerProperty("bankCharge", TextField.class, null);
		infoTable.addContainerProperty("currency", Label.class, null);
		infoTable.addContainerProperty("invoiceId", Label.class, null);
		infoTable.addContainerProperty("action", Button.class, null);
		infoTable.setWidth("90%");
		infoTable.setVisibleColumns("invoiceId","invoiceRef", "invoiceType", "counterParty", "invoiceDetail","invoiceStatus",
				"paymentRole", "amount", "balAmount", "payAmount", "bankCharge", "currency", "action");

		infoTable.setColumnHeader("payAmount", "Amt Total: " + NumberUtils.numberToString(this.payTotalAmt, true));

		infoTable.setFooterVisible(true);

		return infoTable;

	}

	public void initEvent() {
		// 添加发票的按钮
		addinvoiceBtn.addClickListener(e -> {
			SelectInvoiceWindow window = context.getBean(SelectInvoiceWindow.class, this);
			window.initData(paymentDetailList, contractPayment.getCounterparty(), contractPayment.getPaymentRef(),
					NumberUtils.numberToString(contractPayment.getAmount(), true));
			UI.getCurrent().addWindow(window);
		});
		// 提交按钮
		draftBtn.addClickListener(e -> {
			// 检查公司以否一样，金额是否相等,不想等返回null
			List<ContractPaymentDetail> contractPaymentDetails = getDetailTable();
			if (contractPaymentDetails == null) {
				return;
			}
			for (ContractPaymentDetail tmp : contractPaymentDetails) {
				tmp.setPaymentId(contractPayment.getId());
			}
			contractPaymentDetailService.save(contractPaymentDetails);
			submitAfter();
		});
		// 提交按钮
		submitBtn.addClickListener(e -> {
			// 检查公司以否一样，金额是否相等,不想等返回null
			List<ContractPaymentDetail> contractPaymentDetails = checkDetailTable();
			if (contractPaymentDetails == null) {
				return;
			}
			Item statusd = new Item();
			
			//非BP公司发票必须先Completed
			if(!applicationConfiguration.getDefaultIntLE().getCompanyCode().equalsIgnoreCase("BP")) {
				for (ContractPaymentDetail tmp : contractPaymentDetails) {
					if(tmp.getContractInvoice().getInvoiceStatusId().getId().intValue()!= ItemConstants.ITEM_INVOICE_COMPLETED){
						NotificationUtil.error("All Inovice must completed before confirm payment");
						return;
					}
				}
			}
			statusd.setId(ItemConstants.ITEM_PAYMENT_COMPLETED);
			contractPayment.setPaymentStatus(statusd);
			contractPayment.setUpdateTime(new Date());
			contractPayment.setUpdateBy(getCurrentUser());
			contractPaymentService.save(contractPayment);
			
			for (ContractPaymentDetail tmp : contractPaymentDetails) {
				tmp.setPaymentId(contractPayment.getId());
			}
			contractPaymentDetailService.save(contractPaymentDetails);
			submitAfter();
		});
	}

	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPayment;

		List<Contractresource> contractresourceList = new ArrayList<Contractresource>();

		if (!contractPayment.getPaymentRef().equals(""))
			paymentRefValue.setValue(contractPayment.getPaymentRef());
		if (contractPayment.getCounterparty() != null)
			counterPartyValue.setValue(contractPayment.getCounterparty().getCompanyCode());
		if (contractPayment.getAmount() != null)
			amountValue.setValue(NumberUtils.numberToString(contractPayment.getAmount(), true));
		if (contractPayment.getCurrency() != null)
			currencyValue.setValue(contractPayment.getCurrency().getName());
		if (contractPayment.getBankAccount() != null) {
			bankValue.setValue(contractPayment.getBankAccount().getBank().getCompanyName());
			accountValue.setValue(contractPayment.getBankAccount().getAccountNo());
		}
		if (contractPayment.getLc() != null) {
			lcNoValue.setValue(contractPayment.getLc().getLcReference());
		}
		if (contractPayment.getPaymentDate() != null)
			paymentDateValue.setValue(contractPayment.getPaymentDate().toString());
		if (contractPayment.getContractId() != null) {
			Contract ct = contractService.findById(contractPayment.getContractId());
			contractIdValue.setValue(ct.getContractId());
			contractresourceList = contractresourceService.findByContract(ct);
			StringJoiner st = new StringJoiner("/");
			for (Contractresource cr : contractresourceList) {
				st.add(cr.getResourceRef());
			}
			resourceValue.setValue(st.toString());
		}

		if (contractPayment.getPaymentParty() != null)
			paymentPartyValue.setValue(contractPayment.getPaymentParty());

		this.paymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		// 遍历由"发票弹出窗选出的发票"
		for (ContractPaymentDetail paymentDetail : paymentDetailList) {
			Label invoiceRef = new Label(paymentDetail.getContractInvoice().getInvoiceRef());
			Label invoiceType = new Label();
			if (paymentDetail.getContractInvoice().getInvoiceType() != null) {
				invoiceType.setValue(paymentDetail.getContractInvoice().getInvoiceType().getName());
			}
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label invoiceStatus = new Label(paymentDetail.getContractInvoice().getInvoiceStatusId().getName());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyCode());
			Label amount = new Label(NumberUtils.bigDecimalToString(paymentDetail.getContractInvoice().getAmount()));
			Label paymentRole = new Label(paymentDetail.getContractInvoice().getPaymentRole().getName());
			BigDecimal bal = paymentDetail.getContractInvoice().getAmount();
			Label balAmount = new Label(NumberUtils.bigDecimalToString(bal));
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			TextField payAmount = new TextField();

			payAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-3 decimal places."));
			payAmount.setValue(NumberUtils.bigDecimalToString(paymentDetail.getAmount()));
			payAmount.addValueChangeListener(e -> {
				try {
					updateInvoiceAmt();
					String value = payAmount.getValue();
					String newstr = payAmount.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						payAmount.setValue(newstr);
						return;
					}

					// payAmount.validate();
					BigDecimal totalAmount = new BigDecimal("0.0");
					for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
						int iid = (Integer) ids.next();
						com.vaadin.v7.data.Item item = infoTable.getItem(iid);
						TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
						totalAmount = totalAmount.add(new BigDecimal(payAmountSelect.getValue()));
					}
				} catch (InvalidValueException e2) {
					NotificationUtil.error(e2.getMessage());
					payAmount.setValidationVisible(true);
				}
			});
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());

			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new RowDeleteListener(new Integer(j)));
			TextField bc = new TextField();
			bc.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-3 decimal places."));
			bc.addValueChangeListener(e -> {
				updateInvoiceAmt();
				updateSum();
			});
			bc.setValue("0");
			bc.addValidator(new Validator() {

				@Override
				public void validate(Object value) throws InvalidValueException {
					// try {

					if (value != null) {
						BigDecimal charge = new BigDecimal(value.toString());
						if (charge.compareTo(new BigDecimal("200")) > 0) {
							throw new InvalidValueException("Bank Charge Cannot Exceed 200");
						}
						if (charge.add(new BigDecimal(payAmount.getValue()))
								.compareTo(paymentDetail.getContractInvoice().getAmount()) > 0) {
							throw new InvalidValueException("Pay Amount And Bank Charge Cannot Exceed Invoice Amount");
						}
					}
					// }catch (Exception e) {
					// throw new InvalidValueException("Number Format invalid");
					// }

				}

			});

			Object[] linesTypical = new Object[13];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = invoiceStatus;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = payAmount;
			linesTypical[10] = bc;
			linesTypical[11] = currency;
			linesTypical[12] = remove;
			infoTable.addItem(linesTypical, new Integer(j));
			j++;
		}
		// 表格footer
		updateSum();
	}

	// 更新Pay Amount和bankCharge的汇总值
	private void updateSum() {

		BigDecimal payAmountSum = new BigDecimal("0");
		BigDecimal bankChargeSum = new BigDecimal("0");

		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = infoTable.getItem(iid);

			TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
			if (payAmount != null && payAmount.getValue() != null && !payAmount.getValue().isEmpty())
				payAmountSum = payAmountSum.add(new BigDecimal(payAmount.getValue()));

			TextField bankCharge = (TextField) (item.getItemProperty("bankCharge").getValue());
			if (bankCharge != null && bankCharge.getValue() != null && !bankCharge.getValue().isEmpty())
				bankChargeSum = bankChargeSum.add(new BigDecimal(bankCharge.getValue()));
		}

		infoTable.setColumnFooter("payAmount", FormatUtil.formatBigDecimal(payAmountSum));
		infoTable.setColumnFooter("bankCharge", FormatUtil.formatBigDecimal(bankChargeSum));
	}

	// 在选择发票弹出窗，选择了发票提交后，进行table中数据的添加
	public void initEditPaymentData(List<ContractPaymentDetail> PaymentDetailList) {

		Set<Integer> existSet = new HashSet<Integer>();
		// "当前发票详细"保存到集合中
		for (ContractPaymentDetail paymentOldDetail : this.paymentDetailList) {
			existSet.add(paymentOldDetail.getId());
		}

		// 遍历由"发票弹出窗选出的发票"
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			Label invoiceRef = new Label(paymentDetail.getContractInvoice().getInvoiceRef());
			Label invoiceType = new Label();
			if (paymentDetail.getContractInvoice().getInvoiceType() != null) {
				invoiceType.setValue(paymentDetail.getContractInvoice().getInvoiceType().getName());
			}
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label invoiceStatus = new Label(paymentDetail.getContractInvoice().getInvoiceStatusId().getName());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyCode());
			Label amount = new Label(NumberUtils.bigDecimalToString(paymentDetail.getContractInvoice().getAmount()));
			Label paymentRole = new Label(paymentDetail.getContractInvoice().getPaymentRole().getName());
			BigDecimal bal = paymentDetail.getContractInvoice().getAmount();
			Label balAmount = new Label(NumberUtils.bigDecimalToString(bal));
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			TextField payAmount = new TextField();
			payAmount.setValue(bal.toString());
			payAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-3 decimal places."));
			payAmount.addValueChangeListener(e -> {
				try {
					updateInvoiceAmt();
					String value = payAmount.getValue();
					String newstr = payAmount.getValue().trim().replaceAll(",", "");

					if (!value.equals(newstr)) {
						payAmount.setValue(newstr);
						return;
					}

					// payAmount.validate();
					BigDecimal totalAmount = new BigDecimal("0.0");
					for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
						int iid = (Integer) ids.next();
						com.vaadin.v7.data.Item item = infoTable.getItem(iid);
						TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
						totalAmount = totalAmount.add(new BigDecimal(payAmountSelect.getValue()));
					}
				} catch (InvalidValueException e2) {
					NotificationUtil.error(e2.getMessage());
					payAmount.setValidationVisible(true);
				}
				updateSum();
			});
			TextField bc = new TextField();
			bc.addValueChangeListener(e -> {
				updateInvoiceAmt();
				updateSum();
			});
			payAmount.addValidator(new Validator() {

				@Override
				public void validate(Object value) throws InvalidValueException {
					BigDecimal payAmt = new BigDecimal(value.toString());
					if (payAmt.compareTo(paymentDetail.getContractInvoice().getAmount()) > 0) {
						throw new InvalidValueException("Pay Amount Cannot Exceed Invoice Amount");
					}

					if (bc != null && !bc.getValue().isEmpty()) {
						BigDecimal charge = new BigDecimal(bc.getValue());
						if (charge.add(new BigDecimal(value.toString()))
								.compareTo(paymentDetail.getContractInvoice().getAmount()) > 0) {
							throw new InvalidValueException("Pay Amount And Bank Charge Cannot Exceed Invoice Amount");
						}
					}
				}
			});
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());

			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			bc.addValidator(new Validator() {

				@Override
				public void validate(Object value) throws InvalidValueException {
					if (value != null && !value.toString().isEmpty()) {
						BigDecimal charge = new BigDecimal(value.toString());
						if (charge.compareTo(new BigDecimal("200")) > 0) {
							throw new InvalidValueException("Bank Charge Cannot Exceed 200");
						}
						if (charge.add(new BigDecimal(payAmount.getValue()))
								.compareTo(paymentDetail.getContractInvoice().getAmount()) > 0) {
							throw new InvalidValueException("Pay Amount And Bank Charge Cannot Exceed Invoice Amount");
						}
					}
				}
			});

			Object[] linesTypical = new Object[13];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] =  invoiceStatus;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = payAmount;
			linesTypical[10] = bc;
			linesTypical[11] = currency;
			linesTypical[12] = remove;
			infoTable.addItem(linesTypical, new Integer(j));
			j++;
		}
		this.paymentDetailList.addAll(PaymentDetailList);
		infoTable.setPageLength(infoTable.getItemIds().size() + 1);

		updateInvoiceAmt();
		// 表格footer
		updateSum();
	}

	private void updateInvoiceAmt() {
		BigDecimal invTotal = new BigDecimal("0");
		for (Object itemId : this.infoTable.getItemIds()) {
			BigDecimal invAmt = new BigDecimal(
					((TextField) (this.infoTable.getItem(itemId).getItemProperty("payAmount").getValue())).getValue());
			BigDecimal bcAmt = new BigDecimal("0");

			if (!((TextField) (this.infoTable.getItem(itemId).getItemProperty("bankCharge").getValue())).getValue()
					.isEmpty()) {
				bcAmt = new BigDecimal(
						((TextField) (this.infoTable.getItem(itemId).getItemProperty("bankCharge").getValue()))
								.getValue());
			}
			if (((Label) this.infoTable.getItem(itemId).getItemProperty("paymentRole").getValue()).getValue()
					.equalsIgnoreCase("AR")) {
				invTotal = invTotal.add(invAmt);
			} else { // AP subtract
				invTotal = invTotal.subtract(invAmt);
			}
			invTotal = invTotal.subtract(bcAmt);
		}

		this.payTotalAmt = invTotal;
		// infoTable.setColumnHeader("payAmount", "Total:
		// "+NumberUtils.numberToString(this.payAmt,true)+ "Diff :
		// "+NumberUtils.numberToString(contractPayment.getAmount().subtract(this.payAmt),true));
		infoTable.setColumnHeader("payAmount",
				"Diff : " + NumberUtils.numberToString(contractPayment.getAmount().subtract(this.payTotalAmt), true));

	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			// 得到移除行的顺序号
			com.vaadin.v7.data.Item item = infoTable.getItem(rowId);
			// 取到表格中显示的发票Id
			Label contractInvoiceid = (Label) (item.getItemProperty("invoiceId").getValue());
			// 根据Id找到发票
			ContractInvoice contractInvoice = contractInvoiceService
					.findById(new Integer(contractInvoiceid.getValue()).intValue());
			// 根据发票和公司找到付款详细
			ContractPaymentDetail PaymentDetail = contractPaymentDetailService
					.findByContractInvoiceAndPayment(contractInvoice, contractPayment);

			// 2017-02-14 BE-32
			contractInvoice.setUpdateBy(getCurrentUser());
			contractInvoice.setUpdateTime(new Date());

			if (PaymentDetail != null) {
//				contractInvoice.setAmount(contractInvoice.getAmount().subtract(PaymentDetail.getAmount()));
//				contractInvoiceService.save(contractInvoice);
				contractPaymentDetailService.delete(PaymentDetail);
			}
			infoTable.removeItem(rowId);
			// 去掉remove了的ContractPaymentDetail
			Iterator<ContractPaymentDetail> stuIter = paymentDetailList.iterator();
			while (stuIter.hasNext()) {
				ContractPaymentDetail paymentDetailOld = stuIter.next();
				if (paymentDetailOld.getContractInvoice().getId() == new Integer(contractInvoiceid.getValue())
						.intValue())
					stuIter.remove();
			}

			updateInvoiceAmt();
			updateSum();
		}

	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private List<ContractPaymentDetail> getDetailTable() {

		List<ContractPaymentDetail> contractPaymentDetails = new ArrayList<ContractPaymentDetail>();

		String companyName = "";
		BigDecimal totalAmount = new BigDecimal("0.0"); // 用来存放总的付款金额
		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = infoTable.getItem(iid);

			Label counterParty = (Label) item.getItemProperty("counterParty").getValue();
			Label paymentRole = (Label) item.getItemProperty("paymentRole").getValue();

			companyName = counterParty.getValue();
			// // 判断付款上的公司是否与发票的公司一致
			// if (!contractPayment.getCounterparty().getCompanyCode().equals(companyName))
			// {
			// NotificationUtil.error("Counter Party is not same");
			// return null;
			// }
			// 取出表格中输入的付款金额,进行相加
			TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());

			if (payAmountSelect.getValue().equals("")) {
				NotificationUtil.error("Please input a number in pay amount");
				return null;
			}
			if (paymentRole.getValue().equals("AR")) {
				totalAmount = totalAmount.add(new BigDecimal(payAmountSelect.getValue()));
			} else {
				totalAmount = totalAmount.subtract(new BigDecimal(payAmountSelect.getValue()));
			}

			TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
			Label invoiceid = (Label) (item.getItemProperty("invoiceId").getValue());

			// 根据发票Id得到发票
			ContractInvoice invoice = contractInvoiceService.findById(new Integer(invoiceid.getValue()).intValue());
			// 根据发票和公司得到付款详细
			ContractPaymentDetail paymentDetail = contractPaymentDetailService.findByContractInvoiceAndPayment(invoice,
					contractPayment);
			// 如果已有付款详细，则金额更新，没有则新建
			if (paymentDetail != null) {
				paymentDetail.setAmount(new BigDecimal(payAmount.getValue()));
				paymentDetail.setCurrency(invoice.getCurrency().getId());
			} else {
				paymentDetail = new ContractPaymentDetail();
				paymentDetail.setAmount(new BigDecimal(payAmount.getValue()));
				paymentDetail.setContractInvoice(invoice);
				paymentDetail.setPaymentId(contractPayment.getId());
				paymentDetail.setCurrency(invoice.getCurrency().getId());
			}
			contractPaymentDetails.add(paymentDetail);
		}
		return contractPaymentDetails;
	}

	private List<ContractPaymentDetail> checkDetailTable() {

		List<ContractPaymentDetail> contractPaymentDetails = new ArrayList<ContractPaymentDetail>();

		String companyName = "";
		BigDecimal totalAmount = new BigDecimal("0.0"); // 用来存放总的付款金额
		BigDecimal bankCharge = new BigDecimal("0");
		BigDecimal totalBc = new BigDecimal("0");

		for (Iterator ids = infoTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = infoTable.getItem(iid);

			Label counterParty = (Label) item.getItemProperty("counterParty").getValue();
			Label paymentRole = (Label) item.getItemProperty("paymentRole").getValue();

			companyName = counterParty.getValue();
			// 判断付款上的公司是否与发票的公司一致
			// if (!contractPayment.getCounterparty().getCompanyCode().equals(companyName))
			// {
			// NotificationUtil.error("Counter Party is not same");
			// return null;
			// }
			// 取出表格中输入的付款金额,进行相加
			TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
			TextField bcSel = (TextField) (item.getItemProperty("bankCharge").getValue());

			try {
				payAmountSelect.validate();
				bcSel.validate();
			} catch (InvalidValueException e) {
				NotificationUtil.error(e.getMessage());
			}

			if (bcSel != null && !bcSel.isEmpty()) {
				BigDecimal d = new BigDecimal(bcSel.getValue().toString());
				if (d.compareTo(new BigDecimal("200")) > 0) {
					NotificationUtil.error("Bank Charge Cannot Exceed 200");
					return null;
				}

				totalBc = totalBc.add(d);
			}

			if (payAmountSelect.getValue().equals("")) {
				NotificationUtil.error("Please input a number in pay amount");
				return null;
			}
			if (paymentRole.getValue().equals("AR")) {
				totalAmount = totalAmount.add(new BigDecimal(payAmountSelect.getValue()));
			} else {
				totalAmount = totalAmount.subtract(new BigDecimal(payAmountSelect.getValue()));
			}

			// TextField payAmount = (TextField)
			// (item.getItemProperty("payAmount").getValue());
			Label invoiceid = (Label) (item.getItemProperty("invoiceId").getValue());

			// 根据发票Id得到发票
			ContractInvoice invoice = contractInvoiceService.findById(new Integer(invoiceid.getValue()).intValue());
			// 根据发票和公司得到付款详细
			ContractPaymentDetail paymentDetail = contractPaymentDetailService.findByContractInvoiceAndPayment(invoice,
					contractPayment);
			// 如果已有付款详细，则金额更新，没有则新建
			if (paymentDetail != null) {
				BigDecimal payLineAmt = new BigDecimal("0");
				if (payAmountSelect.getValue() != null && !payAmountSelect.getValue().isEmpty()) {
					payLineAmt = new BigDecimal(payAmountSelect.getValue());
				}
				paymentDetail.setAmount(payLineAmt);
				paymentDetail.setCurrency(invoice.getCurrency().getId());
			} else {
				BigDecimal payLineAmt = new BigDecimal("0");
				if (payAmountSelect.getValue() != null && !payAmountSelect.getValue().isEmpty()) {
					payLineAmt = new BigDecimal(payAmountSelect.getValue().replace(",", ""));
				}

				paymentDetail = new ContractPaymentDetail();
				paymentDetail.setAmount(payLineAmt);
				paymentDetail.setContractInvoice(invoice);
				paymentDetail.setPaymentId(contractPayment.getId());
				paymentDetail.setCurrency(invoice.getCurrency().getId());
			}
			contractPaymentDetails.add(paymentDetail);
		}

		if (totalBc.compareTo(new BigDecimal("200")) > 0) {
			NotificationUtil.error("Total Bank Charge Should Not Exceed 200 For a Payment");
		}
		// 判断付款上的金额与表格中的总金额是否一致
		if (totalAmount.subtract(totalBc).compareTo(contractPayment.getAmount()) != 0) {
			// allow total amount is more than contract amount by 100 max - due to bank
			// charge
			NotificationUtil
					.error("Sum of pay amount : " + NumberUtils.numberToString(totalAmount.subtract(totalBc), true)
							+ " not equal to amount:" + contractPayment.getAmount().toString());
			return null;
		}

		return contractPaymentDetails;
	}

	public void submitAfter() {
		close();
		NotificationUtil.success("Success");
		ConfirmPaymentView view = (ConfirmPaymentView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}
}
