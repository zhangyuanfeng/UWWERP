package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.MarketCalendar;
import com.bpt.entity.MarketElement;
import com.bpt.entity.MarketFutureElement;
import com.bpt.entity.PriceIndex;

@Repository
public interface MarketFutureElementRepository extends CrudRepository<MarketFutureElement, Integer> {
	@Query("SELECT AVG(value) FROM MarketFutureElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public Double findByElementAndPeriod(PriceIndex element,Date Start, Date End);
	
	@Query("SELECT p FROM MarketFutureElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public List<MarketFutureElement> findListByElementAndPeriodOrderByDate(PriceIndex element,Date Start, Date End);
	
	@Query("SELECT AVG(value) FROM MarketFutureElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public Double findByElementAndLEPeriod(PriceIndex element,Date Start, Date End);
	
	@Query("SELECT AVG(value) FROM MarketFutureElement p where element = ?1 AND ((date >= ?2 AND date < ?4 ) OR (date >= ?5  AND date < ?3))")
	public Double findByElementAndUnContinuePeriod(PriceIndex element,Date Start1, Date End1,Date eventDay,Date eventNextDay);
	
	@Query("SELECT p FROM MarketFutureElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public List<MarketFutureElement> findListByElementAndLEPeriodOrderByDate(PriceIndex element,Date Start, Date End);
	
	@Query(value="SELECT * from market_future_data where element_id = ?1 and element_date < str_to_date(?2,'%Y-%m-%d') order by element_date desc limit ?3", nativeQuery = true)
	public List<MarketFutureElement> findByElementAndBeforeIndex(Integer element_id,String Day, Integer number);

	@Query(value="SELECT * from market_future_data where element_id = ?1 and element_date >= str_to_date(?2,'%Y-%m-%d') order by element_date limit ?3", nativeQuery = true)
	public List<MarketFutureElement> findByElementAndAfterIndex(Integer element_id,String Day, Integer number);
	
	@Query(value="SELECT * from market_future_data where element_id = ?1 and element_date >= str_to_date(?2,'%Y-%m') order by element_date ", nativeQuery = true)
	public List<MarketFutureElement> findCurrnetMonthDataByElement(Integer element_id,String Month);
		
	@Query("SELECT p FROM MarketFutureElement p where DATE_FORMAT(p.date, '%Y-%m-%d') = ?1 AND p.element = ?2")
	public MarketFutureElement findByDateAndAlement(String date, PriceIndex element);
	
	@Query("SELECT m from MarketFutureElement m WHERE (m.date BETWEEN ?1 AND ?2) and m.element.id = ?3 ")
	public List<MarketFutureElement> findByDate(Date before,Date now, int eId);
}
