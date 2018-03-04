package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class CommodityMarketValueAmendListener {

	 @Autowired 
	 private CommodityRepository comodityRepository;
	
	 @PostLoad    
	 public void auditCounterParty(CommodityMarketValue commodityMarketValue) {
	        AutowireHelper.autowire(this, this.comodityRepository);
	        commodityMarketValue.setCommodity(comodityRepository.findById(commodityMarketValue.getCommodityId()));
	 }
	 
}
