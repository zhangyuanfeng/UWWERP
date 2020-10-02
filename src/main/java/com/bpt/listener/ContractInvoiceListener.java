package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ContractInvoice;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.repository.LetterofcreditRepository;

public class ContractInvoiceListener {

	 @Autowired 
	 private LetterofcreditRepository letterofcreditRepository;

	
	 @PostLoad    
	 public void auditCounterParty(ContractInvoice contractInovice) {
	        AutowireHelper.autowire(this, this.letterofcreditRepository);
	        contractInovice.setLc(letterofcreditRepository.findById(contractInovice.getLcId()));
	 }
	 
}
