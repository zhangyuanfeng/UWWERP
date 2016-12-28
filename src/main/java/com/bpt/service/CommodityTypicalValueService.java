package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CommodityTypicalValueRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;

@Service
public class CommodityTypicalValueService {

	@Autowired
	private CommodityTypicalValueRepository commodityTypicalValueRepository;


	public CommodityTypicalValue findById(int id) {
		return commodityTypicalValueRepository.findById(id);
	}

	public List<CommodityTypicalValue> findByCommodity(Commodity type){
		return commodityTypicalValueRepository.findByCommodity(type);
	}

	public CommodityTypicalValue save(CommodityTypicalValue contract) {
		return commodityTypicalValueRepository.save(contract);
	}
	
	public void delete(CommodityTypicalValue contract) {
		commodityTypicalValueRepository.delete(contract);
	}
}
