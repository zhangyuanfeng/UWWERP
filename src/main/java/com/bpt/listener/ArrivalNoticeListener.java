package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractPaymentRepository;
import com.bpt.repository.ContractresourceRepository;
import com.bpt.service.LCService;

public class ArrivalNoticeListener {

	 @Autowired 
	 private LCService lcService;

	
	 @PostLoad    
	 public void auditCounterParty(ArrivalNotice arrivalNotice) {
	        AutowireHelper.autowire(this, this.lcService);
	        
	        arrivalNotice.setLcId(lcService.findById(arrivalNotice.getLcid()));
	 }
	 
}
