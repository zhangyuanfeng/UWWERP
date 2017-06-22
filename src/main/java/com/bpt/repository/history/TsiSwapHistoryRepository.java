package com.bpt.repository.history;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bpt.aop.history.BaseHistoryRepository;
import com.bpt.entity.history.TsiSwapHistory;

@Repository
public interface TsiSwapHistoryRepository extends BaseHistoryRepository<TsiSwapHistory, Integer> {
	@Query(" SELECT count(m.id) from TsiSwapHistory m where m.tsiSwapId = ?1 ")
	public Integer countBySourceId(Integer id);
}
