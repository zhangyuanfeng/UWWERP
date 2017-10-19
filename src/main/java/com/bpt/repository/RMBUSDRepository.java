package com.bpt.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.RMBUSD;
import com.bpt.entity.TSISwap;

@Repository
public interface RMBUSDRepository extends CrudRepository<RMBUSD, Integer> {

	public TSISwap findById(Integer id);
	
	public List<RMBUSD> findAll();
	
	public RMBUSD findByDate(Date date);
}
