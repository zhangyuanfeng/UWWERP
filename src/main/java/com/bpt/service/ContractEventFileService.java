package com.bpt.service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.repository.ContractEventFileRepository;

@Service
public class ContractEventFileService {

	@Autowired
	private ContractEventFileRepository contractEventFileRepository;

	public void delete(ContractEventFile contractEventFile) {
		contractEventFileRepository.delete(contractEventFile);
	}

	public ContractEventFile findByFileLocation(String fileLocation) {
		return contractEventFileRepository.findByFileLocation(fileLocation);
	}

	public List<ContractEventFile> findByEventLinkTypeAndEventLinkId(String type, Integer id) {
		return contractEventFileRepository.findByEventLinkTypeAndEventLinkId(type, id);
	}
	
	public Set<ContractEventFile>  findByContractShipmentEvent(ContractShipmentEvent contractShipmentEvent){
		return contractEventFileRepository.findByContractShipmentEvent(contractShipmentEvent);
		
	}
	public void save(ContractEventFile contractEventFile){
		contractEventFileRepository.save(contractEventFile);
	}
}
