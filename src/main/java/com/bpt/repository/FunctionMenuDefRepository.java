package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.bpt.entity.FunctionMenuDef;

public interface FunctionMenuDefRepository extends CrudRepository<FunctionMenuDef, Integer> {
	public List<FunctionMenuDef> findAll();
	
	public List<FunctionMenuDef> findByLevel(Integer level);
}
