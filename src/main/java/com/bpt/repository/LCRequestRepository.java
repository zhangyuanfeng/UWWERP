package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contractresource;
import com.bpt.entity.LCRequest;


@Repository
public interface LCRequestRepository extends CrudRepository<LCRequest, Integer>{

	public LCRequest findById(Integer id);
	
	public LCRequest findByResource(Contractresource id);
	
	public List<LCRequest> findAllByOrderByRequestDateDesc();
	
	@Transactional
	public void deleteByResource(Contractresource id);
	
}
