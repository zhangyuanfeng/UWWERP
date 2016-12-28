package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ContractresourceRepository;

@Service
public class ContractresourceService {

	@Autowired
	private ContractresourceRepository contractresourceRepository;


	public Contractresource findById(Integer id) {
		return contractresourceRepository.findById(id);
	}

	public List<Contractresource> findByContract(Contract contractid){
		return contractresourceRepository.findByContract(contractid);
	}

	public List<Contractresource> findAll() {
		return contractresourceRepository.findAll();
	}

	public Contractresource save(Contractresource contract) {
		return contractresourceRepository.save(contract);
	}
	
	public void delete(Contractresource contract) {
		contractresourceRepository.delete(contract);
	}
}
