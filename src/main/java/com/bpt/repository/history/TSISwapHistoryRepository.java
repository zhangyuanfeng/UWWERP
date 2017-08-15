package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.TSISwapHistory;

@Repository
public interface TSISwapHistoryRepository extends BaseHistoryRepository<TSISwapHistory, Integer> {
	@Query(" SELECT count(t.id) from TSISwapHistory t where t.tSISwapId = ?1 ")
	public Integer countBySourceId(Integer id);
}
