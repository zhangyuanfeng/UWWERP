package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractAmend;
import com.bpt.repository.LongTermContractAmendRepository;

@Service
public class LongTermContractAmendService {

	@Autowired
	private LongTermContractAmendRepository longTermContractAmendRepository;

	public LongTermContractAmend save(LongTermContractAmend longTermContractAmend) {
		return longTermContractAmendRepository.save(longTermContractAmend);
	}

	public LongTermContractAmend findOne(int id) {
		return longTermContractAmendRepository.findOne(id);
	}
	
	public LongTermContractAmend findLatestAmend(Integer id) {
		return longTermContractAmendRepository.findLatestVersionByLongTermContract(id);
	}

	public void delete(int id) {
		longTermContractAmendRepository.delete(id);
	}
	
	public void delete(LongTermContractAmend id) {
		longTermContractAmendRepository.delete(id);
	}
	
	public Integer findMaxVersion(LongTermContract longTermContract){
		return longTermContractAmendRepository.findMaxVersionByLongTermContract(longTermContract);
	}
}
