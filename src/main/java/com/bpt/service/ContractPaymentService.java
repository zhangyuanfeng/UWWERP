package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.Letterofcredit;
import com.bpt.repository.ContractPaymentDetailRepository;
import com.bpt.repository.ContractPaymentRepository;

@Service
public class ContractPaymentService {

	@Autowired
	private ContractPaymentRepository contractPaymentRepository;

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;

	public ContractPayment findById(Integer id) {
		return contractPaymentRepository.findById(id);
	}

	public String findPaymentRefById(Integer id) {
		// return contractPaymentRepository.findPaymentRefById(id);
		return contractPaymentRepository.findById(id).getPaymentRef();
	}

	public List<ContractPayment> findByContract(Contract contract) {
		return contractPaymentDetailRepository.findContractPaymentByContract(contract);
	}

	public List<ContractPayment> findByPaymentStatus(Item status) {
		return contractPaymentRepository.findByPaymentStatus(status);
	}

	public List<ContractPayment> findAll() {
		return (List<ContractPayment>) contractPaymentRepository.findAll();
	}

	public Double findTotalAmountByLC(Letterofcredit lc) {
		return contractPaymentRepository.findTotalAmountByLC(lc);
	}

	public ContractPayment save(ContractPayment contractPayment) {
		return contractPaymentRepository.save(contractPayment);
	}

	public void delete(ContractPayment contract) {
		contractPaymentRepository.delete(contract);
	}
}
