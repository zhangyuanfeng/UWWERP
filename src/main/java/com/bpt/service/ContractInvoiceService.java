package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.ContractInvoiceRepository;
import com.bpt.repository.ContractPaymentRepository;

@Service
public class ContractInvoiceService {

	@Autowired
	private ContractInvoiceRepository contractInvoiceRepository;


	public ContractInvoice findById(Integer id) {
		return contractInvoiceRepository.findById(id);
	}

	public List<ContractInvoice> findByContract(Contract type){
		return contractInvoiceRepository.findByContract(type);
	}
	
	public List<ContractInvoice> findByPaymentStatus(Item status){
		return contractInvoiceRepository.findByInvoiceStatusId(status);
	}
	

	public ContractInvoice save(ContractInvoice contract) {
		return contractInvoiceRepository.save(contract);
	}
	
	public void delete(ContractInvoice contract) {
		contractInvoiceRepository.delete(contract);
	}
}
