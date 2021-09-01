package com.bpt.repositorySHARE;

import java.math.BigDecimal;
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

	public MarketElement findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);

	public List<MarketElement> findByElement(PriceIndex element);

	@Query("SELECT value FROM MarketElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public List<BigDecimal> findByElementAndPeriod(PriceIndex element, Date Start, Date End);

	@Query("SELECT value FROM MarketElement p where element = ?1 AND ((date >= ?2 AND date < ?4 ) OR (date >= ?5  AND date <= ?3))")
	public List<BigDecimal> findValueByElementAndUnContinuePeriod(PriceIndex element, Date Start1, Date End1,
			Date eventDay, Date eventNextDay);

	@Query("SELECT MAX(date) FROM MarketElement p where element = ?1")
	public Date findLastDateByElement(PriceIndex element);

	@Query("SELECT p FROM MarketElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public List<MarketElement> findListByElementAndPeriodOrderByDate(PriceIndex element, Date Start, Date End);

	@Query("SELECT AVG(value) FROM MarketElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public BigDecimal findByElementAndLEPeriod(PriceIndex element, Date Start, Date End);

	@Query("SELECT AVG(value) FROM MarketElement p where element = ?1 AND ((date >= ?2 AND date < ?4 ) OR (date >= ?5  AND date <= ?3))")
	public BigDecimal findByElementAndUnContinuePeriod(PriceIndex element, Date Start1, Date End1, Date eventDay,
			Date eventNextDay);

	@Query("SELECT p FROM MarketElement p where element = ?1 AND date >= ?2 AND date <= ?3")
	public List<MarketElement> findListByElementAndLEPeriodOrderByDate(PriceIndex element, Date Start, Date End);

	@Query(value = "SELECT * from market_element_data where element_id = ?1 and element_date < str_to_date(?2,'%Y-%m-%d') order by element_date desc limit ?3", nativeQuery = true)
	public List<MarketElement> findByElementAndBeforeIndex(Integer element_id, String Day, Integer number);

	@Query(value = "SELECT * from market_element_data where element_id = ?1 and element_date >= str_to_date(?2,'%Y-%m-%d') order by element_date limit ?3", nativeQuery = true)
	public List<MarketElement> findByElementAndAfterIndex(Integer element_id, String Day, Integer number);

	@Query(value = "SELECT * from market_element_data where element_id = ?1 and element_date >= str_to_date(?2,'%Y-%m-%d') order by element_date ", nativeQuery = true)
	public List<MarketElement> findCurrnetMonthDataByElement(Integer element_id, String Month);

	public List<MarketElement> findAll();

	@Query("SELECT p FROM MarketElement p where DATE_FORMAT(p.date, '%Y-%m-%d') = ?1 AND p.element = ?2")
	public MarketElement findByDateAndAlement(String date, PriceIndex element);

	@Query("SELECT p FROM MarketElement p where DATE_FORMAT(p.date, '%Y-%m-%d') = ?1 AND p.element.id = ?2")
	public MarketElement findByDateAndElementID(String date, int elementId);
	
	@Query("SELECT m from MarketElement m WHERE (m.date BETWEEN ?1 AND ?2) and m.element.id = ?3 ")
	public List<MarketElement> findByDate(Date before, Date now, int eId);
}
