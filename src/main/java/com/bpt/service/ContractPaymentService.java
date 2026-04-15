package com.bpt.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.vaadin.server.VaadinSession;

@Service
public class ContractPaymentService {

	@Autowired
	private ContractPaymentRepository contractPaymentRepository;

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;

	@Autowired
	private LCResourceService lcResourceService;

	@Autowired
	private ContractresourceService contractResourceService;

	@Autowired
	private ContractInvoiceService contractInvoiceService;

	@Autowired
	BPTSettings bptSettings;

	private final Logger logger = LoggerFactory.getLogger(ScheduleService.class);

	public ContractPayment findById(Integer id) {
		return contractPaymentRepository.findById(id);
	}

	public String findPaymentRefById(Integer id) {
		ContractPayment contractPayment = contractPaymentRepository.findById(id);
		if (contractPayment != null) {
			return contractPayment.getPaymentRef();
		} else {
			return "";
		}
	}

	public List<ContractPayment> findByContract(Contract contract) {
		List<ContractPayment> list = contractPaymentDetailRepository.findContractPaymentByContract(contract);
		list.addAll(contractPaymentRepository.findByContractId(contract.getId()));
		return list;
	}

	public List<ContractPayment> findByPaymentStatus(Item status) {
		return contractPaymentRepository.findByPaymentStatusOrderByCreateTimeDesc(status);
	}

	public List<ContractPayment> findAll() {
		return (List<ContractPayment>) contractPaymentRepository.findAll();
	}

	public BigDecimal findTotalAmountByLC(Letterofcredit lc) {
		return contractPaymentRepository.findTotalAmountByLC(lc);
	}

	public ContractPayment save(ContractPayment contractPayment) {
		if (contractPayment.getAmount() == null)
			contractPayment.setAmount(new BigDecimal("0"));
		if (contractPayment.getCpAccount()!=null)
			contractPayment.setCpAccountId(contractPayment.getCpAccount().getId());
		else
			contractPayment.setCpAccountId(null);
		return contractPaymentRepository.save(contractPayment);
	}

	public void delete(ContractPayment contract) {
		contractPaymentRepository.delete(contract);
	}

	public ContractPayment findByPaymentRef(String paymentRef) {
		return contractPaymentRepository.findByPaymentRef(paymentRef);
	}

	public List<ContractPayment> findByLc(Letterofcredit lc){
		return contractPaymentRepository.findByLc(lc);
	}
	
	public Integer findNumberOfResourceByPayment(ContractPayment payment) {
		Integer result = 0;
		
		//找到所有的发票
		List<ContractPaymentDetail> invoiceList = contractPaymentDetailRepository.findByPaymentId(payment.getId());
		
		List<String> resourceList = new Vector();
		
		for(ContractPaymentDetail invoice:invoiceList) {
			
			//按照发票号提取资源号
			String invoiceRef = invoice.getContractInvoice().getInvoiceRef();
			
			String[] resourceBuff = invoiceRef.split("-");
			
			if(resourceBuff.length > 0) {
				String resourceRef = resourceBuff[0];
				
				if(!resourceList.contains(resourceRef)) {
					resourceList.add(resourceRef);
					result = result + 1;
				}
			}
		}
		
		return result;
	}
	
	/**
	 * PaymentRef自动生成 生成规则如下 日期+流水号
	 * 
	 * @return
	 */
	public String findPaymentRef() {
		int number = contractPaymentRepository.findforPaymentRef();
		number += 1;

		DecimalFormat df = new DecimalFormat("000");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

		return sdf.format(new Date()) + df.format(number);
	}

	public List<ContractPayment> findByPaymentDateRangeStatus(Date startDate, Date endDate, Item... status) {
		List<ContractPayment> byCreation = contractPaymentRepository.findByCreateDateRangeStatus(startDate, endDate, status);
		List<ContractPayment> byUpdate = contractPaymentRepository.findByPaymentDateRangeStatus(startDate, endDate, status);
		byCreation.removeAll(byUpdate);
		
		byUpdate.addAll(byCreation);
		return byUpdate;
	}

