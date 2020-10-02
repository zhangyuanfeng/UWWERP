package com.bpt.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;
import com.constant.ItemConstants;
import com.constant.ItemEnum;

@Service
public class ContractPaymentDetailService {

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;
	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;
	@Autowired
	private ContractPaymentRepository contractPaymentRepository;


	public ContractPaymentDetail findById(Integer id) {
		return contractPaymentDetailRepository.findById(id);
	}

	public List<ContractPaymentDetail> findByPayment(ContractPayment payment) {
		return contractPaymentDetailRepository.findByPaymentId(payment.getId());
	}
	
	public List<ContractInvoiceDetail> findInvoiceDetailByPayment(ContractPayment payment) {
		List<ContractPaymentDetail> invoiceList = contractPaymentDetailRepository.findByPaymentId(payment.getId());
		
		List<ContractInvoiceDetail> data = new Vector();
		
		for(ContractPaymentDetail paymentDetail:invoiceList) {
			data.addAll(contractInvoiceDetailRepository.findByContractInvoice(paymentDetail.getContractInvoice()));
		}
		
		return data;
	}

	public BigDecimal findTotalAmountByPayment(ContractPayment payment) {
		return contractPaymentDetailRepository.findTotalAmountByPaymentId(payment.getId());
	}

	public BigDecimal findTotalAmountByContractCostAndPaymentStatus(ContractCost type, Item Status) {
		return contractPaymentDetailRepository.findTotalAmountByContractCostAndPaymentStatus(type, Status);
	}

	public ContractPaymentDetail save(ContractPaymentDetail contract) {
		return contractPaymentDetailRepository.save(contract);
	}

	public void delete(ContractPaymentDetail contract) {
		contractPaymentDetailRepository.delete(contract);
	}

	public void deleteByPayment(ContractPayment payment) {
		contractPaymentDetailRepository.deleteByPaymentId(payment.getId());
	}

	public ContractPaymentDetail findByContractInvoiceAndPayment(ContractInvoice contractInvoice,
			ContractPayment contractPayment) {
		if (contractInvoice == null || contractInvoice.getId() == null || contractPayment == null
				|| contractPayment.getId() == null) {
			return null;
		}

		return contractPaymentDetailRepository.findByContractInvoiceAndPaymentId(contractInvoice,
				contractPayment.getId());
	}

	public BigDecimal findTotalAmountByContractInvoice(ContractInvoice contractInvoice) {
		List<Item> statusList = new ArrayList<Item>();
		Item requestStatus = new Item();
		requestStatus.setId(ItemConstants.ITEM_PAYMENT_REQUEST);
		statusList.add(requestStatus);
		Item approveStatus = new Item();
		approveStatus.setId(ItemConstants.ITEM_APPROVED);
		statusList.add(approveStatus);
		Item completedStatus = new Item();
		completedStatus.setId(ItemConstants.ITEM_PAYMENT_COMPLETED);
		statusList.add(completedStatus);
		Item recieveStatus = new Item();
		recieveStatus.setId(ItemConstants.ITEM_PAYMENT_RECEIEVED);
		statusList.add(recieveStatus);


		return contractPaymentDetailRepository.findTotalAmountByContractInvoice(contractInvoice, statusList);
	}

	public List<ContractPaymentDetail> save(List<ContractPaymentDetail> contractPaymentDetails) {
		return (List<ContractPaymentDetail>) contractPaymentDetailRepository.save(contractPaymentDetails);
	}

	public List<ContractPaymentDetail> findByContractInvoice(ContractInvoice contractInvoice) {
		return contractPaymentDetailRepository.findByContractInvoice(contractInvoice);

	}
	
	public List<ContractPaymentDetail> findActiveByContractInvoice(ContractInvoice contractInvoice) {
		List<ContractPaymentDetail> list = contractPaymentDetailRepository.findByContractInvoice(contractInvoice);
		List<ContractPaymentDetail> newlist = new Vector<>();
		for(ContractPaymentDetail paymentDetail:list){
			ContractPayment payment = contractPaymentRepository.findById(paymentDetail.getPaymentId());
			if(payment!=null&&payment.getPaymentStatus().getId().intValue()!=ItemEnum.getInstance().PAYMENT_STATUS_CANCEL.getId()){
				newlist.add(paymentDetail);
			}
		}
		return newlist;

	}

	public List<ContractPayment> findContractPaymentByInvoice(ContractInvoice contractInvoice) {
		return contractPaymentDetailRepository.findPaymentByContractInvoice(contractInvoice);
	}
	
	public List<ContractPayment> findActivePaymentByContractInvoice(ContractInvoice contractInvoice, Item Status) {
		return contractPaymentDetailRepository.findActivePaymentByContractInvoice(contractInvoice,Status);
	}

	public List<ContractPayment> findPaymentByContractCost(ContractCost cost) {
		return contractPaymentDetailRepository.findPaymentByContractCost(cost);
	}

	public BigDecimal findTotalTRAmountByContract(Contract contract) {
		Item paymentTerm = new Item();
		paymentTerm.setId(ItemConstants.ITEM_PAYMENT_TERM_TR);

		Item status = new Item();
		status.setId(ItemConstants.ITEM_PAYMENT_COMPLETED);

		return contractPaymentDetailRepository.findTotalTRAmountByContract(contract, paymentTerm, status);
	}

	public BigDecimal findSettleAmountByContract(Contract contract) {
		return contractPaymentDetailRepository.findSettleAmountByContract(contract.getId());
	}

	public String findResourceRefByPayment(ContractPayment payment) {
		String ref = "";
		List<Contractresource> resources = new Vector<>();
		List<ContractPaymentDetail> contractPaymentDetails = findByPayment(payment);
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
			ContractInvoice invoice = contractPaymentDetail.getContractInvoice();
			List<ContractInvoiceDetail> invoiceDetails = contractInvoiceDetailRepository.findByContractInvoice(invoice);
			for (ContractInvoiceDetail invoiceDetail : invoiceDetails) {
				Contractresource resource = invoiceDetail.getContractCost().getContractresource();
				if (!resources.contains(resource)) {
					resources.add(resource);
				}
			}
		}
		for (Contractresource resource : resources) {
			ref = ref + "/" + resource.getResourceRef();
		}
		return ref;
	}

	// 检查该发票是否付过款了
	public ContractPayment findCompletedPaymentByInvoice(ContractInvoice contractInvoice) {
		ContractPayment contractPayment = null;
		List<ContractPayment> contractPayments = contractPaymentDetailRepository.findPaymentByInvoiceAndPaymentStatus(
				contractInvoice);
		if (contractPayments.size() > 0)
			contractPayment = contractPayments.get(0);

		return contractPayment;
	}
}
