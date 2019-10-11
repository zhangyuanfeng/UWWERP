package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.Contract;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Insurance;

@Repository
public interface InsuranceRepository extends CrudRepository<Insurance, Integer> {
	
	public Insurance findById(Integer id);
	
	public List<Insurance> findByResourceContract(Contract contract);
	
	public List<Insurance> findByResource(Contractresource resource);
	
	@Transactional
	public void deleteByResource(Contractresource id);
}
