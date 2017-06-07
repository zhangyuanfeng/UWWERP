package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractCommodity;
import com.bpt.repository.LongTermContractCommodityRepository;

@Service
public class LongTermContractCommodityService {

	@Autowired
	private LongTermContractCommodityRepository longTermContractCommodityRepository;

	public LongTermContractCommodity findById(Integer id) {
		return longTermContractCommodityRepository.findById(id);
	}
	
	public List<LongTermContractCommodity> findAll() {
		return longTermContractCommodityRepository.findAll();
	}
	
	public List<LongTermContractCommodity> findByLongTermContract(LongTermContract longTermContract) {
		return longTermContractCommodityRepository.findByLongTermContract(longTermContract);
	}
	
	public LongTermContractCommodity save(LongTermContractCommodity longTermContractCommodity) {
		return longTermContractCommodityRepository.save(longTermContractCommodity);
	}
	
	public void delete(LongTermContractCommodity longTermContractCommodity) {
		longTermContractCommodityRepository.delete(longTermContractCommodity);
	}
}