	public void autoLinkLCPayment(ContractPayment payment) {
		List<Contractresource> resouceItemList = new Vector<>();
		if (payment.getLc() != null) {
			Letterofcredit lc = payment.getLc();
			List<LcResourceMapping> lcresourceList = lcResourceService.findByLetterofcredit(lc);
			for (LcResourceMapping lcresource : lcresourceList) {
				resouceItemList.add(lcresource.getResource());
			}
		} else if (payment.getPaymentRef() != null) {
			Contractresource contractresource = contractResourceService.findByResourceRef(payment.getPaymentRef());
			if (contractresource != null) {
				List<Contractresource> newcontractresource = contractResourceService
						.findByCounterpartyResource(contractresource);
				resouceItemList.addAll(newcontractresource);
				resouceItemList.add(contractresource);
			}
		}

		if (resouceItemList.size() > 0) {
			List<ContractInvoice> invoiceList = new Vector<>();
			for (Contractresource resourceItem : resouceItemList) {
				invoiceList.addAll(contractInvoiceService.findUnPayInvoiceByContractresouce(resourceItem));
			}
			if (invoiceList.size() > 0) {
				Boolean match = false;
				for (ContractInvoice invoice : invoiceList) {
					if (invoice.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
						if (invoice.getAmount().compareTo(payment.getAmount()) == 0) {
							ContractPaymentDetail newDetail = new ContractPaymentDetail();
							newDetail.setContractInvoice(invoice);
							newDetail.setPaymentId(payment.getId());
							newDetail.setCurrency(payment.getCurrency().getId());
							newDetail.setAmount(invoice.getAmount());
							contractPaymentDetailRepository.save(newDetail);
							match = true;
							break;
						}
					}
				}
				if (!match) {
					BigDecimal invoiceAmount = new BigDecimal("0");
					for (ContractInvoice invoice : invoiceList) {
						if (invoice.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
							invoiceAmount = invoiceAmount.add(invoice.getAmount());
						} else {
							invoiceAmount = invoiceAmount.subtract(invoice.getAmount());
						}
					}
					if (invoiceAmount.compareTo(payment.getAmount()) >= 0
							&& invoiceAmount.compareTo(payment.getAmount().add(new BigDecimal(100))) < 0) {
						for (ContractInvoice invoice : invoiceList) {
							ContractPaymentDetail newDetail = new ContractPaymentDetail();
							newDetail.setContractInvoice(invoice);
							newDetail.setPaymentId(payment.getId());
							newDetail.setCurrency(payment.getCurrency().getId());
							newDetail.setAmount(invoice.getAmount());
							contractPaymentDetailRepository.save(newDetail);
						}
					}
				}
			}
		}
	}

