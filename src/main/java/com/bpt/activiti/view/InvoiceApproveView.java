package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.physical.Contract.Invoice.LinkInvoiceSelect;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class InvoiceApproveView extends CustomComponent implements LinkInvoiceSelect {

	private TextField InvoiceRefValue;
	private ComboBox CounterpartyValue;
	private ComboBox InvoiceTypeValue;
	private TextField AmountValue;
	private ComboBox CurrencyValue;
	private Label StatusValue;
	private DateField InvoiceDateValue;
	private TextField detailValue;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	private ContractEventFileService contractEventFileService;

	private ContractCostService contractCostService;

	private ApplicationContext context;

	private Contract contract;

	private ContractInvoice contractInvoice;

	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Table upLoadTable ;

	private int j;
	
	public InvoiceApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		this.context=context;
		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		contractEventFileService=context.getBean(ContractEventFileService.class);
		contractCostService = context.getBean(ContractCostService.class);
	   
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		//mainLayout.setMargin(true);
		
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 4);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label(StringConstants.INVOICE_REF);
		gridLayout.addComponent(InvoiceRef, 0, 0);

		InvoiceRefValue = new TextField();
		InvoiceRefValue.setEnabled(false);
		InvoiceRefValue
				.addValidator(new StringLengthValidator("The Invoice Ref must be 0-100 characters.", 0, 100, true));
		gridLayout.addComponent(InvoiceRefValue, 1, 0);

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(CounterParty, 2, 0);

		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label InvoiceType = new Label(StringConstants.Invoice_Type);
		InvoiceTypeValue = new ComboBox();
		InvoiceTypeValue.setEnabled(false);
		ItemGroup InvoiceTypeValueGroup = new ItemGroup();
		InvoiceTypeValueGroup.setId(ItemConstants.GROUP_INVOICE_TYPE);
		List<Item> InvoiceTypeValueList = itemService.findByItemGroup(InvoiceTypeValueGroup);
		BeanItemContainer<Item> InvoiceTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		InvoiceTypeValueContainer.addAll(InvoiceTypeValueList);
		InvoiceTypeValue.setContainerDataSource(InvoiceTypeValueContainer);
		InvoiceTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		InvoiceTypeValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(InvoiceType, 4, 0);
		gridLayout.addComponent(InvoiceTypeValue, 5, 0);

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.setEnabled(false);
		AmountValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Amount is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(AmountValue, 1, 1);
		
		AmountValue.addValueChangeListener(e -> {
			try {
				String value = AmountValue.getValue();
				String newstr = AmountValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					AmountValue.setValue(newstr);
					return;
				}

				// 处理前后的值相等的情况下，再验证。
				AmountValue.validate();
				
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				AmountValue.setValidationVisible(true);
			}
		});
		


		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		CurrencyValue.setContainerDataSource(currencyValueContainer);
		CurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CurrencyValue.setEnabled(false);
		CurrencyValue.setItemCaptionPropertyId("name");

		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label Status = new Label(StringConstants.STATUS);
		gridLayout.addComponent(Status, 4, 1);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5, 1);

		Label InvoiceDate = new Label(StringConstants.INVOICE_DATE);
		InvoiceDateValue = new DateField();
		InvoiceDateValue.setEnabled(false);
		InvoiceDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(InvoiceDate, 0, 2);
		gridLayout.addComponent(InvoiceDateValue, 1, 2);

		Label detail = new Label(StringConstants.Detail);
		gridLayout.addComponent(detail, 2, 2);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.setEnabled(false);
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));
		gridLayout.addComponent(detailValue, 3, 2, 5, 2);

		Label costDetail = new Label(StringConstants.Cost_Detail);
		gridLayout.addComponent(costDetail, 0, 3);

