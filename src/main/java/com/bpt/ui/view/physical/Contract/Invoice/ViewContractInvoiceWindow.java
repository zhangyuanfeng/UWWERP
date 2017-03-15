package com.bpt.ui.view.physical.Contract.Invoice;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.Count;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceTemplate;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ItemService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Table.ColumnGenerator;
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
public class ViewContractInvoiceWindow extends Window {

	private Label InvoiceRefValue;
	private Label CounterpartyValue;
	private Label InvoiceTypeValue;
	private Label AmountValue;
	private Label currencyItem;
	private Label CurrencyValue;
	private Label StatusValue;
	private Label InvoiceDateValue;
	private Label detailValue;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;

	private ContractCostService contractCostService;

	private ApplicationContext context;

	private Label ResourceRef;

	private Contract contract;

	private ContractInvoice contractInvoice;

	private BeanItemContainer<ContractInvoiceDetail> contractInvoiceContainer;
	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;

	private int j;

	private InvoiceRefresh invoiceRefresh;
	
	public ViewContractInvoiceWindow(@Autowired ApplicationContext context, InvoiceRefresh invoiceRefresh) {
		super(); // Set window caption
		center();
		this.invoiceRefresh = invoiceRefresh;

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		contractCostService = context.getBean(ContractCostService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		//mainLayout.setMargin(true);
		
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 4);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label("Invoice Ref");
		InvoiceRef.addStyleName("erp-control-label");
		InvoiceRefValue = new Label();
		InvoiceRefValue.addStyleName("erp-form-control");

		Label CounterParty = new Label("Counter Party");
		CounterParty.addStyleName("erp-control-label");
		CounterpartyValue = new Label();
		CounterpartyValue.addStyleName("erp-form-control");

		Label InvoiceType = new Label("Invoice Type");
		InvoiceType.addStyleName("erp-control-label");
		InvoiceTypeValue = new Label();
		InvoiceTypeValue.addStyleName("erp-form-control");

		Label Amount = new Label("Amount");
		Amount.addStyleName("erp-control-label");
		AmountValue = new Label();
		AmountValue.addStyleName("erp-form-control");

		Label Currency = new Label("Currency");
		Currency.addStyleName("erp-control-label");
		CurrencyValue = new Label();

		Label Status = new Label("Status");
		Status.addStyleName("erp-control-label");
		StatusValue = new Label();
		StatusValue.addStyleName("erp-form-control");

		Label InvoiceDate = new Label("Invoice Date");
		InvoiceDate.addStyleName("erp-control-label");
		InvoiceDateValue = new Label();
		InvoiceDateValue.addStyleName("erp-form-control");

		Label detail = new Label("Detail");
		detail.addStyleName("erp-control-label");
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");
		
		gridLayout.addComponent(InvoiceRef, 0, 0);
		gridLayout.addComponent(InvoiceRefValue, 1, 0);
		gridLayout.addComponent(CounterParty, 2, 0);
		gridLayout.addComponent(CounterpartyValue, 3, 0);
		gridLayout.addComponent(InvoiceType, 4, 0);
		gridLayout.addComponent(InvoiceTypeValue, 5, 0);
		gridLayout.addComponent(Amount, 0, 1);
		gridLayout.addComponent(AmountValue, 1, 1);
		gridLayout.addComponent(Currency, 2, 1);
		gridLayout.addComponent(CurrencyValue, 3, 1);
		gridLayout.addComponent(Status, 4, 1);
		gridLayout.addComponent(StatusValue, 5, 1);
		gridLayout.addComponent(InvoiceDate, 0, 2);
		gridLayout.addComponent(InvoiceDateValue, 1, 2);
		gridLayout.addComponent(detail, 2, 2);
		gridLayout.addComponent(detailValue, 3, 2, 5, 2);

		Label costDetail = new Label("Cost Detail:");
		gridLayout.addComponent(costDetail, 0, 3);

		mainLayout.addComponents(gridLayout);

		table = new Table();
        table.addStyleName("erp-table erp-table-striped");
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

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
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

		Label linkVoice = new Label("Link Invoice:");
		linkInvoiceGridLayout.addComponent(linkVoice, 0, 0);

		// 关联发票的表格
		linkInvoiceTable = buildLinkInvoiceTable();
		mainLayout.addComponent(linkInvoiceTable);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		mainLayout.setEnabled(false);
		//Panel panel = new Panel();
		//panel.setContent(mainLayout);
		setContent(mainLayout);
		setModal(true);
		setCaption("Browse");
	}

	private Table buildLinkInvoiceTable() {
		linkInvoiceTable = new Table();
		linkInvoiceTable.addStyleName("erp-table erp-table-striped");
		linkInvoiceTable.setWidth("90%");

		linkInvoiceContainer = new BeanItemContainer<ContractInvoiceOffset>(ContractInvoiceOffset.class);
		linkInvoiceTable.setContainerDataSource(linkInvoiceContainer);
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());

		linkInvoiceTable.setColumnHeader("invoiceRef", "Invoice Ref");
		linkInvoiceTable.setColumnHeader("counterParty", "Counter Party");
		linkInvoiceTable.setColumnHeader("status", "Status");
		linkInvoiceTable.setColumnHeader("amount", "Amount");
		linkInvoiceTable.setColumnHeader("currency", "Currency");
		linkInvoiceTable.setColumnHeader("detail", "Detail");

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
				return new Label(contractInvoice.getAmount().toString());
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


		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "status", "amount", "currency", "detail");
		return linkInvoiceTable;
	}

	public void initEditData(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;

		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);

		j = 1;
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
			Label amount = new Label(invoiceDetail.getContractCost().getAmount().toString());

			Double bal = invoiceDetail.getContractCost().getAmount() - contractInvoiceDetailService
					.findTotalInvoiceAmountByContractCost(invoiceDetail.getContractCost());
			Label balAmount = new Label(bal.toString());
			Label currency = new Label(invoiceDetail.getContractCost().getCurrency().getName());
			Label payAmount = new Label(invoiceDetail.getAmount().toString());
			Label costId = new Label(invoiceDetail.getContractCost().getId().toString());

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

		Double amount = contractInvoice.getAmount();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		// AmountValue.setValue(amount.toString());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		if (contractInvoice.getCreateDate() != null)
			InvoiceDateValue.setValue(sdf.format(contractInvoice.getCreateDate()));
		if (contractInvoice.getCurrency() != null)
			CurrencyValue.setValue(contractInvoice.getCurrency().getName());
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		
		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}
		
		calculateAmount();
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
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
		
		if (company != null)
		CounterpartyValue.setValue(company.getCompanyCode());
	}

	private void calculateAmount() {
		Double amount = 0.0;
		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int id = (Integer) ids.next();
			com.vaadin.data.Item item = table.getItem(id);
			Label payAmountSelect = (Label) (item.getItemProperty("payAmount").getValue());
			amount += NumberUtils.parseDouble(payAmountSelect.getValue());
		}
		for (ContractInvoiceOffset offset : InvoiceOffsetList) {
			ContractInvoice invoice = offset.getLinkContractInvoice();
			if (invoice.getAmount() != null) {
				amount = amount - invoice.getAmount();
			}
		}
		
		AmountValue.setValue(amount.toString());
	}
}
