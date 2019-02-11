package com.bpt.ui.view.physical.Contract.Invoice;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddContractInvoiceDetailWindow extends Window {

	private Button submit;

	private ContractCostService contractCostService;

	private ContractInvoiceDetailService contractInvoiceDetailService;

	private ApplicationContext context;

	private Label ResourceRef;

	private TextField contractRefValue;

	private Table table;

	private BeanItemContainer<ContractInvoiceDetail> contractInvoiceContainer;

	private List<ContractInvoiceDetail> selectInvoiceDetailList;

	private List<ContractInvoiceDetail> InvoiceDetailList;

	private List<ContractCost> contractCostList;

	private InvoiceSelect invoiceSelect;

	// 2017-02-21 BE-49
	private ErpComboBox companyComboBox;
	private List<Company> companyList;
	private Company counterparty;
	@Autowired
	private AddContractInvoiceWindow addContractInvoiceWindow;

	public AddContractInvoiceDetailWindow(@Autowired ApplicationContext context, InvoiceSelect invoiceSelect,
			List<Company> companyList) {
		super(); // Set window caption
		center();
		this.invoiceSelect = invoiceSelect;
		this.companyList = companyList;

		counterparty = new Company();

		contractCostService = context.getBean(ContractCostService.class);

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);

		InvoiceDetailList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);

		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		companyComboBox = new ErpComboBox();
		companyComboBox.setWidth("200px");
		BeanItemContainer<Company> companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyList);
		companyComboBox.setContainerDataSource(companyContainer);

		Label space1 = new Label("");
		space1.setWidth("20px");

		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		contractRefValue = new TextField();

		Label space2 = new Label("");
		space2.setWidth("20px");

		Button search = new Button(StringConstants.Search);
		search.addStyleName("erp-btn erp-secondary");
		serachLayout.addComponent(company);
		serachLayout.setComponentAlignment(company, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(companyComboBox);
		serachLayout.addComponent(space1);
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(contractRefValue);
		serachLayout.addComponent(space2);
		serachLayout.addComponent(search);

		search.addClickListener(e -> {
			if (companyComboBox.getValue() == null && StringUtils.isTrimEmpty(contractRefValue.getValue())) {
				NotificationUtil.show("Please enter a query condition.");
				return;
			}

			/*
			 * if (companyComboBox.getValue() == null) { Notification.show(
			 * "Please select a Company."); return; }
			 */
			contractCostList.clear();

			/*
			 * Company tmp = counterparty; if (counterparty.getId() == null) {
			 * if (companyComboBox.getValue() != null) { tmp = (Company)
			 * companyComboBox.getValue(); } }
			 */
			Company tmp = new Company();
			if (companyComboBox.getValue() != null) {
				tmp = (Company) companyComboBox.getValue();
			}

			contractCostList = contractCostService.findByCompanyAndContractAndConfirm(tmp.getId(),
					contractRefValue.getValue());

			initData();
		});

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", StringConstants.Cost_ID);
		table.setColumnHeader("contractresource", StringConstants.Cost_Center);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("costDetail", StringConstants.Detail);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("contractresource", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("paymentRole", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id", "contractresource", "costType", "counterParty", "costDetail", "paymentRole","amount",
				"balAmount", "currency");
		mainLayout.addComponent(table);
		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		// submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			List<ContractInvoiceDetail> newInvoiceDetailList = new Vector();

			int count_c = 0;
			String companyName = "";
			int count_r = 0;
			String resourceRef = "";
			int line = 1;

			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.v7.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				Label contractCostid = (Label) (item.getItemProperty("id").getValue());

				Label contractresource = (Label) (item.getItemProperty("contractresource").getValue());
				Label counterParty = (Label) (item.getItemProperty("counterParty").getValue());

				if (select.getValue()) {
					if (count_c == 0) {
						companyName = counterParty.getValue();
					} else {
						String tmp = counterParty.getValue();

						if (!StringUtils.equals(companyName, tmp)) {
							submit.setEnabled(true);
							NotificationUtil.show("Please select the same Company, error in line " + line + ".");
							return;
						}
					}

					count_c++;

					if (count_r == 0) {
						resourceRef = contractresource.getValue();
					} else {
						String tmp = contractresource.getValue();

						if (!StringUtils.equals(resourceRef, tmp)) {
							submit.setEnabled(true);
							NotificationUtil.show("Please select the same Resource, error in line " + line + ".");
							return;
						}
					}

					count_r++;

					Set<ContractCost> existSet = new HashSet<ContractCost>();
					for (ContractInvoiceDetail invoiceOldDetail : this.InvoiceDetailList) {
						existSet.add(invoiceOldDetail.getContractCost());
					}

					if (select.isEnabled()) {
						ContractCost contractCost = contractCostService
								.findById(new Integer(contractCostid.getValue()).intValue());

						if (contractCost == null) {
							continue;
						} else if (!existSet.contains(contractCost)) {
							ContractInvoiceDetail InvoiceDetail = new ContractInvoiceDetail();
							InvoiceDetail.setContractCost(contractCost);
							InvoiceDetail.setCurrency(contractCost.getCurrency());
							newInvoiceDetailList.add(InvoiceDetail);
						}
					}
				}

				line++;
			}

			if (!StringUtils.isTrimEmpty(companyName) && counterparty != null && counterparty.getId() != null
					&& !StringUtils.equals(companyName, counterparty.getCompanyCode())) {
				submit.setEnabled(true);
				NotificationUtil.show("The selected company is not the same as the invoice Counterparty.");
				return;
			}

			invoiceSelect.initEditInvoiceData(newInvoiceDetailList);
			close();
		});

		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);

	}

	public void initData() {
		int j = 1;
		table.removeAllItems();

		if (ObjectUtils.isEmpty(contractCostList)) {
			return;
		}

		DecimalFormat df = new DecimalFormat("###,###,###,##0.00");

		for (ContractCost contractCost : contractCostList) {
			CheckBox select = new CheckBox();
			select.addStyleName("erp-checkbox");
			for (ContractInvoiceDetail selectinvoice : selectInvoiceDetailList) {
				if (selectinvoice.getContractCost().getId().compareTo(contractCost.getId()) == 0) {
					select.setValue(true);
					select.setEnabled(false);
				}
				if(selectinvoice.getContractCost().getContractresource()!=null&&selectinvoice.getContractCost().getContractresource().getId().compareTo(contractCost.getContractresource().getId())!=0){
					select.setEnabled(false);
					select.setVisible(false);
				}
			}

			Label resourceRef = new Label();
			if (contractCost.getContractresource() != null)
				resourceRef.setValue(contractCost.getContractresource().getResourceRef());
			else if (contractCost.getContract() != null)
				resourceRef.setValue(contractCost.getContract().getContractId());

			Label costType = new Label();
			if (contractCost.getCostType() != null)
				costType.setValue(contractCost.getCostType().getName());
			
			Label paymentRole = new Label();
			if (contractCost.getPaymentRole() != null) {
				paymentRole.setValue(contractCost.getPaymentRole().getName());
			}

			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label();
			if (contractCost.getCompany() != null)
				counterParty.setValue(contractCost.getCompany().getCompanyCode());

			BigDecimal amountValue = contractCost.getAmount() == null ? new BigDecimal("0") : contractCost.getAmount();
			Label amount = new Label(df.format(amountValue));

			BigDecimal bal = amountValue.subtract(contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost));
			Label balAmount = new Label(df.format(bal));

			Label currency = new Label();
			if (contractCost.getCurrency() != null)
				currency.setValue(contractCost.getCurrency().getName());

			Label id = new Label(contractCost.getId().toString());

			Object[] linesTypical = new Object[10];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = resourceRef;
			linesTypical[3] = costType;
			linesTypical[4] = counterParty;
			linesTypical[5] = costDetail;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		// table.setPageLength(table.getItemIds().size());
	}

	public void initData(Company counterparty, Contract contract, List<ContractInvoiceDetail> selectInvoiceDetailList) {

		contractCostList = new ArrayList<ContractCost>();
		table.removeAllItems();
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());

		if (counterparty != null) {
			this.counterparty = counterparty;
			companyComboBox.setValue(counterparty);
		}
		initData();
	}

	public void initData(List<ContractInvoiceDetail> selectInvoiceDetailList) {
		contractCostList = new ArrayList<ContractCost>();
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		initData();
	}
}
