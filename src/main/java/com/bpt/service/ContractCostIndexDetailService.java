package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostIndexDetail;
import com.bpt.entity.ContractCostPriceDetail;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.ContractCostIndexRepository;
import com.bpt.repository.ContractCostPriceDetailRepository;

@Service
public class ContractCostIndexDetailService {

	@Autowired
	private ContractCostIndexRepository contractCostIndexRepository;

	public ContractCostIndexDetail findById(Integer id) {
		return contractCostIndexRepository.findById(id);
	}

	public ContractCostIndexDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return contractCostIndexRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ContractCostIndexDetail findByContractCostAndResourcePriceAndPriceIndex(ContractCost contractCost,ContractResourcePrice resourcePrice,
			PriceIndex priceIndex){
		List<ContractCostIndexDetail> data = contractCostIndexRepository.findByContractCostAndResourcePriceAndPriceIndex(contractCost, resourcePrice, priceIndex);
		
		if(data.size() > 0) {
			return data.get(0);
		}else {
			return null;
		}
	}

	public void deleteByContractCost(ContractCost contractid) {
		contractCostIndexRepository.deleteByContractCost(contractid);
	}
	

	public List<ContractCostIndexDetail> findByContractCost(ContractCost contractCost) {
		if (contractCost == null || contractCost.getId() == null)
			return new ArrayList<ContractCostIndexDetail>();

		return contractCostIndexRepository.findByContractCost(contractCost);
	}

	public ContractCostIndexDetail save(ContractCostIndexDetail contractCostIndexDetail) {

		return contractCostIndexRepository.save(contractCostIndexDetail);
	}

	public List<ContractCostIndexDetail> save(List<ContractCostIndexDetail> list) {
		return (List<ContractCostIndexDetail>) contractCostIndexRepository.save(list);
	}
}
