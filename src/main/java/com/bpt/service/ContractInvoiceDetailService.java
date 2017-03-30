package com.bpt.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;

@Service
public class ContractInvoiceDetailService {

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;

	public ContractInvoiceDetail findById(Integer id) {
		return contractInvoiceDetailRepository.findById(id);
	}

	public ContractInvoiceDetail findByContractCostAndContractInvoice(ContractCost contractCost,
			ContractInvoice contractInvoice) {
		if (contractCost == null || contractCost.getId() == null || contractInvoice == null
				|| contractInvoice.getId() == null) {
			return null;
		}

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
		InvoiceStatusRequest.setId(ItemConstants.ITEM_INVOICE_REQUEST);
		Item InvoiceStatusApprove = new Item();
		InvoiceStatusApprove.setId(ItemConstants.ITEM_INVOICE_APPROVED);
		Item InvoiceStatusCompleted = new Item();
		InvoiceStatusCompleted.setId(ItemConstants.ITEM_INVOICE_COMPLETED);

		Double requestAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusRequest);
		Double approveAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusApprove);
		Double completeAmount = contractInvoiceDetailRepository.findTotalAmountByContractCostAndInvoiceStatus(type,
				InvoiceStatusCompleted);

		invoiced = requestAmount != null ? invoiced + requestAmount : invoiced;
		invoiced = approveAmount != null ? invoiced + approveAmount : invoiced;
		invoiced = completeAmount != null ? invoiced + completeAmount : invoiced;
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

	public List<ContractInvoice> findByCompanyAndContract(Integer companyId, String contractId) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}
		
		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContract(contractId);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceDetailRepository.findByCounterpartyId(companyId);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndContract(companyId, contractId);
	}

	public List<ContractInvoiceDetail> save(List<ContractInvoiceDetail> contractInvoiceDetails) {
		return (List<ContractInvoiceDetail>) contractInvoiceDetailRepository.save(contractInvoiceDetails);
	}
	
	public List<ContractInvoice> findByCompanyAndContractAndNotStatus(Integer companyId, String contractId) {
		if (companyId == null && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}
		
		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);
		
		if (companyId == null) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();

			return contractInvoiceDetailRepository.findByContractNotStatus(contractId, statusIds);
		}

		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceDetailRepository.findByCounterpartyIdNotStatus(companyId, statusIds);
		}

		contractId = StringUtils.trimSpaces(contractId).toLowerCase();

		return contractInvoiceDetailRepository.findByCounterpartyAndContractNotStatus(companyId, contractId, statusIds);
	}
	
	public List<ContractInvoice>  findByCounterpartyAndNotStatus(Integer companyId){		
		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);		
		return contractInvoiceDetailRepository.findByCounterpartyAndNotStatus(companyId,statusIds);		
	}
	
	public List<ContractInvoice> findByCounterpartyAndNotStatusAndType(Integer companyId){
		Set<Integer> statusIds = new HashSet<>();
		statusIds.add(ItemConstants.ITEM_INVOICE_DRAFT);
		statusIds.add(ItemConstants.ITEM_INVOICE_REQUEST);
		statusIds.add(ItemConstants.ITEM_INVOICE_REJECTED);
		statusIds.add(ItemConstants.ITEM_INVOICE_CANCEL);	
		
		Set<Integer> typeIds=new HashSet<>();
		typeIds.add(ItemConstants.ITEM_INVOICE_DEBIT_NOTE);
		typeIds.add(ItemConstants.ITEM_INVOICE_CREDIT_NOTE);		
		return contractInvoiceDetailRepository.findByCounterpartyAndNotStatusAndType(companyId,statusIds,typeIds);
		
	}
	
	
}
