package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractAmend;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.repository.ContractresourceAmendRepository;

@Service
public class ContractresourceAmendService {

	@Autowired
	private ContractresourceAmendRepository contractresourceAmendRepository;

	public ContractresourceAmend save(ContractresourceAmend contractresourceAmend){
		return contractresourceAmendRepository.save(contractresourceAmend);
	}
	
	public ContractresourceAmend findOne(int id){
		return contractresourceAmendRepository.findOne(id);
	}
	
	public ContractresourceAmend findByContractAmendAndResourceRef(ContractAmend contractAmend,String resourceRef){
		return contractresourceAmendRepository.findByContractAmendAndResourceRef(contractAmend,resourceRef);
	}
	
	public List<ContractresourceAmend> findByCounterpartyResource(Contractresource resource){
		return contractresourceAmendRepository.findByCounterpartyResource(resource);
	}
	
	public void delete(int id){
		contractresourceAmendRepository.delete(id);
	}
	
	public List<ContractresourceAmend> findByContractId(ContractAmend contract){
		return contractresourceAmendRepository.findByContractId(contract);
	}

}