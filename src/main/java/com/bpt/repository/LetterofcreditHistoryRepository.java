package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.LetterofcreditHistory;

@Repository
public interface LetterofcreditHistoryRepository extends CrudRepository<LetterofcreditHistory, Integer> {

	public Integer countByLcId(Integer id);

	public LetterofcreditHistory findById(Integer id);

}
