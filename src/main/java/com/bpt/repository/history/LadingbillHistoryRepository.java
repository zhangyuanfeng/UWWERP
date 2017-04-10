package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LadingbillHistory;

@Repository
public interface LadingbillHistoryRepository extends BaseHistoryRepository<LadingbillHistory, Integer> {

	@Query(" SELECT count(l.id) from LadingbillHistory l where l.ladingbillId = ?1 ")
	public Integer countBySourceId(Integer id);

}
