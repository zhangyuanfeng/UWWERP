package com.bpt.ui.view.physical.Contract.Invoice;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.util.KeyDecodeUtil;
import com.bpt.util.StringUtils;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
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

	public AddContractInvoiceDetailWindow(@Autowired ApplicationContext context, InvoiceSelect invoiceSelect) {
		super(); // Set window caption
		center();
		this.invoiceSelect = invoiceSelect;
		contractCostService = context.getBean(ContractCostService.class);

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);

		InvoiceDetailList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);

		Label contractRef = new Label("Contract Ref");
		contractRef.setWidth("200px");
		contractRefValue = new TextField();
		Button search = new Button("Search");
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(contractRefValue);
		serachLayout.addComponent(search);

		search.addClickListener(e -> {
			contractCostList = contractCostService.findByContractContractId(contractRefValue.getValue());
			initData();
		});

		table = new Table();

		table.setColumnHeader("select", " ");
		table.setColumnHeader("id", "id");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterParty", "Counter Party");
		table.setColumnHeader("costDetail", "Cost Detail");
		table.setColumnHeader("amount", "Total Amount");
		table.setColumnHeader("balAmount", "Bal. Amount");
		table.setColumnHeader("currency", "Currency");

		table.addContainerProperty("select", CheckBox.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("id", Label.class, null);

		table.setVisibleColumns("select", "id", "costType", "counterParty", "costDetail", "amount", "balAmount",
				"currency");
		mainLayout.addComponent(table);
		// 提交
		submit = new Button("Submit");
		submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			InvoiceDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				Label contractCostid = (Label) (item.getItemProperty("id").getValue());
				ContractCost contractCost = contractCostService
						.findById(new Integer(contractCostid.getValue()).intValue());
				if (select.getValue() == true) {
					ContractInvoiceDetail InvoiceDetail = new ContractInvoiceDetail();
					InvoiceDetail.setContractCost(contractCost);
					InvoiceDetail.setCurrency(contractCost.getCurrency());
					InvoiceDetailList.add(InvoiceDetail);
				}
			}

//			ContractDetail view = (ContractDetail) UI.getCurrent().getNavigator().getCurrentView();
//			view.getContractInvoiceView().getAddContractInvoiceWindow().initEditInvoiceData(InvoiceDetailList);
			
			invoiceSelect.initEditInvoiceData(InvoiceDetailList);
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
		for (ContractCost contractCost : contractCostList) {
			CheckBox select = new CheckBox();
			for (ContractInvoiceDetail selectinvoice : selectInvoiceDetailList) {
				if (selectinvoice.getContractCost().getId() == contractCost.getId()) {
					select.setValue(true);
					select.setEnabled(false);
				}
			}

			Label costType = new Label(contractCost.getCostType().getName());
			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label(contractCost.getCompany().getCompanyCode());
			Label amount = new Label(contractCost.getAmount().toString());

			Double bal = contractCost.getAmount()
					- contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost);
			Label balAmount = new Label(bal.toString());
			Label currency = new Label(contractCost.getCurrency().getName());
			Label id = new Label(contractCost.getId().toString());

			Object[] linesTypical = new Object[8];
			linesTypical[0] = select;
			linesTypical[1] = id;
			linesTypical[2] = costType;
			linesTypical[4] = costDetail;
			linesTypical[3] = counterParty;
			linesTypical[5] = amount;
			linesTypical[6] = balAmount;
			linesTypical[7] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());
	}

	public void initData(Contract contract, List<ContractInvoiceDetail> selectInvoiceDetailList) {
		contractCostList = contractCostService.findByContract(contract);
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());
		initData();
	}

	public void initData(List<ContractInvoiceDetail> selectInvoiceDetailList) {
		contractCostList = new ArrayList<ContractCost>();
		this.selectInvoiceDetailList = selectInvoiceDetailList;
		initData();
	}
}
