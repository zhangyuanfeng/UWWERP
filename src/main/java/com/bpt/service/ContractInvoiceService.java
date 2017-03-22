package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Item;
import com.bpt.repository.ContractInvoiceDetailRepository;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.util.StringUtils;

@Service
public class ContractInvoiceService {

	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;

	@Autowired
	private ContractInvoiceDetailRepository contractInvoiceDetailRepository;

	public ContractInvoice findById(Integer id) {
		return contractInvoiceRepository.findById(id);
	}

	public String findInvoiceRefById(Integer id) {
		// return contractInvoiceRepository.findInvoiceRefById(id);
		return contractInvoiceRepository.findById(id).getInvoiceRef();
	}

	public List<ContractInvoice> findByContract(Contract contract) {
		return contractInvoiceDetailRepository.findContractInvoiceByContract(contract);
	}

	public List<ContractInvoice> findByPaymentStatus(Item status) {
		return contractInvoiceRepository.findByInvoiceStatusId(status);
	}

	public ContractInvoice save(ContractInvoice contract) {
		return contractInvoiceRepository.save(contract);
	}

	public void delete(ContractInvoice contract) {
		contractInvoiceRepository.delete(contract);
	}

	public List<ContractInvoice> findAll() {
		return (List<ContractInvoice>) contractInvoiceRepository.findAll();
	}

	public List<ContractInvoice> findByInvoiceByCompanyAndContract(String companyCode, String contractId) {
		if (StringUtils.isTrimEmpty(companyCode) && StringUtils.isTrimEmpty(contractId)) {
			return new ArrayList<ContractInvoice>();
		}
		
		if (StringUtils.isTrimEmpty(companyCode)) {
			contractId = StringUtils.trimSpaces(contractId).toLowerCase();
			
			return contractInvoiceRepository.findByInvoiceByContract(contractId);
		}
		
		if (StringUtils.isTrimEmpty(contractId)) {
			return contractInvoiceRepository.findByInvoiceByCompany(companyCode);
		}
		
		
		return contractInvoiceRepository.findByInvoiceByCompanyAndContract(companyCode, contractId);
	}

	public List<ContractInvoice> findByStatusId(Item itemstatusId) {
		return contractInvoiceRepository.findByInvoiceStatusId(itemstatusId);
	};
}
