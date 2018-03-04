package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class LTCCommodityListener {

	 @Autowired 
	 private CommodityRepository comodityRepository;
	
	 @PostLoad    
	 public void auditCounterParty(LongTermContractCommodity LongTermContractCommodity) {
	        AutowireHelper.autowire(this, this.comodityRepository);
	        LongTermContractCommodity.setCommodity(comodityRepository.findById(LongTermContractCommodity.getCommodityId()));
	 }
	 
}
