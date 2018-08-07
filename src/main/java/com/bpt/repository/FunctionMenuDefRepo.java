package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.FunctionMenuDef;
@Repository
public interface FunctionMenuDefRepo extends CrudRepository<FunctionMenuDef, Integer> {
	
	@Query("select t from FunctionMenuDef t where t.basicFunction = ?1")
	public List<FunctionMenuDef> findByBasic(Integer basic);
	
	public List<FunctionMenuDef> findByMenuViewName(String menuViewName);
}
