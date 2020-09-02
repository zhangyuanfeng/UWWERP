package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractResourcePriceForcastRepository;

@Service
public class ContractresourcePriceForecastService {

	@Autowired
	private ContractResourcePriceForcastRepository contractResourcePriceForecastRepository;


	public ContractResourcePriceForcast findById(Integer id) {
		return contractResourcePriceForecastRepository.findById(id);
	}

	public ContractResourcePriceForcast findByContractresource(Contractresource contractresource){
		return contractResourcePriceForecastRepository.findByContractresource(contractresource);
	}

	public void deleteByContractResource(Contractresource contractresource){
		contractResourcePriceForecastRepository.deleteByContractresource(contractresource);
	}
	
	public ContractResourcePriceForcast save(ContractResourcePriceForcast entity) {
		return contractResourcePriceForecastRepository.save(entity);
	}
}
