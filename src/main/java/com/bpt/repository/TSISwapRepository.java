package com.bpt.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.TSISwap;

@Repository
public interface TSISwapRepository extends CrudRepository<TSISwap, Integer> {

	public TSISwap findById(Integer id);
	
	public List<TSISwap> findAll();
	
	@Query("SELECT p FROM TSISwap p where DATE_FORMAT(p.date, '%Y-%m') = DATE_FORMAT(?1, '%Y-%m')")
	public TSISwap findByDate(Date date);
	
	@Query(value="SELECT * from tsi_swap where DATE_FORMAT(swap_date,'%Y-%m') = ?1", nativeQuery = true)
	public TSISwap findByMonth(String month);
}