	@Scheduled(cron = "0 00 12 * * ?")
	public void autoLinkLCPayment() {
		if (bptSettings.getCronJob() != null && bptSettings.getCronJob().equals("true")) {
			logger.info("cronJob turnon");
		} else {
			logger.info("cronJob turnoff");
			return;
		}
		List<ContractPayment> paymentList = contractPaymentRepository.findByPendingLCPayment();
		for (ContractPayment payment : paymentList) {
			System.out.println("paymentId" + payment.getId());
			List<Contractresource> resouceItemList = new Vector();
			if (payment.getLc() != null) {
				Letterofcredit lc = payment.getLc();
				List<LcResourceMapping> lcresourceList = lcResourceService.findByLetterofcredit(lc);
				for (LcResourceMapping lcresource : lcresourceList) {
					resouceItemList.add(lcresource.getResource());
				}
			} else if (payment.getPaymentRef() != null) {
				Contractresource contractresource = contractResourceService.findByResourceRef(payment.getPaymentRef());
				if (contractresource != null) {
					List<Contractresource> newcontractresource = contractResourceService
							.findByCounterpartyResource(contractresource);
					resouceItemList.addAll(newcontractresource);
				}
			}

			if (resouceItemList.size() > 0) {
				List<ContractInvoice> invoiceList = new Vector();
				for (Contractresource resourceItem : resouceItemList) {
					invoiceList.addAll(contractInvoiceService.findUnPayInvoiceByContractresouce(resourceItem));
				}
				if (invoiceList.size() > 0) {
					Boolean match = false;
					for (ContractInvoice invoice : invoiceList) {
						System.out.println("Invoice:" + invoice.getAmount());
						if (invoice.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
							if (invoice.getAmount().compareTo(payment.getAmount()) == 0) {
								ContractPaymentDetail newDetail = new ContractPaymentDetail();
								newDetail.setContractInvoice(invoice);
								newDetail.setPaymentId(payment.getId());
								newDetail.setCurrency(payment.getCurrency().getId());
								newDetail.setAmount(invoice.getAmount());
								contractPaymentDetailRepository.save(newDetail);
								match = true;
								break;
							}
						}
					}
					if (!match) {
						BigDecimal invoiceAmount = new BigDecimal("0");
						for (ContractInvoice invoice : invoiceList) {
							if (invoice.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
								invoiceAmount = invoiceAmount.add(invoice.getAmount());
							} else {
								invoiceAmount = invoiceAmount.subtract(invoice.getAmount());
							}
						}
						if (invoiceAmount.compareTo(payment.getAmount()) >= 0
								&& invoiceAmount.compareTo(payment.getAmount().add(new BigDecimal(100))) < 0) {
							for (ContractInvoice invoice : invoiceList) {
								ContractPaymentDetail newDetail = new ContractPaymentDetail();
								newDetail.setContractInvoice(invoice);
								newDetail.setPaymentId(payment.getId());
								newDetail.setCurrency(payment.getCurrency().getId());
								newDetail.setAmount(invoice.getAmount());
								contractPaymentDetailRepository.save(newDetail);
							}
						}
					}
				}
			}
		}
	}

	public List<ContractPayment> findReceivePaymentByAmount(BigDecimal amount) {
		return contractPaymentRepository.findByPayRoleAndAmount(ItemEnum.getInstance().PAYMENT_ROLE_AR.getItem(),
				amount);
	}

	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractInvoiceDetailService contractInvoiceDetailService;
	@Autowired
	private ActivityControlService activityControlService;
	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;

	public void pendingCancelPayment(ContractPayment contractPayment) {

		Contract contract = null;
		// 获取Team,如果contract为空取第一条发票中第一条费用中的合同
		if (contractPayment.getContractId() == null) {
			// 取出第一条发票
			ContractPaymentDetail contractPaymentDetail = contractPaymentDetailService.findByPayment(contractPayment)
					.get(0);
			ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
			// 取出第一条费用
			ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetailService
					.findByContractInvoice(contractInvoice).get(0);
			ContractCost contractCost = contractInvoiceDetail.getContractCost();
			// 取出合同
			contract = contractCost.getContract();
		} else {
			contract = contractService.findById(contractPayment.getContractId());
		}
		String costCenterCode = contract.getCostCenter().getCostCenterCode();
		CompanyTeam profitCenter = contract.getProfitCenter();

		String flowName = "";
		if (contractPayment.getPaymentTerm() != null && contractPayment.getPaymentTerm().getName().equals("TT")) {
			flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "TTPaymentCancel");
		} else {
			flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "LCPaymentCancel");
		}

		ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
				.processDefinitionKey(flowName).latestVersion().singleResult();

		Map<String, String> variables = new HashMap<String, String>();
		variables.put("costCenter", costCenterCode);
		variables.put("eventType", "PaymentCancel");
		variables.put("eventAction", "Submit");
		variables.put("eventUser", getCurrentUser().getUserid());
		variables.put("eventId", contractPayment.getId().toString());
		variables.put("originalStatus", contractPayment.getPaymentStatus().getName());
		formService.submitStartFormData(processDefintition.getId(), variables);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
