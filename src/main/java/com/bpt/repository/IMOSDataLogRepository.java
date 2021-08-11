package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


import com.bpt.entity.IMOSDataLog;


@Repository
public interface IMOSDataLogRepository extends CrudRepository<IMOSDataLog, Integer>{
	
	public IMOSDataLog findById(Integer id);
}
