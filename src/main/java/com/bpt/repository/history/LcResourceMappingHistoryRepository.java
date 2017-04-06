package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.LcResourceMappingHistory;

@Repository
public interface LcResourceMappingHistoryRepository extends BaseHistoryRepository<LcResourceMappingHistory, Integer> {
	@Query(" SELECT count(l.id) from LcResourceMappingHistory l where l.lcResourceMappingId = ?1 ")
	public Integer countBySourceId(Integer id);
}
