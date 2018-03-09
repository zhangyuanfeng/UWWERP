package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repositorySHARE.CommodityRepository;

public class ContractresourceListener {

	 @Autowired 
	 private ContractresourceRepository contractresourceRepository;

	
	 @PostLoad    
	 public void auditCounterParty(Contractresource contractresource) {
	        AutowireHelper.autowire(this, this.contractresourceRepository);
	        contractresource.setCounterpartyResource(contractresourceRepository.findById(contractresource.getCounterpartyResourceId()));
	 }
	 
}
