package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BLTransfer;
import com.bpt.entity.Contract;
import com.bpt.entity.MarketCalendar;
import com.bpt.entity.TSISwap;

@Repository
public interface TSISwapRepository extends CrudRepository<TSISwap, Integer> {

	@Query(value="SELECT * from tsi_swap where DATE_FORMAT(swap_date,'%Y-%m') = ?1", nativeQuery = true)
	public TSISwap findByMonth(String month);
}
