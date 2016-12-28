package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.ResourcePriceQPRepository;

@Service
public class ResourcePriceQPService {

	@Autowired
	private ResourcePriceQPRepository resourcePriceQPRepository;


	public ResourcePriceQp findById(Integer id) {
		return resourcePriceQPRepository.findById(id);
	}

	public List<ResourcePriceQp> findByContractresource(Contractresource contractid){
		return resourcePriceQPRepository.findByContractresource(contractid);
	}

	public List<ResourcePriceQp> findAll() {
		return resourcePriceQPRepository.findAll();
	}

	public ResourcePriceQp save(ResourcePriceQp contract) {
		return resourcePriceQPRepository.save(contract);
	}
	
	public void delete(ResourcePriceQp contract) {
		resourcePriceQPRepository.delete(contract);
	}
	
	public void deleteByContractresource(Contractresource contractid){
		resourcePriceQPRepository.deleteByContractresource (contractid);
	}
}
