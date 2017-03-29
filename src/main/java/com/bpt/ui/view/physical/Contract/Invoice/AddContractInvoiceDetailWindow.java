package com.bpt.ui.view.physical.Contract.Invoice;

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
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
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
	private ComboBox companyComboBox;
	private List<Company> companyList;
	private Company counterparty;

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
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);

		Label company = new Label("Company　");
		companyComboBox = new ComboBox();
		companyComboBox.setWidth("200px");
		BeanItemContainer<Company> companyContainer = new BeanItemContainer<Company>(Company.class);
		companyContainer.addAll(companyList);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyCode");

		Label space1 = new Label("");
		space1.setWidth("20px");

		Label contractRef = new Label("Contract Ref　");
		contractRefValue = new TextField();

		Label space2 = new Label("");
		space2.setWidth("20px");

		Button search = new Button("Search");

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
				Notification.show("Please enter a query condition.");
				return;
			}

/*			if (companyComboBox.getValue() == null) {
				Notification.show("Please select a Company.");
				return;
			}
*/
			contractCostList.clear();

/*			Company tmp = counterparty;
			if (counterparty.getId() == null) {
				if (companyComboBox.getValue() != null) {
					tmp = (Company) companyComboBox.getValue();
				}
			}
*/
			Company tmp = new Company();
			if (companyComboBox.getValue() != null) {
				tmp = (Company) companyComboBox.getValue();
			}
			
			contractCostList = contractCostService.findByCompanyAndContractAndConfirm(tmp.getId(), contractRefValue.getValue());

			initData();
		});

		table = new Table();
        table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", "Cost ID");
		table.setColumnHeader("contractresource", "Cost Center");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("costDetail", "Cost Detail");
		table.setColumnHeader("amount", "Total Amount");
		table.setColumnHeader("balAmount", "Bal. Amount");
		table.setColumnHeader("currency", "Currency");

		table.setPageLength(3);

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("contractresource", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id", "contractresource", "costType", "counterParty", "costDetail", "amount", "balAmount",
				"currency");
		mainLayout.addComponent(table);
		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");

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
				com.vaadin.data.Item item = table.getItem(iid);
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
							Notification.show("Please select the same Company, error in line " + line + ".");
							return ;
						}
					}
				
					count_c ++;
					
					if (count_r == 0) {
						resourceRef = contractresource.getValue();
					} else {
						String tmp = contractresource.getValue();

						if (!StringUtils.equals(resourceRef, tmp)) {
							submit.setEnabled(true);
							Notification.show("Please select the same Resource, error in line " + line + ".");
							return ;
						}
					}
				
					count_r ++;
					
					Set<ContractCost> existSet = new HashSet<ContractCost>();
					for (ContractInvoiceDetail invoiceOldDetail : this.InvoiceDetailList) {
						existSet.add(invoiceOldDetail.getContractCost());
					}
					
					if (select.isEnabled()) {
						ContractCost contractCost = contractCostService
								.findById(new Integer(contractCostid.getValue()).intValue());
						
						if (contractCost == null) {
							continue;
						}else if(!existSet.contains(contractCost)){
							ContractInvoiceDetail InvoiceDetail = new ContractInvoiceDetail();
							InvoiceDetail.setContractCost(contractCost);
							InvoiceDetail.setCurrency(contractCost.getCurrency());
							newInvoiceDetailList.add(InvoiceDetail);
						}
					}
				}
				
				line ++;
			}
			
			if (!StringUtils.isTrimEmpty(companyName) && counterparty != null && counterparty.getId() != null
					&& !StringUtils.equals(companyName, counterparty.getCompanyCode())) {
				submit.setEnabled(true);
				Notification.show("The selected company is not the same as the invoice Counterparty.");
				return ;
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
				if (selectinvoice.getContractCost().getId() == contractCost.getId()) {
					select.setValue(true);
					select.setEnabled(false);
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
			
			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label();
			if (contractCost.getCompany() != null)
				counterParty.setValue(contractCost.getCompany().getCompanyCode());
			
			Double amountValue = contractCost.getAmount() == null ? 0D : contractCost.getAmount();
			Label amount = new Label(df.format(amountValue));

			Double bal = amountValue
					- contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost);
			Label balAmount = new Label(df.format(bal));
			
			Label currency = new Label();
			if (contractCost.getCurrency() != null)
				currency.setValue(contractCost.getCurrency().getName());
			
			Label id = new Label(contractCost.getId().toString());

			Object[] linesTypical = new Object[9];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = resourceRef;
			linesTypical[3] = costType;
			linesTypical[4] = counterParty;
			linesTypical[5] = costDetail;
			linesTypical[6] = amount;
			linesTypical[7] = balAmount;
			linesTypical[8] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
//		table.setPageLength(table.getItemIds().size());
	}

	public void initData(Company counterparty, Contract contract, List<ContractInvoiceDetail> selectInvoiceDetailList) {
		// contractCostList = contractCostService.findByContract(contract);
		contractCostList = new ArrayList<ContractCost>();
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());
		// if (ObjectUtils.isEmpty(selectInvoiceDetailList)) {
		// counterparty = new Company();
		// companyComboBox.setReadOnly(false);
		// } else {
		// counterparty =
		// selectInvoiceDetailList.get(0).getContractCost().getCompany();
		// companyComboBox.setValue(counterparty);
		// companyComboBox.setReadOnly(true);
		// }
		if (counterparty != null) {
			this.counterparty = counterparty;
			companyComboBox.setValue(counterparty);
//			companyComboBox.setEnabled(false);
		}
		initData();
	}

	public void initData(List<ContractInvoiceDetail> selectInvoiceDetailList) {
		contractCostList = new ArrayList<ContractCost>();
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		initData();
	}
}
