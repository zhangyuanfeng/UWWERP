package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponent;
import com.bpt.repository.PriceComponentRepository;
import com.bpt.util.StringUtils;

@Service
public class PriceComponentService {

	@Autowired
	private PriceComponentRepository priceComponentRepository;

	public PriceComponent findById(int id) {
		return priceComponentRepository.findById(id);
	}

	public List<PriceComponent> findByComponentType(Item gourpid) {
		return priceComponentRepository.findByComponentType(gourpid);
	}

	public PriceComponent save(PriceComponent contract) {
		return priceComponentRepository.save(contract);
	}

	public void delete(PriceComponent contract) {
		priceComponentRepository.delete(contract);
	}

	public List<PriceComponent> findAll() {
		return priceComponentRepository.findAll();
	}

	public PriceComponent findByComponentCode(String componentCode) {
		return priceComponentRepository.findByComponentCode(componentCode);
	}
	
	public PriceComponent findByCode(String code) {
		if (StringUtils.isTrimEmpty(code)) {
			return null;
		}
		
		return priceComponentRepository.findByCode(code);
	}
}
