package com.bpt.ui.view.physical.Contract.Invoice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddContractInvoiceOffsetWindow extends Window {
	private Button submit;
	private ComboBox companyComboBox;
	private BeanItemContainer<Company> companyContainer;
	private TextField contractRefValue;
	private Button search;
	private BeanItemContainer<ContractInvoice> invoiceContainer;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractInvoiceService contractInvoiceService;
	@Autowired
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	private Contract contract;
	private List<ContractInvoiceOffset> selectInvoiceOffsetList;
	private Table invoiceTable;
	private Map<Integer, ContractInvoice> tempMap = new HashMap<>();
	private LinkInvoiceSelect linkInvoiceSelect;
	private Company counterparty;
	private ContractInvoice contractInvoice;

	public AddContractInvoiceOffsetWindow(LinkInvoiceSelect linkInvoiceSelect) {
		this.linkInvoiceSelect = linkInvoiceSelect;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	public void initData(ContractInvoice contractInvoice, Company counterparty, Contract contract,
			List<ContractInvoiceOffset> selectInvoiceOffsetList) {
		this.contractInvoice = contractInvoice;
		this.contract = contract;
		this.counterparty = counterparty;
		this.selectInvoiceOffsetList = selectInvoiceOffsetList;
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());
		if (counterparty != null) {
			//			companyComboBox.setEnabled(false);
			companyComboBox.setValue(counterparty);
		}

	}

	private void initData() {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyService.findActiveAll());
	}

	private void initEvent() {
		search.addClickListener(e -> {
			invoiceContainer.removeAllItems();

			String companyCode = "";
			if (companyComboBox.getValue() != null)
				companyCode = ((Company) companyComboBox.getValue()).getCompanyCode();
			String contractId = contractRefValue.getValue();
			// System.out.println(companyCode + "/" + contractId);
			List<ContractInvoice> contractInvoices = contractInvoiceService
					.findByInvoiceByCompanyAndContract(companyCode, contractId);

			for (ContractInvoice contractInvo : contractInvoices) {
				// 自己不再关联自己
				if (contractInvo.getId().equals(this.contractInvoice.getId()))
					continue;
				// Offset发票只能选择相同Payment_Role的发票Offset
				if(contractInvoice!=null && ( contractInvoice.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Approved.getId()
						||  contractInvoice.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Completed.getId()
						||	contractInvoice.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Received.getId()
						||	contractInvoice.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Confirmed.getId()
						||	contractInvoice.getInvoiceStatusId().getId() == ItemEnum.getInstance().INV_STATUS_Sent.getId()
						)){
					invoiceContainer.addItem(contractInvo);
				}
			}
		});
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			try {
				int count = 0;
				String companyName = "";
				int line = 1;
				for (ContractInvoice invoice : invoiceContainer.getItemIds()) {
					Company counterParty = invoice.getCounterpartyId();

					if (tempMap.containsKey(invoice.getId())) {
						if (count == 0) {
							if (counterParty != null)
								companyName = counterParty.getCompanyCode();
						} else {
							String tmp = "";
							if (counterParty != null)
								tmp = counterParty.getCompanyCode();

							if (!StringUtils.equals(companyName, tmp)) {
								submit.setEnabled(true);
								NotificationUtil.show("Please select the same Company, error in line " + line + ".");
								return ;
							}
						}

						count ++;
					}

					line ++;
				}

				if (!StringUtils.isTrimEmpty(companyName) && counterparty != null && counterparty.getId() != null
						&& !StringUtils.equals(companyName, counterparty.getCompanyCode())) {
					submit.setEnabled(true);
					NotificationUtil.show("The selected company is not the same as the invoice Counterparty.");
					return ;
				}

				List<ContractInvoiceOffset> contractInvoiceOffsets = new ArrayList<>();

				Set<ContractInvoice> existSet = new HashSet<ContractInvoice>();
				for (ContractInvoiceOffset selectInvoiceOffset : this.selectInvoiceOffsetList) {
					existSet.add(selectInvoiceOffset.getLinkContractInvoice());
				}

				Set<Entry<Integer, ContractInvoice>> entrys = tempMap.entrySet();
				for (Entry<Integer, ContractInvoice> entry : entrys) {
					count ++;
					if(!existSet.contains(entry.getValue())){
						ContractInvoiceOffset contractInvoiceOffset = new ContractInvoiceOffset();
						contractInvoiceOffset.setLinkContractInvoice(entry.getValue());
						contractInvoiceOffset.setAmount(entry.getValue().getAmount());
						contractInvoiceOffsets.add(contractInvoiceOffset);
					}
				}

				linkInvoiceSelect.initLinkInvoiceData(contractInvoiceOffsets);
			} catch (Exception se) {
				se.printStackTrace();
				NotificationUtil.show("Something is wrong!");
			} finally {
				submit.setEnabled(true);
			}

			close();
		});
	}

	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = buildOperation();
		mainLayout.addComponent(serachLayout);

		Table table = buildTable();
		mainLayout.addComponent(table);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		//submit.setWidth("100px");
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setCaption(StringConstants.Add_Offset_Invoice);
		center();
		setModal(true);
		setContent(mainLayout);
	}

	private Table buildTable() {
		invoiceTable = new Table();
		invoiceTable.addStyleName("erp-table erp-table-striped");
		invoiceTable.setWidth("100%");
		invoiceTable.setPageLength(3);

		invoiceContainer = new BeanItemContainer<ContractInvoice>(ContractInvoice.class);
		invoiceTable.setContainerDataSource(invoiceContainer);

		invoiceTable.setColumnHeader("select", "");
		invoiceTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		invoiceTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		invoiceTable.setColumnHeader("status",  StringConstants.STATUS);
		invoiceTable.setColumnHeader("amount",  StringConstants.AMOUNT);
		invoiceTable.setColumnHeader("currency",  StringConstants.Currency);
		invoiceTable.setColumnHeader("detail",  StringConstants.Detail);

		invoiceTable.addGeneratedColumn("select", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = (ContractInvoice) itemId;

				CheckBox checkBox = new CheckBox();
				checkBox.addStyleName("erp-checkbox");
				for (ContractInvoiceOffset contractInvoiceOffset : selectInvoiceOffsetList) {
					// 如果已经选择了，则不能再选择了
					if (contractInvoiceOffset.getLinkContractInvoice().getId().equals(contractInvoice.getId())) {
						checkBox.setValue(true);
						checkBox.setEnabled(false);
					}
				}

				// 先处理默认值，再添加值改变事件
				checkBox.addValueChangeListener(new ValueChangeListener() {

					@Override
					public void valueChange(ValueChangeEvent event) {
						if (checkBox.getValue()) {
							tempMap.put(contractInvoice.getId(), contractInvoice);
						} else {
							tempMap.remove(contractInvoice.getId());
						}
					}
				});
				return checkBox;
			}
		});
		invoiceTable.addGeneratedColumn("counterParty", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = (ContractInvoice) itemId;
				if (contractInvoice.getCounterpartyId() == null)
					return null;
				return new Label(contractInvoice.getCounterpartyId().getCompanyCode());
			}
		});
		invoiceTable.addGeneratedColumn("status", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = (ContractInvoice) itemId;
				if (contractInvoice.getInvoiceStatusId() == null)
					return null;
				return new Label(contractInvoice.getInvoiceStatusId().getName());
			}
		});

		invoiceTable.addGeneratedColumn("currency", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = (ContractInvoice) itemId;
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(contractInvoice.getCurrency().getName());
			}
		});

		invoiceTable.setVisibleColumns("select", "invoiceRef", "counterParty", "status", "amount","currency",
				"detail");
		return invoiceTable;
	}

	// 搜索部分
	private HorizontalLayout buildOperation() {
		HorizontalLayout mainLayout = new HorizontalLayout();

		// 公司
		Label company = new Label(StringConstants.DEPARTMENT_COMPANY);
		mainLayout.addComponent(company);
		mainLayout.setComponentAlignment(company, Alignment.MIDDLE_RIGHT);

		companyComboBox = new ComboBox();
		companyComboBox.setWidth("200px");
		mainLayout.addComponent(companyComboBox);

		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyCode");

		Label space1 = new Label("");
		space1.setWidth("20px");
		mainLayout.addComponent(space1);

		// 合同编号
		Label contractRef = new Label(StringConstants.CONTRACT_REFERENCE);
		mainLayout.addComponent(contractRef);

		contractRefValue = new TextField();
		mainLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(contractRefValue);

		Label space2 = new Label("");
		space2.setWidth("20px");
		mainLayout.addComponent(space2);

		// 搜索按钮
		search = new Button(StringConstants.Search);
		search.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(search);

		return mainLayout;
	}
}
