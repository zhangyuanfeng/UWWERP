package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.IMOSAccCodeMap;
import com.bpt.entity.IMOSDataLog;


@Repository
public interface IMOSAccCodeMapRepository extends CrudRepository<IMOSAccCodeMap, Integer>{
	
	public IMOSAccCodeMap findById(Integer id);
	
	public IMOSAccCodeMap findByCompanyCodeAndImosAcc(String companyCode,String imosAcc);
}
