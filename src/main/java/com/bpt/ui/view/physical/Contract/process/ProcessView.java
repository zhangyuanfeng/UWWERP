package com.bpt.ui.view.physical.Contract.process;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Ladingbill;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractresourceService;
import com.bpt.util.ERPPanel;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ProcessView extends CustomComponent {
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private BLResourceMappingService bLResourceMappingService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;

	private Contract contract;

	private ERPPanel panel;

	public void initData(Contract contract) {
		this.contract = contract;
		//
		panel.removeBodyContent();
		VerticalLayout processLayout = buildProcess(contract);
		panel.addBodyContent(processLayout);
	}

	public void refresh() {

	}

	@PostConstruct
	private void init() {
		initUI();
	}

	private void initUI() {
		setCaption("Process");
		setSizeFull();

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block erp-p-15");
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		panel.setSizeFull();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Process");

	}

	private VerticalLayout buildProcess(Contract contract) {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		int columns = 20;

		GridLayout gridLayout = new GridLayout(columns, 6);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		mainLayout.addComponent(gridLayout);

		// 合同
		int contractSize = columns / 1;
		NodeCard contractNodeCard = buildContractNodeCard(contract);
		gridLayout.addComponent(contractNodeCard, 0, 0, contractSize - 1, 0);

		// 资源
		List<Contractresource> resources = new ArrayList<>();
		resources.addAll(contractresourceService.findByContract(contract));
		int resourceSize = columns / resources.size();

		for (int i = 0; i < resources.size(); i++) {
			Contractresource resource = resources.get(i);
			NodeCard resourceNodeCard = buildResourceNodeCard(resource);
			gridLayout.addComponent(resourceNodeCard, i * resourceSize, 1, (i + 1) * resourceSize - 1, 1);

			// 提单
			List<Ladingbill> ladingBills = new ArrayList<>();

			ladingBills.addAll(bLResourceMappingService.findBLByResource(resource));
			// 这里添加一个空提单为了在它下面放置跟提单无关的费用
			ladingBills.add(new Ladingbill());

			int ladingBillSize = resourceSize / ladingBills.size();
			for (int j = 0; j < ladingBills.size(); j++) {
				Ladingbill ladingBill = ladingBills.get(j);
				NodeCard ladingBillNodeCard = buildLadingBillNodeCard(ladingBill);
				gridLayout.addComponent(ladingBillNodeCard, (i * resourceSize) + (j * ladingBillSize), 2,
						(i * resourceSize) + (j + 1) * ladingBillSize - 1, 2);

				//
				List<ContractCost> costs = new ArrayList<>();
				if (ladingBill.getId() != null) {
					costs.addAll(contractCostService.findByBl(ladingBill));
				} else {
					costs.addAll(contractCostService.findByContractresourceAndBl(resource, null));
				}
				if (costs.size() > 0) {
					int costSize = ladingBillSize / costs.size();
					for (int x = 0; x < costs.size(); x++) {
						ContractCost cost = costs.get(x);
						NodeCard costNodeCard = buildCostNodeCard(cost);
						gridLayout.addComponent(costNodeCard,
								(i * resourceSize) + (j * ladingBillSize) + (x * costSize), 3,
								(i * resourceSize) + (j * ladingBillSize) + (x + 1) * costSize - 1, 3);

						// 发票
						List<ContractInvoice> invoices = new ArrayList<>();
						invoices.addAll(contractInvoiceDetailService.findContractInvoiceByContractCost(cost));
						if (invoices.size() > 0) {
							int invoiceSize = costSize / invoices.size();
							for (int y = 0; y < invoices.size(); y++) {
								ContractInvoice invoice = invoices.get(y);
								NodeCard invoiceNodeCard = buildInvoiceNodeCard(invoice);
								gridLayout.addComponent(invoiceNodeCard,
										(i * resourceSize) + (j * ladingBillSize) + (x * costSize) + (y * invoiceSize),
										4, (i * resourceSize) + (j * ladingBillSize) + (x * costSize)
												+ (y + 1) * invoiceSize - 1,
										4);

								// 付款
								List<ContractPayment> payments = new ArrayList<>();
								payments.addAll(contractPaymentDetailService.findContractPaymentByInvoice(invoice));
								if (payments.size() > 0) {
									int paymentSize = invoiceSize / payments.size();
									for (int z = 0; z < payments.size(); z++) {
										ContractPayment payment = payments.get(z);
										NodeCard paymentNodeCard = buildPaymentNodeCard(payment);
										gridLayout.addComponent(paymentNodeCard,
												(i * resourceSize) + (j * ladingBillSize) + (x * costSize)
														+ (y * invoiceSize) + (z * paymentSize),
												4, (i * resourceSize) + (j * ladingBillSize) + (x * costSize)
														+ (y * invoiceSize) + (z + 1) * paymentSize - 1,
												4);
									}
								}
							}
						}
					}
				}
			}

		}

		return mainLayout;
	}

	private NodeCard buildPaymentNodeCard(ContractPayment payment) {
		// TODO Auto-generated method stub
		return new NodeCard();
	}

	private NodeCard buildInvoiceNodeCard(ContractInvoice invoice) {
		
		return new NodeCard();
	}

	private NodeCard buildCostNodeCard(ContractCost cost) {
		String type = cost.getCostType().getName();
		String amount = cost.getAmount().toString();
		String status = cost.getStatus().getName();
		return new NodeCard(type, amount, status);
	}

	private NodeCard buildLadingBillNodeCard(Ladingbill ladingbill) {
		String ladingBillRef = ladingbill.getBlRef();
		String quantity = "";
		if (ladingbill.getWeight() != null)
			quantity = ladingbill.getWeight().toString();
		return new NodeCard(ladingBillRef, quantity);
	}

	private NodeCard buildResourceNodeCard(Contractresource resource) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String resourceRef = resource.getResourceRef();
		String quantity = resource.getQuantity().toString();
		StringBuffer laycanName = new StringBuffer();
		if (resource.getLaycanStartDate() != null) {
			laycanName.append(format.format(resource.getLaycanStartDate()));
		} else {
			laycanName.append("Form");
		}
		laycanName.append("-");
		if (resource.getLaycanEndDate() != null) {
			laycanName.append(format.format(resource.getLaycanEndDate()));
		} else {
			laycanName.append("TO");
		}
		return new NodeCard(resourceRef, quantity, laycanName.toString());
	}

	private NodeCard buildContractNodeCard(Contract contract) {
		String contractRef = contract.getContractId();
		String roleName = contract.getRoleId().getName();
		String statusName = contract.getStatusId().getStatusName();
		return new NodeCard(contractRef, roleName, statusName);
	}

}
