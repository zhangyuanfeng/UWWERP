package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.repository.ContractPaymentDetailRepository;

@Service
public class ContractPaymentDetailService {

	@Autowired
	private ContractPaymentDetailRepository contractPaymentDetailRepository;

	public ContractPaymentDetail findById(Integer id) {
		return contractPaymentDetailRepository.findById(id);
	}

	public List<ContractPaymentDetail> findByContractCostContract(Contract type) {
		return contractPaymentDetailRepository.findByContractCostContract(type);
	}

	public List<ContractPaymentDetail> findByPayment(ContractPayment payment) {
		return contractPaymentDetailRepository.findByPayment(payment);
	}

	public Double findTotalAmountByPayment(ContractPayment payment) {
		return contractPaymentDetailRepository.findTotalAmountByPayment(payment);
	}

	public Double findTotalAmountByContractCostAndPaymentStatus(ContractCost type, Item Status) {
		return contractPaymentDetailRepository.findTotalAmountByContractCostAndPaymentStatus(type, Status);
	}

	public ContractPaymentDetail save(ContractPaymentDetail contract) {
		return contractPaymentDetailRepository.save(contract);
	}

	public void delete(ContractPaymentDetail contract) {
		contractPaymentDetailRepository.delete(contract);
	}
	
	public void deleteByPayment(ContractPayment payment) {
		contractPaymentDetailRepository.deleteByPayment(payment);
	}

	public ContractPaymentDetail findByContractCostAndContractPayment(ContractCost contractCost,
			ContractPayment contractPayment) {
		return contractPaymentDetailRepository.findByContractCostAndPayment(contractCost, contractPayment);
	}
}
