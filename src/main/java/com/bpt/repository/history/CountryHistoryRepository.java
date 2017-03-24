package com.bpt.repository.history;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.history.CountryHistory;

@Repository
public interface CountryHistoryRepository extends CrudRepository<CountryHistory, Integer> {

	public Integer countByCountryId(Integer id);

}
