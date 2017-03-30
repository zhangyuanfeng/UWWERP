package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.CountryHistory;

@Repository
public interface CountryHistoryRepository extends BaseHistoryRepository<CountryHistory, Integer> {

	@Query(" SELECT count(c.id) from CountryHistory c where c.country.id = ?1 ")
	public Integer countBySourceId(Integer id);

}
