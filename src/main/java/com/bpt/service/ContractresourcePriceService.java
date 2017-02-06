package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.repository.ContractResourcePriceRepository;

@Service
public class ContractresourcePriceService {

	@Autowired
	private ContractResourcePriceRepository contractResourcePriceRepository;

	public ContractResourcePrice findById(Integer id) {
		return contractResourcePriceRepository.findById(id);
	}
	
	public ContractResourcePrice findByContractResourceAndComponentNameAndComponentDetail(Contractresource resource, String componentName,String componentDetail){
		return contractResourcePriceRepository.findByContractResourceAndComponentNameAndComponentDetail(resource, componentName, componentDetail);
	}

	public List<ContractResourcePrice> findByContractResourceAndPriceType(Contractresource resource, Item priceType){
		return contractResourcePriceRepository.findByContractResourceAndPriceType(resource, priceType);
	}

	public List<ContractResourcePrice> findAll() {
		return contractResourcePriceRepository.findAll();
	}

	public ContractResourcePrice save(ContractResourcePrice contract) {
		return contractResourcePriceRepository.save(contract);
	}

	public void delete(ContractResourcePrice contract) {
		contractResourcePriceRepository.delete(contract);
	}
	
	public void deleteByContractResource(Contractresource contractid){
		contractResourcePriceRepository.deleteByContractResource(contractid);
	}
}