/*		Button edit = new Button("Add Cost");
		gridLayout.addComponent(edit, 3, 3);
*/
		mainLayout.addComponents(gridLayout);

		table = new Table();
        table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resrouceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("costId", StringConstants.Cost_ID);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("costDetail", StringConstants.Cost_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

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

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"amount", "balAmount", "payAmount", "currency");
		table.setWidth("90%");
		mainLayout.addComponent(table);

		// 关联发票
		GridLayout linkInvoiceGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(linkInvoiceGridLayout);
		linkInvoiceGridLayout.setSpacing(true);
		linkInvoiceGridLayout.setWidth("100%");

		Label linkVoice = new Label(StringConstants.Link_Invoice);
		linkInvoiceGridLayout.addComponent(linkVoice, 0, 0);

		// 关联发票的表格
		linkInvoiceTable = buildLinkInvoiceTable();
		mainLayout.addComponent(linkInvoiceTable);

		// 关联附件的表格
		VerticalLayout upLoadLayout=buildFileTable();
		upLoadLayout.setEnabled(true);
		mainLayout.addComponent(upLoadLayout);
		
		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		//mainLayout.setEnabled(false);
		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
	}

	private Table buildLinkInvoiceTable() {
		linkInvoiceTable = new Table();
		linkInvoiceTable.addStyleName("erp-table erp-table-striped");
		linkInvoiceTable.setWidth("90%");

		linkInvoiceContainer = new BeanItemContainer<ContractInvoiceOffset>(ContractInvoiceOffset.class);
		linkInvoiceTable.setContainerDataSource(linkInvoiceContainer);
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());

		linkInvoiceTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		linkInvoiceTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		linkInvoiceTable.setColumnHeader("status", StringConstants.STATUS);
		linkInvoiceTable.setColumnHeader("amount", StringConstants.AMOUNT);
		linkInvoiceTable.setColumnHeader("offsetamount", StringConstants.AMOUNT);
		linkInvoiceTable.setColumnHeader("currency", StringConstants.Currency);
		linkInvoiceTable.setColumnHeader("detail", StringConstants.Detail);

		linkInvoiceTable.addGeneratedColumn("invoiceRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getInvoiceRef() == null)
					return null;
				return new Label(contractInvoice.getInvoiceRef());
			}
		});
		linkInvoiceTable.addGeneratedColumn("counterParty", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getCounterpartyId() == null)
					return null;
				return new Label(contractInvoice.getCounterpartyId().getCompanyCode());
			}
		});
		linkInvoiceTable.addGeneratedColumn("offsetamount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoiceOffset contractInvoiceOffset = ((ContractInvoiceOffset) itemId);
				DecimalFormat    df   = new DecimalFormat("######0.00");
				if (contractInvoiceOffset.getAmount() == null)
					return null;
				return new Label(df.format(contractInvoiceOffset.getAmount()));
			}
		});
		linkInvoiceTable.addGeneratedColumn("status", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getInvoiceStatusId() == null)
					return null;
				return new Label(contractInvoice.getInvoiceStatusId().getName());
			}
		});
		linkInvoiceTable.addGeneratedColumn("amount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(NumberUtils.doubleToString(contractInvoice.getAmount()));
			}
		});
		linkInvoiceTable.addGeneratedColumn("currency", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(contractInvoice.getCurrency().getName());
			}
		});
		linkInvoiceTable.addGeneratedColumn("detail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getDetail() == null)
					return null;
				return new Label(contractInvoice.getDetail());
			}
		});


		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "status", "amount","offsetamount", "currency", "detail");
		return linkInvoiceTable;
	}

