package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLResourceMappingHistory;

@Repository
public interface BLResourceMappingHistoryRepository extends BaseHistoryRepository<BLResourceMappingHistory, Integer> {

	@Query(" SELECT count(b.id) from BLResourceMappingHistory b where b.bLResourceMappingId = ?1 ")
	public Integer countBySourceId(Integer id);

}
