package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceComponentIndex;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.PriceComponentIndexRepository;

@Service
public class PriceComponentIndexService {

	@Autowired
	private PriceComponentIndexRepository priceComponentIndexRepository;

	public void save(PriceComponentIndex index){
		priceComponentIndexRepository.save(index);
	}

	public List<PriceComponentIndex> findByPriceComponent(PriceComponentDetail deteil){
		return priceComponentIndexRepository.findByPriceComponent(deteil);
	}
	public void delte(PriceComponentIndex index){
		priceComponentIndexRepository.delete(index.getId());
	}
	public List<PriceComponentIndex> findByPriceComponentAndPriceIndex(PriceComponentDetail priceComponent,PriceIndex priceIndex){
		return priceComponentIndexRepository.findByPriceComponentAndPriceIndex(priceComponent,priceIndex);
	}
}
