package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;
import com.bpt.entity.ResourceComponent;
import com.bpt.repositorySHARE.PriceIndexRepository;

public class ResourceComponentListener {

	 @Autowired 
	 private PriceIndexRepository priceIndexRepository;

	
	 @PostLoad    
	 public void auditCounterParty(ResourceComponent resourceComponent) {
	        AutowireHelper.autowire(this, this.priceIndexRepository);
//	        resourceComponent.setPriceComponent(priceIndexRepository.findById(resourceComponent.getPriceComponentId()));
	 }
	 
}
