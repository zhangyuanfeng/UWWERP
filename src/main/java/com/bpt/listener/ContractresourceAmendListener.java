package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class ContractresourceAmendListener {

	 @Autowired 
	 private CommodityRepository comodityRepository;
	
	 @PostLoad    
	 public void auditCounterParty(ContractresourceAmend contractresource) {
	        AutowireHelper.autowire(this, this.comodityRepository);
	        contractresource.setCommodity(comodityRepository.findById(contractresource.getCommodityId()));
	 }
	 
}
