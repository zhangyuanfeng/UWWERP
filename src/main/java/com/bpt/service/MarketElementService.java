package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceComponent;
import com.bpt.repository.MarketElementRepository;

@Service
public class MarketElementService {

	@Autowired
	private MarketElementRepository marketElementRepository;

	public MarketElement findById(int id) {
		return marketElementRepository.findById(id);
	}

	public MarketElement save(MarketElement marketElement) {
		return marketElementRepository.save(marketElement);
	}
	
	public List<MarketElement> save(List<MarketElement> marketElementList) {
		return (List<MarketElement>) marketElementRepository.save(marketElementList);
	}

	public void delete(MarketElement marketElement) {
		marketElementRepository.delete(marketElement);
	}

	public List<MarketElement> findAll() {
		return marketElementRepository.findAll();
	}

	public List<MarketElement> findByElement(PriceComponent element) {
		return marketElementRepository.findByElement(element);
	}
}
