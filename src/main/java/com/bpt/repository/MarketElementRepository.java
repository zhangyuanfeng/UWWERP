package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.MarketElement;
import com.bpt.entity.PriceIndex;

@Repository
public interface MarketElementRepository extends CrudRepository<MarketElement, Integer> {

	public MarketElement findById(Integer id);
	
	public List<MarketElement> findByElement(PriceIndex element);

	@Query("SELECT AVG(value) FROM MarketElement p where element = ?1 AND date >= ?2 AND date < ?3")
	public Double findByElementAndPeriod(PriceIndex element,Date Start, Date End);
	
	@Query("SELECT p FROM MarketElement p where element = ?1 AND date >= ?2 AND date < ?3")
	public List<MarketElement> findListByElementAndPeriodOrderByDate(PriceIndex element,Date Start, Date End);
	
	public List<MarketElement> findAll();
	
	@Query("SELECT p FROM MarketElement p where DATE_FORMAT(p.date, '%Y-%m-%d') = ?1 AND p.element = ?2")
	public MarketElement findByDateAndAlement(String date, PriceIndex element);
}
