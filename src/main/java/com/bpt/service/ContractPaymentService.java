package com.bpt.service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.bpt.BPTSettings;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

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
		return contractPaymentRepository.save(contractPayment);
	}

	public void delete(ContractPayment contract) {
		contractPaymentRepository.delete(contract);
	}

	public ContractPayment findByPaymentRef(String paymentRef) {
		return contractPaymentRepository.findByPaymentRef(paymentRef);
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
		return contractPaymentRepository.findByPaymentDateRangeStatus(startDate, endDate, status);
	}

	public void autoLinkLCPayment(ContractPayment payment) {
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
				resouceItemList.add(contractresource);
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
					if (invoice.getPaymentRole().getId() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
						if (invoice.getAmount().compareTo(payment.getAmount()) == 0) {
							ContractPaymentDetail newDetail = new ContractPaymentDetail();
							newDetail.setContractInvoice(invoice);
							newDetail.setPaymentId(payment.getId());
							newDetail.setCurrency(payment.getCurrency());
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
							newDetail.setCurrency(payment.getCurrency());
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
								newDetail.setCurrency(payment.getCurrency());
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
								newDetail.setCurrency(payment.getCurrency());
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
}
