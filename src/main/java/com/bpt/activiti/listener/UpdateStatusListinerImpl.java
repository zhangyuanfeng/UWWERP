package com.bpt.activiti.listener;

import java.util.Date;
import java.util.List;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.ExecutionListener;
import org.activiti.engine.delegate.TaskListener;
import org.activiti.engine.impl.el.FixedValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BLPool;
import com.bpt.entity.BLTransfer;
import com.bpt.entity.BLTransferMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Loi;
import com.bpt.service.BLPoolService;
import com.bpt.service.BLTransferMappingService;
import com.bpt.service.BLTransferService;
import com.bpt.entity.LongTermContract;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.LCService;
import com.bpt.service.LoiService;
import com.bpt.service.LongTermContractService;
import com.bpt.service.UserService;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Component
@Scope("prototype")
public class UpdateStatusListinerImpl implements TaskListener, ExecutionListener {

	private static final long serialVersionUID = -3323445775884905692L;

	@Autowired
	public ContractCostService contractCostService;

	@Autowired
	public ContractPaymentService contractPaymentService;

	@Autowired
	public ContractInvoiceService contractInvoiceService;

	@Autowired
	public ContractService contractService;

	@Autowired
	public ContractStatusService contractStatusService;

	@Autowired
	public LongTermContractService longTermContractService;

	@Autowired
	public ItemService itemService;

	@Autowired
	public UserService userService;

	@Autowired
	public LCService lcService;

	@Autowired
	public LoiService loiService;

	@Autowired
	public CompanyService companyService;

	@Autowired
	private BLTransferService bLTransferService;

	@Autowired
	private BLPoolService bLPoolService;

	@Autowired
	private BLTransferMappingService bLTransferMappingService;

	private FixedValue statusUpdate;

	private final Logger logger = LoggerFactory.getLogger(UpdateStatusListinerImpl.class);

	// private User getCurrentUser() {
	// return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	// }

	/**
	 * 下面方法不会被调用，注意
	 */
	public void notify(DelegateTask delegateTask) {
		String costId = (String) delegateTask.getVariable("eventId");

		String costType = (String) delegateTask.getVariable("eventType");

		if (costType.equals("Cost") || costType.equals("ComodityCost")) {

			ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));

