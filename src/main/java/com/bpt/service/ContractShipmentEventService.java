package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractShipmentEventRepository;
import com.bpt.repository.ItemRepository;

@Service
public class ContractShipmentEventService {

	@Autowired
	private ContractShipmentEventRepository contractShipmentEventRepository;


	public ContractShipmentEvent findById(int id) {
		return contractShipmentEventRepository.findById(id);
	}

	public List<ContractShipmentEvent> findByContract(Contract type){
		return contractShipmentEventRepository.findByContractOrderByEventTime(type);
	}
	
	public List<ContractShipmentEvent> findByContractAndParamenterUpdateNeed(Contract type,Integer need){
		return contractShipmentEventRepository.findByContractAndParamenterUpdateNeed(type, need);
	}
	
	public ContractShipmentEvent findByContractAndEventId(Contract type,Item event){
		return contractShipmentEventRepository.findByContractAndEventId(type,event);
	}

	public ContractShipmentEvent save(ContractShipmentEvent contract) {
		return contractShipmentEventRepository.save(contract);
	}
	
	public void delete(ContractShipmentEvent contract) {
		contractShipmentEventRepository.delete(contract);
	}
}
