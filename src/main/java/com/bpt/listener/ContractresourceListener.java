package com.bpt.listener;

import javax.persistence.PersistenceContext;
import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.stereotype.Component;

import com.bpt.aop.history.BaseEntity;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.service.ContractresourceService;

public class ContractresourceListener {

	 @Autowired 
	 private ContractresourceRepository contractresourceRepository;
	
	 @PostLoad    
	 public void auditCounterParty(Contractresource contractresource) {
	        AutowireHelper.autowire(this, this.contractresourceRepository);
	        contractresource.setCounterpartyResource(contractresourceRepository.findById(contractresource.getCounterpartyResourceId()));
	 }
	 
}
