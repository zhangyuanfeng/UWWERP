package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceComponent;

@Repository
public interface MarketElementRepository extends CrudRepository<MarketElement, Integer> {

	public MarketElement findById(Integer id);
	
	public List<MarketElement> findByElement(PriceComponent element);

	public List<MarketElement> findAll();
}
