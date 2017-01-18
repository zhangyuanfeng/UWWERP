package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Item;
import com.bpt.repository.CommodityRepository;

@Service
public class CommodityService {

	@Autowired
	private CommodityRepository commodityRepository;

	public Commodity findById(int id) {
		return commodityRepository.findById(id);
	}

	public List<Commodity> findByGroupId(Item gourpid) {
		return commodityRepository.findByGroupId(gourpid);
	}
	
	public List<Commodity> findByCountryId(int countryId) {
		return commodityRepository.findByCountryId(countryId);
	}

	public Commodity save(Commodity contract) {
		return commodityRepository.save(contract);
	}

	public void delete(Commodity contract) {
		commodityRepository.delete(contract);
	}
}
