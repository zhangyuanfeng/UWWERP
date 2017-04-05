package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.history.CountryHistory;

@Repository
public interface LetterofcreditHistoryRepository extends CrudRepository<LetterofcreditHist, Integer> {

	public Integer countByLcId(Integer id);
	
	public LetterofcreditHist findById(Integer id);

}
