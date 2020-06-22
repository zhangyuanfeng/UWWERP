package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.TSISwap;
import com.bpt.entity.TrRate;
import com.bpt.entity.TradeRecord;

@Repository
public interface TrRateRepository extends CrudRepository<TrRate, Integer>{

	public TrRate findById(Integer id);
	
	public List<TrRate> findAll();
	
	public List<TrRate> findByBank(Company bank);
	
	public List<TrRate> findByDataType(Item dataType);
	
	public List<TrRate> findByDataDate(Date date);
}
