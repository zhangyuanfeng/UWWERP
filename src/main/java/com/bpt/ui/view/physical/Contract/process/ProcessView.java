package com.bpt.ui.view.physical.Contract.process;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Port;
import com.bpt.entity.Ship;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.LCResourceService;
import com.bpt.util.ERPPanel;
import com.constant.ItemConstants;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ProcessView extends CustomComponent {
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
	@Autowired
	private LCResourceService lCResourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	// 表格的单元格数
	private int columns = 60;
	// 所在的行数
	private int contractRow = 0;
	private int lcRow = 1;
	private int vesselRow = 2;
	private int resourceRow = 3;
	private int ladingBillRow = 4;
	private int costRow = 5;
	private int invoiceRow = 6;
	private int paymentRow = 7;
	// 合同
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
		initData(this.contract);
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
		mainLayout.addStyleName("erp-box-block erp-gridLayout v-scrollable erp-componentAutoHeight");
		mainLayout.setSizeFull();
		setCompositionRoot(mainLayout);

		// 自定义容器
		panel = new ERPPanel();
		mainLayout.addComponent(panel);
		panel.setHeader("Contract Process");

	}

	private GridLayout buildData() {
		GridLayout gridLayout = new GridLayout(columns, 8);
		gridLayout.setSpacing(true);

		// 合同
		int contractSize = columns / 1;
		NodeCard contractNodeCard = buildContractNodeCard(contract);
		gridLayout.addComponent(contractNodeCard, 0, contractRow, contractSize - 1, contractRow);

		// LC
		List<Letterofcredit> lcs = new ArrayList<>();
		lcs.addAll(lCResourceService.findLCByContract(contract));
		if (lcs.size() > 0) {
			int lcSize = columns / lcs.size();
			for (int a = 0; a < lcs.size(); a++) {
				Letterofcredit lc = lcs.get(a);
				NodeCard lcNodeCard = buildLCNodeCard(lc);
				gridLayout.addComponent(lcNodeCard, a * lcSize, lcRow, (a + 1) * lcSize - 1, lcRow);
			}
		}

		List<Contractresource> resources = new ArrayList<>();
		resources.addAll(contractresourceService.findByContract(contract));

		// Vessel
		if (resources.size() > 0) {

			Item loadingQuantityType = new Item();
			loadingQuantityType.setId(ItemConstants.LOADING_QUANTITY);

			Item vesselNominaTionType = new Item();
			vesselNominaTionType.setId(ItemConstants.ITEM_VESSEL_NOMINATION);

			// 现获取所有提单事件
			List<ContractShipmentEvent> events = new ArrayList<>();
			for (Contractresource resource : resources) {
				events.addAll(
						contractShipmentEventService.findByContractresourceAndEventId(resource, loadingQuantityType));
			}

			if (events.size() > 0) {
				int eventSize = columns / events.size();
				for (int b = 0; b < events.size(); b++) {
					// 一个提单事件
					ContractShipmentEvent event = events.get(b);
					// 获取提单事件中资源的报船事件
					List<ContractShipmentEvent> vesselEvents = contractShipmentEventService
							.findByContractresourceAndEventId(event.getContractresource(), vesselNominaTionType);
					ContractShipmentEvent vesselEvent = vesselEvents.get(0);
					Ship ship = null;
					if (vesselEvent != null)
						ship = vesselEvent.getVessel();
					Port loadingPort = event.getLoadingPort();
					Port dischargePort = null;
					// 获取提单事件中资源的提单
					List<BLResourceMapping> bLResourceMappings = bLResourceMappingService
							.findByContractResource(event.getContractresource());
					if (bLResourceMappings.size() > 0) {
						dischargePort = bLResourceMappings.get(0).getBl().getDischargePort();
					}

					NodeCard vesselNodeCard = buildVesselNodeCard(ship, loadingPort, dischargePort);
					gridLayout.addComponent(vesselNodeCard, b * eventSize, vesselRow, (b + 1) * eventSize - 1,
							vesselRow);
				}
			}
		}

		// 资源
		if (resources.size() > 0) {
			int resourceSize = columns / resources.size();
			for (int i = 0; i < resources.size(); i++) {
				Contractresource resource = resources.get(i);
				NodeCard resourceNodeCard = buildResourceNodeCard(resource);
				gridLayout.addComponent(resourceNodeCard, i * resourceSize, resourceRow, (i + 1) * resourceSize - 1,
						resourceRow);

				// 提单
				List<Ladingbill> ladingBills = new ArrayList<>();

				ladingBills.addAll(bLResourceMappingService.findBLByResource(resource));
				// 这里添加一个空提单为了在它下面放置跟提单无关的费用
				// ladingBills.add(new Ladingbill());
				if (ladingBills.size() > 0) {
					int ladingBillSize = resourceSize / ladingBills.size();
					for (int j = 0; j < ladingBills.size(); j++) {
						Ladingbill ladingBill = ladingBills.get(j);
						NodeCard ladingBillNodeCard = buildLadingBillNodeCard(ladingBill);
						gridLayout.addComponent(ladingBillNodeCard, (i * resourceSize) + (j * ladingBillSize),
								ladingBillRow, (i * resourceSize) + (j + 1) * ladingBillSize - 1, ladingBillRow);

						//
						List<ContractCost> costs = new ArrayList<>();
						costs.addAll(contractCostService.findByBl(ladingBill));
						// if (ladingBill.getId() != null) {
						// costs.addAll(contractCostService.findByBl(ladingBill));
						// } else {
						// costs.addAll(contractCostService.findByContractresourceAndBl(resource,
						// null));
						// }
						if (costs.size() > 0) {
							int costSize = ladingBillSize / costs.size();
							for (int x = 0; x < costs.size(); x++) {
								ContractCost cost = costs.get(x);
								NodeCard costNodeCard = buildCostNodeCard(cost);
								gridLayout.addComponent(costNodeCard,
										(i * resourceSize) + (j * ladingBillSize) + (x * costSize), costRow,
										(i * resourceSize) + (j * ladingBillSize) + (x + 1) * costSize - 1, costRow);

								// 发票
								List<ContractInvoice> invoices = new ArrayList<>();
								invoices.addAll(contractInvoiceDetailService.findContractInvoiceByContractCost(cost));
								if (invoices.size() > 0) {
									int invoiceSize = costSize / invoices.size();
									for (int y = 0; y < invoices.size(); y++) {
										ContractInvoice invoice = invoices.get(y);
										NodeCard invoiceNodeCard = buildInvoiceNodeCard(invoice);
										gridLayout.addComponent(invoiceNodeCard,
												(i * resourceSize) + (j * ladingBillSize) + (x * costSize)
														+ (y * invoiceSize),
												invoiceRow, (i * resourceSize) + (j * ladingBillSize) + (x * costSize)
														+ (y + 1) * invoiceSize - 1,
												invoiceRow);

										// 付款
										List<ContractPayment> payments = new ArrayList<>();
										payments.addAll(
												contractPaymentDetailService.findContractPaymentByInvoice(invoice));
										if (payments.size() > 0) {
											int paymentSize = invoiceSize / payments.size();
											for (int z = 0; z < payments.size(); z++) {
												ContractPayment payment = payments.get(z);
												NodeCard paymentNodeCard = buildPaymentNodeCard(payment);
												gridLayout.addComponent(paymentNodeCard,
														(i * resourceSize) + (j * ladingBillSize) + (x * costSize)
																+ (y * invoiceSize) + (z * paymentSize),
														paymentRow,
														(i * resourceSize) + (j * ladingBillSize) + (x * costSize)
																+ (y * invoiceSize) + (z + 1) * paymentSize - 1,
														paymentRow);
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}

		return gridLayout;
	}

	private GridLayout buidlTitle() {
		GridLayout gridLayout = new GridLayout(1, 8);
		gridLayout.setSpacing(true);

		String[] titles = { "Contract", "LC", "Vessel", "Resource", "Lading", "Cost", "Invoice", "Payment" };

		for (String title : titles) {
			TitleCard titleCard = new TitleCard(title);
			gridLayout.addComponent(titleCard);
			gridLayout.setComponentAlignment(titleCard, Alignment.MIDDLE_CENTER);
		}

		return gridLayout;
	}

	// 创建合同进程
	private VerticalLayout buildProcess(Contract contract) {
		VerticalLayout verticalLayout = new VerticalLayout();

		HorizontalLayout horizontalLayout = new HorizontalLayout();
		horizontalLayout.setWidth("100%");
		verticalLayout.addComponent(horizontalLayout);

		GridLayout titleLayout = buidlTitle();
		horizontalLayout.addComponent(titleLayout);

		GridLayout dataLayout = buildData();
		dataLayout.setWidth("100%");
		horizontalLayout.addComponent(dataLayout);
		horizontalLayout.setExpandRatio(dataLayout, 1.0f);

		titleLayout.setHeight(String.valueOf(dataLayout.getHeight()));

		return verticalLayout;
	}

	private NodeCard buildVesselNodeCard(Ship ship, Port loadingPort, Port dischargePort) {
		String vesselName = "";
		if (ship != null)
			vesselName = ship.getName();
		String loadingPortName = loadingPort.getName();
		String dischargePortName = "";
		if (dischargePort != null)
			dischargePortName = dischargePort.getName();
		return new NodeCard(true, vesselName, loadingPortName, dischargePortName);
	}

	private NodeCard buildLCNodeCard(Letterofcredit lc) {
		String lcRef = lc.getLcReference();
		String amount = lc.getLcAmount().toString();
		String tolerance = "-" + lc.getNegativeTolerance().toString() + "%/+" + lc.getPositiveTolerance() + "%";
		return new NodeCard(true, lcRef, amount, tolerance);
	}

	private NodeCard buildPaymentNodeCard(ContractPayment payment) {
		String paymentRef = payment.getPaymentRef();
		String role = payment.getPayRole().getName();
		String status = payment.getPaymentStatus().getName();
		return new NodeCard(true, paymentRef, role, status);
	}

	private NodeCard buildInvoiceNodeCard(ContractInvoice invoice) {
		String invoiceRef = invoice.getInvoiceRef();
		String type = invoice.getInvoiceType().getName();
		String status = invoice.getInvoiceStatusId().getName();
		return new NodeCard(true, invoiceRef, type, status);
	}

	private NodeCard buildCostNodeCard(ContractCost cost) {
		String type = cost.getCostType().getName();
		String amount = cost.getAmount().toString();
		String status = cost.getStatus().getName();
		return new NodeCard(true, type, amount, status);
	}

	private NodeCard buildLadingBillNodeCard(Ladingbill ladingbill) {
		String ladingBillRef = ladingbill.getBlRef();
		String quantity = "";
		if (ladingbill.getWeight() != null)
			quantity = ladingbill.getWeight().toString();
		if (ladingBillRef == null)
			return new NodeCard(false, ladingBillRef, quantity);
		return new NodeCard(true, ladingBillRef, quantity);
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
		return new NodeCard(true, resourceRef, quantity, laycanName.toString());
	}

	private NodeCard buildContractNodeCard(Contract contract) {
		String contractRef = contract.getContractId();
		String roleName = contract.getRoleId().getName();
		String statusName = contract.getStatusId().getStatusName();
		return new NodeCard(true, contractRef, roleName, statusName);
	}
}
