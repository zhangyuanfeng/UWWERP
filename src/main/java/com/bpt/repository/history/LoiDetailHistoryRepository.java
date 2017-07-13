package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LoiDetailHistory;

@Repository
public interface LoiDetailHistoryRepository extends BaseHistoryRepository<LoiDetailHistory, Integer> {
	@Query(" SELECT count(l.id) from LoiDetailHistory l where l.loiDetailId = ?1 ")
	public Integer countBySourceId(Integer id);
}
