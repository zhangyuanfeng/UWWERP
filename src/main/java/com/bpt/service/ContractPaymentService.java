package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.repository.ContractPaymentRepository;

@Service
public class ContractPaymentService {

	@Autowired
	private ContractPaymentRepository contractPaymentRepository;


	public ContractPayment findById(Integer id) {
		return contractPaymentRepository.findById(id);
	}

	public List<ContractPayment> findByContract(Contract type){
		return contractPaymentRepository.findByContract(type);
	}
	
	public List<ContractPayment> findByPaymentStatus(Item status){
		return contractPaymentRepository.findByPaymentStatus(status);
	}

	public ContractPayment save(ContractPayment contract) {
		return contractPaymentRepository.save(contract);
	}
	
	public void delete(ContractPayment contract) {
		contractPaymentRepository.delete(contract);
	}
}
