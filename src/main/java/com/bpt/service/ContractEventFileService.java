package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractEventFile;
import com.bpt.repository.ContractEventFileRepository;

@Service
public class ContractEventFileService {

	@Autowired
	private ContractEventFileRepository contractEventFileRepository;


	public void delete(ContractEventFile  contractEventFile) {
		contractEventFileRepository.delete(contractEventFile);
	}
	
	
	public ContractEventFile findByFileLocation(String fileLocation){
		return contractEventFileRepository.findByFileLocation(fileLocation);
	}
	
	
}
