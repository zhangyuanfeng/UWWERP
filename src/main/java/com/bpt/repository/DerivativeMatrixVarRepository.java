package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeMatrixVar;
import com.bpt.entity.Item;


@Repository
public interface DerivativeMatrixVarRepository extends CrudRepository<DerivativeMatrixVar, Integer>{

	public DerivativeMatrixVar findById(Integer id);
	
	public DerivativeMatrixVar findByProduct1AndProduct2AndProduct1MonthAndProduct2Month(Item product1,Item product2,Integer month1,Integer month2);
	
}
