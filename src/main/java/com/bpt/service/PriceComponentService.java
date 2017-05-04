package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.Item;
import com.bpt.entity.PriceIndex;
import com.bpt.repository.PriceIndexRepository;
import com.bpt.util.StringUtils;

@Service
public class PriceComponentService {

	@Autowired
	private PriceIndexRepository priceComponentRepository;

	public List<PriceIndex> findByComponentDesc(String componentDesc) {
		return priceComponentRepository.findByComponentDesc(componentDesc);
	}

	public PriceIndex findById(int id) {
		return priceComponentRepository.findById(id);
	}

	public List<PriceIndex> findByComponentType(Item gourpid) {
		return priceComponentRepository.findByComponentType(gourpid);
	}

	public PriceIndex save(PriceIndex contract) {
		return priceComponentRepository.save(contract);
	}

	public void delete(PriceIndex contract) {
		priceComponentRepository.delete(contract);
	}

	public List<PriceIndex> findAll() {
		return priceComponentRepository.findAllOrderByComponentCode();
	}

	public PriceIndex findByComponentCode(String componentCode) {
		return priceComponentRepository.findByComponentCode(componentCode);
	}

	public PriceIndex findByCode(String code) {
		if (StringUtils.isTrimEmpty(code)) {
			return null;
		}

		return priceComponentRepository.findByCode(code);
	}
}
