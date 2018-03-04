package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.CommodityMarketValue;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class CommodityTypicalValueListener {

	 @Autowired 
	 private CommodityRepository comodityRepository;
	
	 @PostLoad    
	 public void auditCounterParty(CommodityTypicalValue commodityTypicalValue) {
	        AutowireHelper.autowire(this, this.comodityRepository);
	        commodityTypicalValue.setCommodity(comodityRepository.findById(commodityTypicalValue.getCommodityId()));
	 }
	 
}
