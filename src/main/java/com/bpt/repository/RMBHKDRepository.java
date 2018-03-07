package com.bpt.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.RMBHKD;

@Repository
public interface RMBHKDRepository extends CrudRepository<RMBHKD, Integer> {

	public RMBHKD findById(Integer id);
	
	public List<RMBHKD> findAll();
	
	public RMBHKD findByDate(Date date);
}
