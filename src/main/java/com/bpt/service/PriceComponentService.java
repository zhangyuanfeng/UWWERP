package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.PriceComponent;
import com.bpt.repository.CommodityRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;
import com.bpt.repository.PriceComponentRepository;

@Service
public class PriceComponentService {

	@Autowired
	private PriceComponentRepository priceComponentRepository;


	public PriceComponent findById(int id) {
		return priceComponentRepository.findById(id);
	}

	public List<PriceComponent> findByComponentType(Item gourpid){
		return priceComponentRepository.findByComponentType(gourpid);
	}

	public PriceComponent save(PriceComponent contract) {
		return priceComponentRepository.save(contract);
	}
	
	public void delete(PriceComponent contract) {
		priceComponentRepository.delete(contract);
	}
	
	public List<PriceComponent> findAll(){
		return priceComponentRepository.findAll();
	}
	
	public PriceComponent findByComponentCode(String componentCode){
		return priceComponentRepository.findByComponentCode(componentCode);
	}
}