			if (contractCost != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_COST_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					contractCost.setStatus(status);
					contractCost.setUpdateTime(new Date());
					// contractCost.setUpdateBy(getCurrentUser());
					contractCostService.save(contractCost);
				}
			}
		}

		if (costType.equals("Payment")) {

			ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));

			if (contractPayment != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_PAYMENT_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					contractPayment.setPaymentStatus(status);
					contractPayment.setUpdateTime(new Date());
					contractPayment.setUpdateBy(getCurrentUser());
					contractPaymentService.save(contractPayment);
				}
			}
		}

		if (costType.equals("PaymentCancel")) {
			ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
			if (contractPayment != null) {
				Item status = null;

				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_PAYMENT_STATUS);

				String statusName = statusUpdate.getValue(delegateTask).toString();
				System.out.println("statusName>>" + statusName);
				if (statusName.equals("originalStatus")) {
					String originalStatus = (String) delegateTask.getVariable("originalStatus");
					System.out.println("originalStatus" + originalStatus);
					status = itemService.findByItemGroupAndName(statusGroup, originalStatus);
				} else {
					status = itemService.findByItemGroupAndName(statusGroup, statusName);
				}
				if (status != null) {
					contractPayment.setPaymentStatus(status);
					contractPayment.setUpdateTime(new Date());
					contractPayment.setUpdateBy(getCurrentUser());
					contractPaymentService.save(contractPayment);
				}
			}
		}

		if (costType.equals("Invoice")) {

			ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));

			if (contractInvoice != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_INVOICE_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					contractInvoice.setInvoiceStatusId(status);
					contractInvoice.setUpdateTime(new Date());
					// contractInvoice.setUpdateBy(getCurrentUser());
					contractInvoiceService.save(contractInvoice);
				}
			}
		}

		if (costType.equals("Contract")) {

			Contract contract = contractService.findById(NumberUtils.parseInt(costId));

			if (contract != null) {
				ContractStatus status = contractStatusService
						.findByName(statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					contract.setStatusId(status);
					contract = contractService.save(contract);
					logger.info("Contract:" + contract.getId() + " Status:" + contract.getStatusId().getId());
				}
			}
		}

		if (costType.equals("LongTermContract")) {
			LongTermContract ltContract = longTermContractService.findById(NumberUtils.parseInt(costId));

			if (ltContract != null) {
				ContractStatus status = contractStatusService
						.findByName(statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					ltContract.setStatus(status);
					longTermContractService.save(ltContract);
				}
			}

		}

		if (costType.equals("LC")) {

			Letterofcredit LC = lcService.findById(NumberUtils.parseInt(costId));

			if (LC != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_LC_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					LC.setStatus(status);
					LC.setUpdateTime(new Date());
					// LC.setUpdateBy(getCurrentUser());
					;
					lcService.save(LC);
				}
			}
		}

		if (costType.equals("Company")) {

			Company company = companyService.findById(NumberUtils.parseInt(costId));

			if (company != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_COMPANY_STATUS_TYPE);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					company.setCompanyStatus(status);
					companyService.save(company);
				}
			}
		}

		if (costType.equals("LOI")) {

			Loi loi = loiService.findById(NumberUtils.parseInt(costId));

			if (loi != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_LOI_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					loi.setStatus(status);
					loiService.save(loi);
				}
			}
		}

		if (costType.equals("BLTransfer")) {

			BLTransfer blTransfer = bLTransferService.findById(NumberUtils.parseInt(costId));

			if (blTransfer != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_BLTransfer_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(delegateTask).toString());
				if (status != null) {
					blTransfer.setStatus(status);
					bLTransferService.save(blTransfer);
				}
			}
		}
	}

	public FixedValue getStatusUpdate() {
		return statusUpdate;
	}

	public void setStatusUpdate(FixedValue statusUpdate) {
		this.statusUpdate = statusUpdate;
	}

	@Override
	public void notify(DelegateExecution execution) throws Exception {

		String costId = (String) execution.getVariable("eventId");

		String costType = (String) execution.getVariable("eventType");

		if (costType.equals("Cost") || costType.equals("ComodityCost")) {

			ContractCost contractCost = contractCostService.findById(NumberUtils.parseInt(costId));

			if (contractCost != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_COST_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					contractCost.setStatus(status);
					contractCost.setUpdateTime(new Date());
					contractCost.setUpdateBy(getCurrentUser());
					contractCostService.save(contractCost);
				}
			}
		}

		if (costType.equals("Payment")) {

			ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));

			if (contractPayment != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_PAYMENT_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					contractPayment.setPaymentStatus(status);
					contractPayment.setUpdateTime(new Date());
					contractPayment.setUpdateBy(getCurrentUser());
					contractPaymentService.save(contractPayment);
				}
			}
		}

		if (costType.equals("PaymentCancel")) {
			ContractPayment contractPayment = contractPaymentService.findById(NumberUtils.parseInt(costId));
			if (contractPayment != null) {
				Item status = null;

				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_PAYMENT_STATUS);

				String statusName = statusUpdate.getValue(execution).toString();
				System.out.println("statusName>>" + statusName);
				if (statusName.equals("originalStatus")) {
					String originalStatus = (String) execution.getVariable("originalStatus");
					System.out.println("originalStatus" + originalStatus);
					status = itemService.findByItemGroupAndName(statusGroup, originalStatus);
				} else {
					status = itemService.findByItemGroupAndName(statusGroup, statusName);
				}
				if (status != null) {
					contractPayment.setPaymentStatus(status);
					contractPayment.setUpdateTime(new Date());
					contractPayment.setUpdateBy(getCurrentUser());
					contractPaymentService.save(contractPayment);
				}
			}
		}

		if (costType.equals("Invoice")) {

			ContractInvoice contractInvoice = contractInvoiceService.findById(NumberUtils.parseInt(costId));

			if (contractInvoice != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_INVOICE_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					contractInvoice.setInvoiceStatusId(status);
					contractInvoice.setUpdateTime(new Date());
					contractInvoice.setUpdateBy(getCurrentUser());
					contractInvoiceService.save(contractInvoice);
				}
			}
		}

		if (costType.equals("Contract")) {

			Contract contract = contractService.findById(NumberUtils.parseInt(costId));

			if (contract != null) {
				ContractStatus status = contractStatusService.findByName(statusUpdate.getValue(execution).toString());
				if (status != null) {
					contract.setStatusId(status);
					contract.setUpdateTime(new Date());
					contract.setUpdateBy(getCurrentUser());
					contractService.save(contract);
				}
			}
			logger.info("OtherContract:" + contract.getId() + " Status:" + contract.getStatusId().getId());
		}

		if (costType.equals("LongTermContract")) {
			LongTermContract ltcontract = longTermContractService.findById(NumberUtils.parseInt(costId));

			if (ltcontract != null) {
				ContractStatus status = contractStatusService.findByName(statusUpdate.getValue(execution).toString());
				if (status != null) {
					ltcontract.setStatus(status);
					longTermContractService.save(ltcontract);
				}
			}
		}

		if (costType.equals("LC")) {

			Letterofcredit LC = lcService.findById(NumberUtils.parseInt(costId));

			if (LC != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_LC_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());

				if (status != null) {
					LC.setStatus(status);
					LC.setUpdateTime(new Date());
					LC.setUpdateBy(getCurrentUser());
					lcService.save(LC);
				}
			}
		}

		if (costType.equals("Company")) {

			Company company = companyService.findById(NumberUtils.parseInt(costId));

			if (company != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_COMPANY_STATUS_TYPE);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					company.setCompanyStatus(status);
					companyService.save(company);
				}
			}
		}

		if (costType.equals("LOI")) {

			Loi loi = loiService.findById(NumberUtils.parseInt(costId));

			if (loi != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_LOI_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					loi.setStatus(status);
					loi.setUpdateDate(new Date());
					loi.setUpdateUser(getCurrentUser());
					loiService.save(loi);
				}
			}
		}

		if (costType.equals("BLTransfer")) {

			BLTransfer blTransfer = bLTransferService.findById(NumberUtils.parseInt(costId));

			if (blTransfer != null) {
				ItemGroup statusGroup = new ItemGroup();
				statusGroup.setId(ItemConstants.GROUP_BLTransfer_STATUS);
				Item status = itemService.findByItemGroupAndName(statusGroup,
						statusUpdate.getValue(execution).toString());
				if (status != null) {
					blTransfer.setStatus(status);
					bLTransferService.save(blTransfer);
				}

				List<BLTransferMapping> transferMappings = bLTransferMappingService.findByBLTransferMapping(blTransfer);

				for (BLTransferMapping transferMapping : transferMappings) {
					BLPool blPool = bLPoolService.findByLadingbill(transferMapping.getLadingBillId());
					if(statusUpdate.getValue(execution).toString().equalsIgnoreCase("Approved")){
						blPool.setStatus(ItemEnum.getInstance().BL_COMPLETED.getItem());
					}
					if(statusUpdate.getValue(execution).toString().equalsIgnoreCase("Rejected")){
						blPool.setStatus(ItemEnum.getInstance().BL_RECEIVED.getItem());
					}
					bLPoolService.save(blPool);
				}
			}
		}
	}

	private User getCurrentUser() {
		User user = new User();
		user.setId(6);
		return user;
	}
}