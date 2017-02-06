package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.repository.ContractResourcePriceRepository;
import com.bpt.repository.PriceComponentDetailRepository;

@Service
public class PriceComponentDetailService {

	@Autowired
	private PriceComponentDetailRepository priceComponentDetailRepository;

	public PriceComponentDetail findById(Integer id) {
		return priceComponentDetailRepository.findById(id);
	}
	
	public PriceComponentDetail findByComponentName(String name) {
		return priceComponentDetailRepository.findByComponentName(name);
	}
	
	public List<PriceComponentDetail> findAll() {
		return priceComponentDetailRepository.findAll();
	}
	
	public List<PriceComponentDetail> findByPriceType(Item priceType){
		return priceComponentDetailRepository.findByPriceType(priceType);
	}

	public PriceComponentDetail save(PriceComponentDetail contract) {
		return priceComponentDetailRepository.save(contract);
	}

	public void delete(PriceComponentDetail contract) {
		priceComponentDetailRepository.delete(contract);
	}
	
}
