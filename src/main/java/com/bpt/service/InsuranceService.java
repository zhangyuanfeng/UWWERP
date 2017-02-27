package com.bpt.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Insurance;
import com.bpt.repository.InsuranceRepository;

@Service
public class InsuranceService {

	@Autowired
	private InsuranceRepository insuranceRepository;
	
	public Insurance findById(Integer id) {
		return insuranceRepository.findById(id);
	}
	
	public List<Insurance> findByResourceContract(Contract contract) {
		if (contract == null) {
			return new ArrayList<Insurance>();
		}
		
		return insuranceRepository.findByResourceContract(contract);
	}
	
	public Insurance save(Insurance insurance) {
		return insuranceRepository.save(insurance);
	}

	public void delete(Insurance insurance) {
		insuranceRepository.delete(insurance);
	}
}
