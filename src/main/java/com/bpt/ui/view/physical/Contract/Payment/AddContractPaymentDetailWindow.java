package com.bpt.ui.view.physical.Contract.Payment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.util.BeanItemContainer;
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
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
public class AddContractPaymentDetailWindow extends Window {

	private Button submit;

	private ContractPaymentService contractPaymentService;

	private ContractPaymentDetailService contractPaymentDetailService;

	private ContractCostService contractCostService;

	private CompanyService companyService;

	private ApplicationContext context;

	private Label ResourceRef;

	private Table table;

	private Contract contract;

	private ComboBox CounterpartyValue;

	private TextField contractRefValue;

	private ContractPayment contractPayment;

	private BeanItemContainer<ContractPaymentDetail> contractCostContainer;

	private List<ContractPaymentDetail> PaymentDetailList;

	private List<ContractPaymentDetail> selectPaymentDetailList;

	private List<ContractCost> contractCostList;
	private PaymentSelect parymentSelect;

	public AddContractPaymentDetailWindow(@Autowired ApplicationContext context, PaymentSelect parymentSelect) {
		super(); // Set window caption
		center();
		this.parymentSelect = parymentSelect;

		companyService = context.getBean(CompanyService.class);

		contractPaymentService = context.getBean(ContractPaymentService.class);

		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);

		contractCostService = context.getBean(ContractCostService.class);

		PaymentDetailList = new Vector();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		HorizontalLayout serachLayout = new HorizontalLayout();
		mainLayout.addComponent(serachLayout);

		Label contractRef = new Label("Contract Ref");
		contractRef.setWidth("200px");
		/**
		 *  by zcx
		 *  根据ComboBox的值改变 搜索同一个CounterParty的待付款
		 */
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		CounterpartyValue.setNullSelectionItemId("");

		contractRefValue = new TextField();
		Button search = new Button("Search");
		serachLayout.addComponent(contractRef);
		serachLayout.setComponentAlignment(contractRef, Alignment.MIDDLE_RIGHT);
		serachLayout.addComponent(CounterpartyValue);
		serachLayout.addComponent(contractRefValue);
		serachLayout.addComponent(search);

		// ComboBox的值改变
		CounterpartyValue.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				if(CounterpartyValue.getValue()!=null && contractRefValue.getValue()==null){
					Company company=(Company) CounterpartyValue.getValue();
					String codeName = company.getCompanyCode();
					contractCostList = contractCostService.findByCompany(codeName);
					System.out.println("有"+contractCostList.size());
				}else{
					Company company=(Company) CounterpartyValue.getValue();
					String codeName = company.getCompanyCode();
					contractCostList = contractCostService.findByCompanyAndContractContractId(codeName, contractRefValue.getValue());
				}
				initData();
			}
		});

		// 点击搜索按钮
		search.addClickListener(e -> {
			contractCostList.clear();
			if(CounterpartyValue.getValue()!=null && !contractRefValue.getValue().equals("")){
				Company company=(Company) CounterpartyValue.getValue();
				String codeName = company.getCompanyCode();
				contractCostList = contractCostService.findByCompanyAndContractContractId(codeName, contractRefValue.getValue());
			}else if(CounterpartyValue.getValue()==null && !contractRefValue.getValue().equals("")){
				Notification.show("Please select counter Party!");
			}else if(CounterpartyValue.getValue()!=null && contractRefValue.getValue().equals("")){
				Company company=(Company) CounterpartyValue.getValue();
				String codeName = company.getCompanyCode();
				contractCostList = contractCostService.findByCompany(codeName);
			}else if(CounterpartyValue.getValue()==null && contractRefValue.getValue().equals("")){
				Notification.show("Please enter a query condition!");
			}
			//contractCostList = contractCostService.findByContractContractId(contractRefValue.getValue());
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
			PaymentDetailList.clear();
			for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
				int iid = (Integer) ids.next();
				com.vaadin.data.Item item = table.getItem(iid);
				CheckBox select = (CheckBox) (item.getItemProperty("select").getValue());
				Label contractCostid = (Label) (item.getItemProperty("id").getValue());
				ContractCost contractCost = contractCostService
						.findById(new Integer(contractCostid.getValue()).intValue());
				if (select.getValue() == true) {
					ContractPaymentDetail PaymentDetail = new ContractPaymentDetail();
					PaymentDetail.setContractCost(contractCost);
					PaymentDetail.setCurrency(contractCost.getCurrency());
					PaymentDetailList.add(PaymentDetail);
				}
			}

			// ContractDetail view = (ContractDetail)
			// UI.getCurrent().getNavigator().getCurrentView();
			// view.getContractPaymentView().getAddContractPaymentWindow().initEditPaymentData(PaymentDetailList);
			parymentSelect.initEditPaymentData(PaymentDetailList);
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
			for (ContractPaymentDetail selectinvoice : selectPaymentDetailList) {
				if (selectinvoice.getContractCost().getId() == contractCost.getId()) {
					// 勾选CheckBox
					select.setValue(true);
					// CheckBox不可用
					select.setEnabled(false);
					//CounterpartyValue.setValue(selectinvoice.getContractCost().getCompany());

				}
			}

			Label costType = new Label(contractCost.getCostType().getName());
			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label(contractCost.getCompany().getCompanyCode());
			Label amount = new Label(contractCost.getAmount().toString());
			//Double bal = contractCost.getAmount() - contractCost.getPayedAmount() - contractCost.getRequestedAmount();
			Label balAmount = new Label(/*bal.toString()*/);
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

	public void initData(Contract contract, List<ContractPaymentDetail> selectPaymentDetailList, Company company) {
		contractCostList = contractCostService.findByContract(contract);
		this.selectPaymentDetailList = selectPaymentDetailList;
		// 给TextField赋值
		if (contract != null)
			contractRefValue.setValue(contract.getContractId());
		CounterpartyValue.setValue(company);
		if(company!=null){
			CounterpartyValue.setEnabled(false);
		}
		initData();
	}

	public void initData(List<ContractPaymentDetail> selectPaymentDetailList) {
		contractCostList = new ArrayList<ContractCost>();
		this.selectPaymentDetailList = selectPaymentDetailList;
		initData();
	}

}
