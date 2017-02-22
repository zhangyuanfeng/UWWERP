package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractCostRepository;

@Service
public class ContractCostService {

	@Autowired
	private ContractCostRepository contractCostRepository;

	public ContractCost findById(int id) {
		return contractCostRepository.findById(id);
	}

	public List<ContractCost> findByContract(Contract type) {
		return contractCostRepository.findByContract(type);
	}

	public ContractCost save(ContractCost contract) {
		return contractCostRepository.save(contract);
	}

	public void delete(ContractCost contract) {
		contractCostRepository.delete(contract);
	}

	public List<ContractCost> findByContractresourceAndCostType(Contractresource contractresource,Item costType){
		return contractCostRepository.findByContractresourceAndCostType(contractresource, costType);
	}

	public List<ContractCost> findByContractContractId(String contractId){
		return contractCostRepository.findByContractContractId(contractId);
	}

	public List<ContractCost> findByCompanyAndContractContractId(String company,String contractId){
		return contractCostRepository.findByCompanyCompanyCodeAndContractContractId(company,contractId);
	}

	public List<ContractCost> findByCompany(String company){
		return contractCostRepository.findByCompanyCompanyCode(company);
	}
}
