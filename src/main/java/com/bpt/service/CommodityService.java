package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;

@Service
public class CommodityService {

	@Autowired
	private CommodityRepository commodityRepository;


	public Commodity findById(int id) {
		return commodityRepository.findById(id);
	}

	public List<Commodity> findByGroupId(Item gourpid){
		return commodityRepository.findByGroupId(gourpid);
	}

	public Commodity save(Commodity contract) {
		return commodityRepository.save(contract);
	}
	
	public void delete(Commodity contract) {
		commodityRepository.delete(contract);
	}
}
