package com.bpt.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.repository.ResourcePriceQpRepository;

@Service
public class ResourcePriceQPService {

	@Autowired
	private ResourcePriceQpRepository resourcePriceQPRepository;

	public ResourcePriceQp findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId) {
		return resourcePriceQPRepository.findByDatabaseNameAndDatabaseId(databaseName, databaseId);
	}

	public ResourcePriceQp findById(Integer id) {
		return resourcePriceQPRepository.findById(id);
	}

	public List<ResourcePriceQp> findByContractResourcePrice(ContractResourcePrice contractid) {
		return resourcePriceQPRepository.findByContractResourcePrice(contractid);
	}

	public List<ResourcePriceQp> findByPriceId(ContractResourcePrice contractid) {
		return resourcePriceQPRepository.findByPriceId(contractid);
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

	public void deleteByContractresource(Contractresource contractid) {
		resourcePriceQPRepository.deleteByContractResource(contractid.getId());
	}

	public void deleteByContractResourcePrice(ContractResourcePrice contractid) {
		resourcePriceQPRepository.deleteByContractResourcePrice(contractid);
	}

	public ResourcePriceQp findByContractResourcePriceAndPriceIndexName(ContractResourcePrice contractResourcePrice,
			String indexName) {
		return resourcePriceQPRepository.findByContractResourcePriceAndPriceIndexName(contractResourcePrice, indexName);
	}

	/**
	 * 所有Component的QP区间,最后的日期
	 * 
	 * @param resource
	 * @return
	 */
	public Date findByContractResource(Contractresource resource) {
		return resourcePriceQPRepository.findByContractResource(resource);
	}
	
	public List<ResourcePriceQp> findListByContractResource(Contractresource resource){
		return resourcePriceQPRepository.findListByContractResource(resource);
	}
	
	public List<ResourcePriceQp> findAllQPWithoutTime(){
		return resourcePriceQPRepository.findAllQPWithoutTime();
	}
}
