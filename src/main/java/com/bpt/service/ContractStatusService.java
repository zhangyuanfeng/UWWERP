package com.bpt.service;

import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ContractStatus;
import com.bpt.repository.ContractStatusRepository;

@Service
public class ContractStatusService {

	@Autowired
	private ContractStatusRepository contractStatusRepository;

	public ContractStatus findById(Integer id) {
		return contractStatusRepository.findOne(id);
	}

	public List<ContractStatus> findAll() {
		return contractStatusRepository.findAll();

	}

	public List<ContractStatus> findStatusName(String name) {
		return contractStatusRepository.findByStatusName(name);

	}
	
	public List<ContractStatus> findActiveByStatusName(String name) {
		List<ContractStatus> list =  contractStatusRepository.findByStatusName(name);
		List<ContractStatus> results = new Vector();
		for(ContractStatus item:list){
			if(item.getActiveResourceFlag()!=null&&(item.getActiveResourceFlag().equals("1")||item.getActiveResourceFlag().equals("2"))){
				results.add(item);
			}
		}
			
		return results;

	}

	public ContractStatus findByName(String name) {
		return contractStatusRepository.findByName(name);
	}
	
	public List<ContractStatus> findByActiveResourceFlag(String condition){
		return contractStatusRepository.findByActiveResourceFlag(condition);
	}
}
