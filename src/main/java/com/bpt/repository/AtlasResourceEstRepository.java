package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.AtlasResourceEst;
import com.bpt.entity.Contractresource;

@Repository
public interface AtlasResourceEstRepository  extends CrudRepository<AtlasResourceEst, Integer>{
	
	public AtlasResourceEst findByContractresourceAndMonth(Contractresource contractresource,String month);
	
}
