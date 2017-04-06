package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LetterofcreditHistory;

public interface LetterofcreditHistoryRepository extends BaseHistoryRepository<LetterofcreditHistory, Integer> {
	@Query(" SELECT count(l.id) from LetterofcreditHistory l where l.letterofcreditId = ?1 ")
	public Integer countBySourceId(Integer id);
}
