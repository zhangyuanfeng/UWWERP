package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LoiHistory;

@Repository
public interface LoiHistoryRepository extends BaseHistoryRepository<LoiHistory, Integer> {
	@Query(" SELECT count(l.id) from LoiHistory l where l.loiId = ?1 ")
	public Integer countBySourceId(Integer id);
}
