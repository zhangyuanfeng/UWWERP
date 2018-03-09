package com.bpt.repositorySHARE;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.MarketElementTmp;
import com.bpt.entity.PriceIndex;

@Repository
public interface MarketElementTmpRepository extends CrudRepository<MarketElementTmp, Integer> {

	public MarketElementTmp findById(Integer id);
	
	public List<MarketElementTmp> findByElement(PriceIndex element);
	
	public List<MarketElementTmp> findAll();
	
	@Query("SELECT p FROM MarketElementTmp p where DATE_FORMAT(p.date, '%Y-%m-%d') = ?1 AND p.element = ?2")
	public MarketElementTmp findByDateAndAlement(String date, PriceIndex element);
	
	
}
