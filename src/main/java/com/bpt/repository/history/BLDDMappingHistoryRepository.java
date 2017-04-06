package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.BLDDMappingHistory;

@Repository
public interface BLDDMappingHistoryRepository extends BaseHistoryRepository<BLDDMappingHistory, Integer> {

	@Query(" SELECT count(b.id) from BLDDMappingHistory b where b.bLDDMappingId = ?1 ")
	public Integer countBySourceId(Integer id);

}