/*	private List<ContractInvoiceDetail> checkDetailTable() {
		List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();

		int count = 0;
		String companyName = "";

		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.data.Item item = table.getItem(iid);

			Label label = (Label) (item.getItemProperty("counterParty").getValue());

			if (count == 0) {
				companyName = label.getValue();
			} else {
				String tmp = label.getValue();

				if (!StringUtils.equals(companyName, tmp)) {
					count += 1;
					Notification.show("Please select the same Company, error in line " + count + ".");
					return new ArrayList<ContractInvoiceDetail>();
				}
			}

			TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				InvoiceDetail.setCurrency(contractCost.getCurrency());
				InvoiceDetail.setAmount(new Double(payAmount.getValue()));
			} else {
				InvoiceDetail = new ContractInvoiceDetail();
				InvoiceDetail.setAmount(new Double(payAmount.getValue()));
				InvoiceDetail.setContractCost(contractCost);
				InvoiceDetail.setContractInvoice(contractInvoice);
				InvoiceDetail.setCurrency(contractCost.getCurrency());
			}

			contractInvoiceDetails.add(InvoiceDetail);
			count++;
		}

		return contractInvoiceDetails;
	}
*/

	public void initEditData(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;

		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);

		j = 1;
		//Remove table里的item
		table.removeAllItems();
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			Label contractRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
			Contractresource contractresource = invoiceDetail.getContractCost().getContractresource();
			Label resourceRef;
			if (contractresource != null) {
				resourceRef = new Label(invoiceDetail.getContractCost().getContractresource().getResourceRef());
			} else {
				resourceRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
			}
			Label costType = new Label(invoiceDetail.getContractCost().getCostType().getName());
			Label costDetail = new Label(invoiceDetail.getContractCost().getDetail());
			Label counterParty = new Label(invoiceDetail.getContractCost().getCompany().getCompanyCode());
			Label amount = new Label(NumberUtils.doubleToString(invoiceDetail.getContractCost().getAmount()));

			Double bal = invoiceDetail.getContractCost().getAmount() - contractInvoiceDetailService
					.findTotalInvoiceAmountByContractCost(invoiceDetail.getContractCost());
			Label balAmount = new Label(NumberUtils.doubleToString(bal));
			Label currency = new Label(invoiceDetail.getContractCost().getCurrency().getName());
			TextField payAmount = new TextField();
			payAmount.setEnabled(false);
			payAmount.setValue(NumberUtils.doubleToString(invoiceDetail.getAmount()));
			Label costId = new Label(invoiceDetail.getContractCost().getId().toString());

			Button remove = new Button("Remove");
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Object[] linesTypical = new Object[10];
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
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

	//	Double amount = contractInvoice.getAmount();
		// AmountValue.setValue(amount.toString());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		InvoiceDateValue.setValue(contractInvoice.getCreateDate());
		CurrencyValue.setValue(contractInvoice.getCurrency());
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}
		calculateAmount();
		
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Invoice", contractInvoice.getId()));

	}


	/*
	 * public List<ContractInvoiceDetail> getInvoiceDetailList() { return
	 * InvoiceDetailList; }
	 * 
	 * public void setInvoiceDetailList(List<ContractInvoiceDetail>
	 * invoiceDetailList) { InvoiceDetailList = invoiceDetailList; }
	 */
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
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
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				contractInvoiceDetailService.delete(InvoiceDetail);
			}
			table.removeItem(rowId);
			// Double totalAmount = 0.0;
			// for (Iterator ids = table.getItemIds().iterator();
			// ids.hasNext();) {
			// int iid = (Integer) ids.next();
			// com.vaadin.data.Item items = table.getItem(iid);
			// TextField payAmountSelect = (TextField)
			// (items.getItemProperty("payAmount").getValue());
			// totalAmount +=
			// NumberUtils.parseDouble(payAmountSelect.getValue());
			// }
			for (ContractInvoiceDetail InvoiceDetailOld : InvoiceDetailList) {
				if (InvoiceDetailOld.getContractCost().getId() == new Integer(contractCostid.getValue()).intValue()) {
					InvoiceDetailList.remove(InvoiceDetailOld);
					break;
				}
			}
			// AmountValue.setValue(totalAmount.toString());
			table.setPageLength(table.getItemIds().size());
			setCounterParty();
			calculateAmount();
		}
	}

	public void initEditInvoiceData(List<ContractInvoiceDetail> InvoiceDetailList) {
		Set<Integer> existSet = new HashSet<Integer>();
		for (ContractInvoiceDetail invoiceOldDetail : this.InvoiceDetailList) {
			existSet.add(invoiceOldDetail.getId());
		}

		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if (!existSet.contains(invoiceDetail.getId())) {
				Label contractRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
				Contractresource contractresource = invoiceDetail.getContractCost().getContractresource();
				Label resourceRef;
				if (contractresource != null) {
					resourceRef = new Label(invoiceDetail.getContractCost().getContractresource().getResourceRef());
				} else {
					resourceRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
				}
				Label costType = new Label(invoiceDetail.getContractCost().getCostType().getName());
				Label costDetail = new Label(invoiceDetail.getContractCost().getDetail());
				Label counterParty = new Label(invoiceDetail.getContractCost().getCompany().getCompanyCode());
				Label amount = new Label(NumberUtils.doubleToString(invoiceDetail.getContractCost().getAmount()));

				Double bal = invoiceDetail.getContractCost().getAmount() - contractInvoiceDetailService
						.findTotalInvoiceAmountByContractCost(invoiceDetail.getContractCost());
				Label balAmount = new Label(NumberUtils.doubleToString(bal));
				Label currency = new Label(invoiceDetail.getContractCost().getCurrency().getName());
				CurrencyValue.setValue(invoiceDetail.getContractCost().getCurrency());
				Label id = new Label(invoiceDetail.getContractCost().getId().toString());
				TextField payAmount = new TextField();
				Label costId = new Label(invoiceDetail.getContractCost().getId().toString());
				Button remove = new Button("Remove");
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[10];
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
				table.addItem(linesTypical, new Integer(j));
				j++;
			}
		}
		table.setPageLength(table.getItemIds().size());
		this.InvoiceDetailList.addAll(InvoiceDetailList);
		setCounterParty();
	}

	@Override
	public void initLinkInvoiceData(List<ContractInvoiceOffset> offsetss) {

		Set<Integer> existSet = new HashSet<Integer>();
		for (ContractInvoiceOffset invoiceOldOffset : this.InvoiceOffsetList) {
			existSet.add(invoiceOldOffset.getId());
		}

		for (ContractInvoiceOffset invoiceOffset : offsetss) {
			if (!existSet.contains(invoiceOffset.getId())) {
				InvoiceOffsetList.add(invoiceOffset);
			}
		}

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);
		linkInvoiceTable.setPageLength(linkInvoiceContainer.size());
		setCounterParty();
		calculateAmount();

	}

	// 控制当前发票的交易单位
	private void setCounterParty() {
		boolean enabled = InvoiceDetailList.size() > 0 || InvoiceOffsetList.size() > 0;
		CounterpartyValue.setEnabled(!enabled);

		Company company = null;
		if (InvoiceDetailList.size() != 0) {
			ContractInvoiceDetail detail = InvoiceDetailList.get(0);
			company = detail.getContractCost().getCompany();
		} else {
			if (InvoiceOffsetList.size() != 0) {
				ContractInvoiceOffset offset = InvoiceOffsetList.get(0);
				company = offset.getLinkContractInvoice().getCounterpartyId();
			}
		}
		CounterpartyValue.setValue(company);
	}

	private void calculateAmount() {
		DecimalFormat df = new DecimalFormat("##,###.##");
		Double amount = 0.0;
		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int id = (Integer) ids.next();
			com.vaadin.data.Item item = table.getItem(id);
			TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
			amount += NumberUtils.parseDouble(payAmountSelect.getValue());
		}
		for (ContractInvoiceOffset offset : InvoiceOffsetList) {
			ContractInvoice invoice = offset.getLinkContractInvoice();
			if (invoice.getAmount() != null) {
				amount = amount - invoice.getAmount();
			}
		}
		AmountValue.setValue(df.format(amount));
	}
	
	private VerticalLayout buildFileTable(){
		VerticalLayout fileLayout=new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		upLoadTable=new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		upLoadTable.setPageLength(3);
		upLoadTable.setWidth("100%");
		
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		upLoadTable.setContainerDataSource(contractEventFileContainer);
		upLoadTable.setColumnHeader("fileName",StringConstants.FILE_NAME);
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);		
		upLoadTable.setColumnHeader("action",StringConstants.ACTION);
		
		upLoadTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if(contractEventFile.getUpLoadUser()==null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		upLoadTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {			
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if(contractEventFile.getUploadTime()==null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				operationLayout.addComponents(downloadButton);
				return operationLayout;
			}
		});
		upLoadTable.setVisibleColumns("fileName","upLoadUser", "uploadTime", "action");
		fileLayout.addComponents(name, upLoadTable);
		
		return fileLayout;		
	}	


}
