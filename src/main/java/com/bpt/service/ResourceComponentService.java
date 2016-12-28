package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceComponent;
import com.bpt.entity.ResourceComponent;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.ResourceComponentRepository;

@Service
public class ResourceComponentService {

	@Autowired
	private ResourceComponentRepository resourceComponentRepository;


	public ResourceComponent findById(int id) {
		return resourceComponentRepository.findById(id);
	}

	public List<ResourceComponent> findByContractresourceAndEvent(Contractresource contractresource,ContractShipmentEvent event){
		return resourceComponentRepository.findByContractresourceAndEvent(contractresource, event);
	}
	
	public ResourceComponent findByContractresourceAndEventAndPriceComponent(Contractresource contractresource,ContractShipmentEvent event, PriceComponent priceComponent){
		return resourceComponentRepository.findByContractresourceAndEventAndPriceComponent(contractresource, event, priceComponent);
	}

	public ResourceComponent save(ResourceComponent contract) {
		return resourceComponentRepository.save(contract);
	}
	
	public void delete(ResourceComponent contract) {
		resourceComponentRepository.delete(contract);
	}
	
	public void deleteByContractresource(Contractresource contractresource) {
		resourceComponentRepository.deleteByContractresource(contractresource);
	}
	
	public List<PriceComponent> QueryDistinctCompontByContractresource(Contractresource contractresource,Commodity commodity){
		return resourceComponentRepository.QueryDistinctCompontByContractresource(contractresource,commodity);
	}
}
