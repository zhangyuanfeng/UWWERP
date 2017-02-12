package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractPaymentDetailRepository;

@Service
public class ContractInvoiceDetailService {

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;

	public ContractInvoiceDetail findById(Integer id) {
		return contractInvoiceDetailRepository.findById(id);
	}
	
	public ContractInvoiceDetail findByContractCostAndContractInvoice(ContractCost contractCost,ContractInvoice contractInvoice) {
		return contractInvoiceDetailRepository.findByContractCostAndContractInvoice(contractCost, contractInvoice);
	}

	public List<ContractInvoiceDetail> findByContractCostContract(Contract type) {
		return contractInvoiceDetailRepository.findByContractCostContract(type);
	}

	public List<ContractInvoiceDetail> findByContractInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceDetailRepository.findByContractInvoice(contractInvoice);
	}

	public Double findTotalAmountByContractInvoice(ContractInvoice contractInvoice) {
		return contractInvoiceDetailRepository.findTotalAmountByContractInvoice(contractInvoice);
	}

	public Double findTotalAmountByContractCostAndInvoiceStatus(ContractCost type, Item Status) {
		return contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type, Status);
	}
	
	public Double findTotalInvoiceAmountByContractCost(ContractCost type) {
		Double invoiced = 0.0;
		Item InvoiceStatusRequest = new Item();
		InvoiceStatusRequest.setId(62);
		Item InvoiceStatusApprove = new Item();
		InvoiceStatusApprove.setId(63);
		Item InvoiceStatusCompleted = new Item();
		InvoiceStatusCompleted.setId(64);

		Double requestAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type, InvoiceStatusRequest);
		Double approveAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type, InvoiceStatusApprove);
		Double completeAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type, InvoiceStatusCompleted);
		
		invoiced = requestAmount!=null?invoiced + requestAmount:invoiced ;
		invoiced = approveAmount!=null?invoiced + approveAmount:invoiced ;
		invoiced = completeAmount!=null?invoiced + completeAmount:invoiced ;
		return invoiced;
	}

	public ContractInvoiceDetail save(ContractInvoiceDetail contractInvoice) {
		return contractInvoiceDetailRepository.save(contractInvoice);
	}

	public void delete(ContractInvoiceDetail contractInvoice) {
		contractInvoiceDetailRepository.delete(contractInvoice);
	}
	
	public void deleteByContractInvoice(ContractInvoice contractInvoice) {
		contractInvoiceDetailRepository.deleteByContractInvoice(contractInvoice);
	}
}
