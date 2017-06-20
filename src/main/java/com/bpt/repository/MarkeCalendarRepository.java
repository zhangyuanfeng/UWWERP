package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.MarketCalendar;

@Repository
public interface MarkeCalendarRepository extends CrudRepository<MarketCalendar, Integer> {

	@Query(value="SELECT * from market_calendar where DATE_FORMAT(date,'%Y-%m') = ?1 order by date ", nativeQuery = true)
	public List<MarketCalendar> findByMonth(String month);
}
