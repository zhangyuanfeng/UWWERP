package com.bpt.listener;

import javax.persistence.PostLoad;

import org.springframework.beans.factory.annotation.Autowired;

import com.bpt.entity.ContractShipmentEvent;
import com.bpt.repository.ContractresourceRepository;

public class ContractShipmentEventListener {
	
	@Autowired
	private ContractresourceRepository contractresourceRepository;

	@PostLoad
	public void auditContractresource(ContractShipmentEvent contractShipmentEvent) {
		AutowireHelper.autowire(this, this.contractresourceRepository);
		contractShipmentEvent.setContractresource(
				contractresourceRepository.findById(contractShipmentEvent.getContractresourceId()));
	}

}
