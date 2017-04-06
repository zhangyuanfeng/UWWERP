package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLMappingHistory;

@Repository
public interface BLMappingHistoryRepository extends BaseHistoryRepository<BLMappingHistory, Integer> {

	@Query(" SELECT count(b.id) from BLMappingHistory b where b.bLMappingId = ?1 ")
	public Integer countBySourceId(Integer id);

}
