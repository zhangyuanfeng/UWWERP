package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Port;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.PortRepository;

@Service
public class PortService {

	@Autowired
	private PortRepository portRepository;


	public Port findById(int id) {
		return portRepository.findById(id);
	}

	public List<Port> findAll(){
		return portRepository.findAll();
	}
	
	public Port save(Port contract) {
		return portRepository.save(contract);
	}
	
	public void delete(Port contract) {
		portRepository.delete(contract);
	}
}
