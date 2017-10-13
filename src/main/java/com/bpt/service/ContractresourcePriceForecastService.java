package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceForcast;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.repository.ContractResourcePriceForcastRepository;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.ResourcePriceQpRepository;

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
}
