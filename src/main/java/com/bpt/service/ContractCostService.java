package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractCostRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractShipmentEventRepository;
import com.bpt.repository.ItemRepository;

@Service
public class ContractCostService {

	@Autowired
	private ContractCostRepository contractCostRepository;


	public ContractCost findById(int id) {
		return contractCostRepository.findById(id);
	}

	public List<ContractCost> findByContract(Contract type){
		return contractCostRepository.findByContract(type);
	}

	public ContractCost save(ContractCost contract) {
		return contractCostRepository.save(contract);
	}
	
	public void delete(ContractCost contract) {
		contractCostRepository.delete(contract);
	}
}
